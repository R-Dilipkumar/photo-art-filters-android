package com.artisan.nprstudio.debug

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.widget.TextView
import com.artisan.nprstudio.engine.GlRenderer
import com.artisan.nprstudio.engine.LabPipeline
import com.artisan.nprstudio.engine.RenderStack
import com.artisan.nprstudio.engine.ShaderCatalog
import com.artisan.nprstudio.lab.AutoFix
import com.artisan.nprstudio.lab.Recipe
import com.artisan.nprstudio.lab.Stacking
import com.artisan.nprstudio.looks.Family
import com.artisan.nprstudio.looks.LookCatalog
import com.artisan.nprstudio.util.BitmapRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

class ContactSheetActivity : Activity() {

    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val status = TextView(this).apply { text = "Rendering contact sheets..."; setTextColor(Color.WHITE) }
        setContentView(status)
        val photoName = intent.getStringExtra("photo") ?: "test.jpg"
        val familyFilter = intent.getStringExtra("family")
        val useAuto = intent.getBooleanExtra("auto", true)
        val tag = intent.getStringExtra("tag") ?: "sheet"
        scope.launch {
            val report = try {
                render(photoName, familyFilter, useAuto, tag)
            } catch (e: Exception) {
                Log.e(TAG, "Contact sheets failed", e)
                "FAILED: ${e.message}"
            }
            File(File(filesDir, "sheets").apply { mkdirs() }, "$tag-done.txt").writeText(report)
            status.text = report
            finish()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun render(photoName: String, familyFilter: String?, useAuto: Boolean, tag: String): String {
        val outDir = File(filesDir, "sheets").apply { mkdirs() }
        outDir.listFiles()?.filter { it.name.startsWith("$tag-") }?.forEach { it.delete() }
        val photo = File(filesDir, photoName)
        val source = withContext(Dispatchers.IO) {
            if (photo.exists()) scaled(BitmapFactory.decodeFile(photo.path)) else BitmapRepository.generateSampleLandscape(640, 400)
        }
        val auto = if (useAuto) AutoFix.analyze(BitmapRepository.pixelsForAnalysis(source)) else Recipe()
        val catalog = ShaderCatalog.load(assets)
        val pipeline = LabPipeline(catalog, assets)
        val timings = StringBuilder()
        timings.appendLine("auto=${auto.values}")
        var count = 0
        var totalMs = 0L
        GlRenderer(catalog.vertexSource).use { renderer ->
            renderer.setSource(source)
            pipeline.render(renderer, RenderStack(Recipe(), null, null), source.width, source.height)
            val original = pipeline.render(renderer, RenderStack(auto, null, null), source.width, source.height)
            save(original, File(outDir, "$tag-00-original.jpg"))
            for ((familyIndex, family) in LookCatalog.families.withIndex()) {
                if (familyFilter != null && !family.name.contains(familyFilter, ignoreCase = true)) continue
                val cells = HashMap<String, Bitmap>()
                for (look in family.looks) {
                    val stack = RenderStack(Stacking.combine(listOf(auto to 1f, look.recipe to 1f)), null, LocalDate.of(1998, 10, 17))
                    val start = SystemClock.elapsedRealtime()
                    val image = pipeline.render(renderer, stack, source.width, source.height)
                    val ms = SystemClock.elapsedRealtime() - start
                    totalMs += ms
                    count++
                    timings.appendLine("${look.id},$ms,${stats(image)}")
                    cells[look.id] = image
                }
                writeSheets(family, cells, outDir, "%s-%02d".format(tag, familyIndex + 1))
            }
        }
        val summary = "looks=$count avgMs=${if (count > 0) totalMs / count else 0} size=${source.width}x${source.height}"
        File(outDir, "$tag-timings.csv").writeText(summary + "\n" + timings)
        return summary
    }

    private fun stats(image: Bitmap): String {
        val small = Bitmap.createScaledBitmap(image, 80, 50, true)
        val pixels = IntArray(80 * 50).also { small.getPixels(it, 0, 80, 0, 0, 80, 50) }
        var sum = 0.0
        var sumSq = 0.0
        var dark = 0
        var bright = 0
        for (p in pixels) {
            val y = 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p)
            sum += y
            sumSq += y * y
            if (y < 8) dark++
            if (y > 248) bright++
        }
        val n = pixels.size
        val mean = sum / n
        val std = kotlin.math.sqrt(maxOf(0.0, sumSq / n - mean * mean))
        return "%.0f,%.0f,%.2f,%.2f".format(mean, std, dark.toDouble() / n, bright.toDouble() / n)
    }

    private fun scaled(bitmap: Bitmap): Bitmap {
        val scale = SOURCE_LONG_SIDE.toFloat() / maxOf(bitmap.width, bitmap.height)
        return Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
    }

    private fun writeSheets(family: Family, cells: Map<String, Bitmap>, outDir: File, prefix: String) {
        val variantNames = family.groups.first().looks.map { it.variant }
        val grid = variantNames.size == 1
        val columns = if (grid) 6 else variantNames.size
        val rows = if (grid) family.groups.chunked(6) else family.groups.map { listOf(it) }
        val label = 150
        val header = 26
        val pages = rows.chunked(if (grid) 4 else 8)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 17f }
        for ((pageIndex, page) in pages.withIndex()) {
            val width = (if (grid) 0 else label) + columns * CELL_W
            val height = header + page.size * (CELL_H + if (grid) 24 else 6)
            val sheet = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(sheet)
            canvas.drawColor(Color.rgb(20, 20, 20))
            canvas.drawText(family.name, 6f, 19f, text)
            if (!grid) variantNames.forEachIndexed { i, name -> canvas.drawText(name, label + i * CELL_W + 6f, 19f, text) }
            page.forEachIndexed { r, rowGroups ->
                val top = header + r * (CELL_H + if (grid) 24 else 6)
                if (grid) {
                    rowGroups.forEachIndexed { c, group ->
                        drawCell(canvas, cells[group.base.id], c * CELL_W, top)
                        canvas.drawText(group.name.take(24), c * CELL_W + 4f, top + CELL_H + 18f, text)
                    }
                } else {
                    val group = rowGroups.first()
                    canvas.drawText(group.name.take(16), 4f, top + CELL_H / 2f, text)
                    group.looks.forEachIndexed { c, look -> drawCell(canvas, cells[look.id], label + c * CELL_W, top) }
                }
            }
            save(sheet, File(outDir, "$prefix-${slug(family.name)}-p${pageIndex + 1}.jpg"))
        }
    }

    private fun drawCell(canvas: Canvas, image: Bitmap?, left: Int, top: Int) {
        image ?: return
        val box = RectF(left + 2f, top + 2f, left + CELL_W - 2f, top + CELL_H - 2f)
        val scale = minOf(box.width() / image.width, box.height() / image.height)
        val w = image.width * scale
        val h = image.height * scale
        val dst = RectF(box.centerX() - w / 2, box.centerY() - h / 2, box.centerX() + w / 2, box.centerY() + h / 2)
        canvas.drawBitmap(image, Rect(0, 0, image.width, image.height), dst, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun save(bitmap: Bitmap, file: File) {
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
    }

    private fun slug(text: String) = text.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

    private companion object {
        const val TAG = "ContactSheet"
        const val SOURCE_LONG_SIDE = 640
        const val CELL_W = 256
        const val CELL_H = 164
    }
}
