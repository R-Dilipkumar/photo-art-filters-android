package com.artisan.nprstudio.lab

import com.artisan.nprstudio.lab.Adjust.*
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class UniformKind { Float1, Float2, Float3, Float4, Mat3, Vec3Array, FloatArray }

class Uniform(val name: String, val kind: UniformKind, val data: FloatArray)

class UniformSet {
    val entries = mutableListOf<Uniform>()

    fun float(name: String, value: Float) = add(name, UniformKind.Float1, floatArrayOf(value))
    fun vec2(name: String, x: Float, y: Float) = add(name, UniformKind.Float2, floatArrayOf(x, y))
    fun vec3(name: String, v: FloatArray) = add(name, UniformKind.Float3, v)
    fun vec4(name: String, x: Float, y: Float, z: Float, w: Float) =
        add(name, UniformKind.Float4, floatArrayOf(x, y, z, w))
    fun mat3(name: String, columnMajor: FloatArray) = add(name, UniformKind.Mat3, columnMajor)
    fun vec3Array(name: String, data: FloatArray) = add(name, UniformKind.Vec3Array, data)
    fun floatArray(name: String, data: FloatArray) = add(name, UniformKind.FloatArray, data)

    private fun add(name: String, kind: UniformKind, data: FloatArray) {
        entries += Uniform(name, kind, data)
    }
}

object LabUniforms {

    const val CURVE_TABLE_SIZE = 256

    fun develop(final: Recipe): UniformSet = UniformSet().apply {
        val options = final.options.resolved()
        vec3("uWhiteBalanceGain", whiteBalanceGain(final[Temp], final[Tint]))
        mat3("uPrimaryMatrix", primaryMatrix(final))
        float("uExposureGain", 2f.pow(final[Exposure]))
        float("uMonoAmount", final[Mono] / 100f)
        val filter = options.bwFilter
        val sum = filter.red + filter.green + filter.blue
        vec3("uMonoWeights", floatArrayOf(filter.red / sum, filter.green / sum, filter.blue / sum))
        vec4(
            "uToneA",
            kotlin.math.exp(final[Contrast] / 100f * 0.8f),
            final[Highlights] / 100f * 0.7f,
            final[Shadows] / 100f * 1.3f,
            final[Whites] / 100f
        )
        val brightening = final[Exposure].coerceIn(0f, 2f)
        val knee = 1f - 0.45f * final[Rolloff] / 100f - 0.12f * brightening
        vec4("uToneB", final[Blacks] / 100f, knee, final[Fade] / 100f * 0.24f, 0f)
        vec4("uDetail", final[Clarity] / 100f, final[Dehaze] / 100f, final[Sharpen] / 100f, final[Denoise] / 100f)
        vec2("uChroma", final[Vibrance] / 100f, 1f + final[Saturation] / 100f)
        val bands = FloatArray(Band.entries.size * 3)
        var mixerActive = 0f
        for (band in Band.entries) {
            val (hue, sat, lum) = Adjust.mixer(band)
            val i = band.ordinal * 3
            bands[i] = final[hue] / 100f * 35f
            bands[i + 1] = final[sat] / 100f
            bands[i + 2] = final[lum] / 100f * 0.7f
            if (final[hue] != 0f || final[sat] != 0f || final[lum] != 0f) mixerActive = 1f
        }
        vec3Array("uMixerBands", bands)
        float("uMixerActive", mixerActive)
        vec3("uGradeShadows", gradeOffset(final[ShadowHue], final[ShadowTint]))
        vec3("uGradeMidtones", gradeOffset(final[MidHue], final[MidTint]))
        vec3("uGradeHighlights", gradeOffset(final[HighHue], final[HighTint]))
        float("uGradeBalance", final[Balance] / 100f)
    }

    fun finish(final: Recipe, geometry: FrameGeometry, stampDate: LocalDate?): UniformSet = UniformSet().apply {
        val options = final.options.resolved()
        vec2("uCanvasSize", geometry.canvasWidth.toFloat(), geometry.canvasHeight.toFloat())
        vec4("uWindowRect", geometry.windowLeft, geometry.windowTop, geometry.windowRight, geometry.windowBottom)
        vec4("uCardRect", geometry.cardLeft, geometry.cardTop, geometry.cardRight, geometry.cardBottom)
        vec4(
            "uFrameShape",
            options.frame.shaderId.toFloat(),
            geometry.windowCornerPx,
            geometry.cardCornerPx,
            if (geometry.stripVertical) 1f else 0f
        )
        vec3("uPaper", rgb(options.paper.rgb))
        vec3("uBackground", rgb(0x161412))
        vec4("uCrop", geometry.cropCenterX, geometry.cropCenterY, geometry.cropHalfWidth, geometry.cropHalfHeight)
        vec4("uCropRotation", geometry.rotationCos, geometry.rotationSin, geometry.zoom, 0f)
        vec4(
            "uGrain",
            final[Grain] / 100f * 0.13f,
            1.5f * 2f.pow(final[GrainSize] / 100f * 1.2f),
            final[GrainColor] / 100f,
            0f
        )
        vec4("uGlow", final[Halation] / 100f, final[Bloom] / 100f, 0f, 0f)
        vec2("uVignette", final[Vignette] / 100f, final[VignetteSize] / 100f)
        vec4("uLeak", final[Leak] / 100f, Math.toRadians(final[LeakAngle].toDouble()).toFloat(), 0f, 0f)
        vec3("uLeakInner", rgb(options.leakColor.inner))
        vec3("uLeakOuter", rgb(options.leakColor.outer))
        vec4("uLens", final[Chromatic] / 100f, final[SoftEdges] / 100f, final[Flash] / 100f, final[Dust] / 100f)
        vec2("uProcess", final[Digital] / 100f, final[Video] / 100f)
        val stamp = options.stamp
        val stampOn = stamp != Stamp.Off && stampDate != null
        vec4("uStamp", if (stampOn) 1f else 0f, if (stamp.glows) 1f else 0f, 0f, 0f)
        vec3("uStampColor", rgb(stamp.rgb))
        floatArray("uStampChars", stampChars(stampDate ?: LocalDate.of(2000, 1, 1)))
    }

