package com.artisan.nprstudio.lab

import com.artisan.nprstudio.lab.Adjust.*
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

data class PhotoStats(
    val p01: Float,
    val p05: Float,
    val median: Float,
    val p95: Float,
    val p995: Float,
    val clippedShare: Float,
    val darkShare: Float,
    val meanSaturation: Float,
    val neutralShare: Float,
    val neutralRed: Float,
    val neutralGreen: Float,
    val neutralBlue: Float
)

object AutoFix {

    fun stats(argb: IntArray): PhotoStats {
        require(argb.isNotEmpty()) { "No pixels to analyze" }
        val histogram = IntArray(256)
        var clipped = 0
        var dark = 0
        var saturationSum = 0.0
        var neutralCount = 0
        var red = 0.0
        var green = 0.0
        var blue = 0.0
        for (pixel in argb) {
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            val y = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
            histogram[(y * 255f).toInt().coerceIn(0, 255)]++
            val high = max(r, max(g, b))
            val low = min(r, min(g, b))
            if (high >= 250) clipped++
            if (y < 0.12f) dark++
            val saturation = if (high == 0) 0f else (high - low) / high.toFloat()
            saturationSum += saturation
            if (saturation < 0.22f && y in 0.15f..0.9f && high < 245) {
                neutralCount++
                red += decode(r / 255f)
                green += decode(g / 255f)
                blue += decode(b / 255f)
            }
        }
        val n = argb.size.toFloat()
        fun percentile(fraction: Float): Float {
            val target = fraction * n
            var cumulative = 0
            for (i in 0..255) {
                cumulative += histogram[i]
                if (cumulative >= target) return i / 255f
            }
            return 1f
        }
        return PhotoStats(
            p01 = percentile(0.01f),
            p05 = percentile(0.05f),
            median = percentile(0.5f),
            p95 = percentile(0.95f),
            p995 = percentile(0.995f),
            clippedShare = clipped / n,
            darkShare = dark / n,
            meanSaturation = (saturationSum / n).toFloat(),
            neutralShare = neutralCount / n,
            neutralRed = if (neutralCount > 0) (red / neutralCount).toFloat() else 0f,
            neutralGreen = if (neutralCount > 0) (green / neutralCount).toFloat() else 0f,
            neutralBlue = if (neutralCount > 0) (blue / neutralCount).toFloat() else 0f
        )
    }

    fun recipeFor(stats: PhotoStats): Recipe = recipe {
        val distance = abs(stats.median - TARGET_MEDIAN)
        val weight = ((distance - 0.08f) / 0.12f).coerceIn(0f, 1f)
        val ratio = decode(TARGET_MEDIAN) / max(decode(stats.median), 1e-4f)
        var exposure = (log2(ratio) * 0.6f * weight * weight * (3f - 2f * weight)).coerceIn(-1.2f, 1.3f)
        var shadows = 0f
        if (exposure > 0f && stats.p995 > 0.97f) {
            shadows += exposure * 30f
            exposure *= 0.5f
        }
        if (stats.darkShare > 0.15f) shadows += min(45f, stats.darkShare * 120f)

        val heavilyClipped = stats.clippedShare > 0.08f
        if (heavilyClipped) exposure = exposure.coerceAtLeast(-0.5f)
        var highlights = 0f
        if (stats.clippedShare > 0.005f || stats.p995 > 0.97f) highlights -= 20f + min(60f, stats.clippedShare * 600f)
        if (exposure < 0f) highlights -= 20f

        val whites = when {
            stats.p995 < 0.88f -> min(35f, (0.95f - stats.p995) * 220f)
            else -> 0f
        }
        val blacks = if (stats.p01 > 0.06f) -min(40f, (stats.p01 - 0.02f) * 300f) else 0f

        val spread = stats.p95 - stats.p05
        val contrast = when {
            spread < 0.45f -> min(20f, (0.45f - spread) * 80f)
            spread > 0.85f -> -10f
            else -> 0f
        }
        val dehaze = if (stats.p01 > 0.12f && spread < 0.55f) 15f else 0f
        val vibrance = when {
            stats.meanSaturation < 0.18f -> 18f
            stats.meanSaturation < 0.28f -> 10f
            else -> 0f
        }

        var temp = 0f
        var tint = 0f
        val colorReliable = stats.clippedShare < 0.15f
        if (colorReliable && stats.neutralShare > 0.02f && stats.neutralRed > 0f && stats.neutralBlue > 0f && stats.neutralGreen > 0f) {
            val warmCast = log2(stats.neutralRed / stats.neutralBlue)
            val needed = -warmCast / (LabUniforms.TEMP_RED + LabUniforms.TEMP_BLUE) * 100f
            temp = (needed * if (abs(needed) < 40f) 0.5f else 0.25f).coerceIn(-30f, 30f)
            val greenCast = log2(stats.neutralGreen / sqrt(stats.neutralRed * stats.neutralBlue))
            tint = (greenCast / (LabUniforms.TINT_GREEN + LabUniforms.TINT_SIDE) * 100f * 0.35f).coerceIn(-15f, 15f)
            if (abs(temp) < 3f) temp = 0f
            if (abs(tint) < 3f) tint = 0f
        }

        Exposure(round2(exposure))
        Highlights(highlights.coerceIn(-80f, 0f).toInt())
        Shadows(shadows.coerceIn(0f, 60f).toInt())
        Whites(whites.toInt())
        Blacks(blacks.toInt())
        Contrast(contrast.toInt())
        Dehaze(dehaze.toInt())
        Vibrance(vibrance.toInt())
        Temp(temp.toInt())
        Tint(tint.toInt())
    }

    fun analyze(argb: IntArray): Recipe = recipeFor(stats(argb))

    private const val TARGET_MEDIAN = 0.47f

    private fun decode(c: Float): Float = if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)

    private fun log2(x: Float): Float = (ln(x.toDouble()) / ln(2.0)).toFloat()

    private fun round2(x: Float): Float = kotlin.math.round(x * 100f) / 100f
}
