package com.artisan.nprstudio.engine

import android.content.res.AssetManager
import android.graphics.Bitmap
import com.artisan.nprstudio.lab.FrameGeometry
import com.artisan.nprstudio.lab.LabUniforms
import com.artisan.nprstudio.lab.Recipe
import com.artisan.nprstudio.model.Finish
import com.artisan.nprstudio.model.PostPasses
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class ArtSettings(
    val shaderId: String,
    val values: Map<String, Float>,
    val colors: Map<String, Int>,
    val finish: Finish = Finish(),
    val post: PostPasses = PostPasses()
)

data class RenderStack(
    val final: Recipe,
    val art: ArtSettings?,
    val stampDate: LocalDate?
)

class LabPipeline(private val artCatalog: ShaderCatalog, assets: AssetManager) {

    private val developSource: String
    private val finishSource: String

    init {
        fun read(path: String) = assets.open(path).bufferedReader().use { it.readText() }
        val prelude = read("glsl/prelude.glsl")
        developSource = prelude + "\n" + read("lab/develop.glsl")
        finishSource = prelude + "\n" + read("lab/finish.glsl")
    }

    suspend fun render(
        renderer: GlRenderer,
        stack: RenderStack,
        sourceWidth: Int,
        sourceHeight: Int,
        scale: Float? = null
    ): Bitmap = renderer.exclusive {
        val final = stack.final
        renderer.develop(
            DEVELOP_KEY, developSource, LabUniforms.develop(final), LabUniforms.curveTable(final.curves), scale
        )
        val art = stack.art
        if (art != null) {
            val def = artCatalog.byId(art.shaderId) ?: error("Unknown art style ${art.shaderId}")
            renderer.art(def, artCatalog.fragmentSource(def), art.values, art.colors, art.finish, scale)
            if (art.post.inkOutlines || art.post.dither) {
                val styled = renderer.readStage()
                renderer.replaceStage(cpuPasses(styled, art.post))
            }
        }
        val options = final.options.resolved()
        val geometry = FrameGeometry.compute(
            options.frame, options.crop, final[com.artisan.nprstudio.lab.Adjust.Straighten], sourceWidth, sourceHeight
        )
        renderer.finish(
            FINISH_KEY,
            finishSource,
            LabUniforms.finish(final, geometry, stack.stampDate),
            geometry.canvasWidth,
            geometry.canvasHeight,
            scale
        )
    }

    private suspend fun cpuPasses(image: Bitmap, post: PostPasses): Bitmap = withContext(Dispatchers.Default) {
        var out = image
        if (post.inkOutlines) out = CpuMathEngine.applySobelInkOverlay(out, edgeStrength = 0.65f)
        if (post.dither) out = CpuMathEngine.applyFloydSteinbergDither(out, post.ditherLevels)
        out
    }

    private companion object {
        const val DEVELOP_KEY = "lab/develop"
        const val FINISH_KEY = "lab/finish"
    }
}