    fun stampChars(date: LocalDate): FloatArray {
        val yy = date.year % 100
        return floatArrayOf(
            APOSTROPHE, (yy / 10).toFloat(), (yy % 10).toFloat(), SPACE,
            (date.monthValue / 10).toFloat(), (date.monthValue % 10).toFloat(), SPACE,
            (date.dayOfMonth / 10).toFloat(), (date.dayOfMonth % 10).toFloat()
        )
    }

    fun curveTable(curves: List<CurveSet>): FloatArray {
        val table = FloatArray(CURVE_TABLE_SIZE * 4)
        for (i in 0 until CURVE_TABLE_SIZE) {
            val x = i / (CURVE_TABLE_SIZE - 1f)
            var r = x
            var g = x
            var b = x
            for (set in curves) {
                r = set.master.eval(set.red.eval(r))
                g = set.master.eval(set.green.eval(g))
                b = set.master.eval(set.blue.eval(b))
            }
            table[i * 4] = r
            table[i * 4 + 1] = g
            table[i * 4 + 2] = b
            table[i * 4 + 3] = 1f
        }
        return table
    }

    fun whiteBalanceGain(temp: Float, tint: Float): FloatArray {
        val t = temp / 100f
        val m = tint / 100f
        val r = 2f.pow(TEMP_RED * t + TINT_SIDE * m)
        val g = 2f.pow(-TINT_GREEN * m)
        val b = 2f.pow(-TEMP_BLUE * t + TINT_SIDE * m)
        val y = 0.2126f * r + 0.7152f * g + 0.0722f * b
        return floatArrayOf(r / y, g / y, b / y)
    }

    fun primaryMatrix(final: Recipe): FloatArray {
        val hueShifts = floatArrayOf(final[RedPrimaryHue], final[GreenPrimaryHue], final[BluePrimaryHue])
        val satShifts = floatArrayOf(final[RedPrimarySat], final[GreenPrimarySat], final[BluePrimarySat])
        val columns = Array(3) { i ->
            val unit = FloatArray(3).also { it[i] = 1f }
            val rotated = rotateAroundGrey(unit, hueShifts[i] / 100f * 25f * (PI.toFloat() / 180f))
            val mean = rotated.average().toFloat()
            val saturation = max(0f, 1f + satShifts[i] / 100f * 0.5f)
            FloatArray(3) { c -> mean + saturation * (rotated[c] - mean) }
        }
        val white = FloatArray(3) { row -> columns.sumOf { it[row].toDouble() }.toFloat() }
        val matrix = FloatArray(9)
        for (col in 0 until 3) for (row in 0 until 3) {
            matrix[col * 3 + row] = columns[col][row] / white[row].let { if (abs(it) < 1e-4f) 1f else it }
        }
        return matrix
    }

    fun gradeOffset(hueDegrees: Float, amount: Float): FloatArray {
        if (amount <= 0f) return floatArrayOf(0f, 0f, 0f)
        val rgb = hsvToRgb(hueDegrees, 1f, 1f)
        val y = 0.299f * rgb[0] + 0.587f * rgb[1] + 0.114f * rgb[2]
        val chroma = FloatArray(3) { rgb[it] - y }
        val length = sqrt(chroma.sumOf { (it * it).toDouble() }).toFloat().coerceAtLeast(1e-4f)
        val scale = amount / 100f * 0.40f / length
        return FloatArray(3) { chroma[it] * scale }
    }

    fun hsvToRgb(hueDegrees: Float, s: Float, v: Float): FloatArray {
        val h = ((hueDegrees % 360f) + 360f) % 360f / 60f
        val c = v * s
        val x = c * (1f - abs(h % 2f - 1f))
        val (r, g, b) = when (h.toInt()) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        val m = v - c
        return floatArrayOf(r + m, g + m, b + m)
    }

    private fun rotateAroundGrey(v: FloatArray, radians: Float): FloatArray {
        val k = 1f / sqrt(3f)
        val cosA = cos(radians)
        val sinA = sin(radians)
        val dot = k * (v[0] + v[1] + v[2])
        val cross = floatArrayOf(k * (v[2] - v[1]), k * (v[0] - v[2]), k * (v[1] - v[0]))
        return FloatArray(3) { i -> v[i] * cosA + cross[i] * sinA + k * dot * (1f - cosA) }
    }

    private fun rgb(color: Int) = floatArrayOf(
        ((color shr 16) and 0xFF) / 255f,
        ((color shr 8) and 0xFF) / 255f,
        (color and 0xFF) / 255f
    )

    const val TEMP_RED = 1.1f
    const val TEMP_BLUE = 1.25f
    const val TINT_GREEN = 0.8f
    const val TINT_SIDE = 0.16f

    private const val SPACE = 10f
    private const val APOSTROPHE = 11f
}
