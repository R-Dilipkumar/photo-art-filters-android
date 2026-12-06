package com.artisan.nprstudio.lab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class LabMathTest {

    @Test
    fun identityCurveTableIsALine() {
        val table = LabUniforms.curveTable(emptyList())
        for (i in 0 until LabUniforms.CURVE_TABLE_SIZE) {
            val x = i / 255f
            assertEquals(x, table[i * 4], 1e-5f)
            assertEquals(x, table[i * 4 + 2], 1e-5f)
        }
    }

    @Test
    fun curvePassesThroughItsPointsAndStaysMonotone() {
        val curve = Curve.parse("0,0 64,40 192,220 255,255")
        assertEquals(40f / 255f, curve.eval(64f / 255f), 1e-4f)
        assertEquals(220f / 255f, curve.eval(192f / 255f), 1e-4f)
        var last = -1f
        for (i in 0..100) {
            val y = curve.eval(i / 100f)
            assertTrue(y >= last - 1e-5f)
            last = y
        }
    }

    @Test
    fun stackingAddsValuesAndScalesByStrength() {
        val look = Recipe(mapOf(Adjust.Contrast to 40f, Adjust.Exposure to 1f))
        val mine = Recipe(mapOf(Adjust.Contrast to 10f))
        val result = Stacking.combine(listOf(look to 0.5f, mine to 1f))
        assertEquals(30f, result[Adjust.Contrast], 1e-4f)
        assertEquals(0.5f, result[Adjust.Exposure], 1e-4f)
    }

    @Test
    fun stackingClampsToTheRange() {
        val a = Recipe(mapOf(Adjust.Contrast to 80f))
        val b = Recipe(mapOf(Adjust.Contrast to 80f))
        assertEquals(100f, Stacking.combine(listOf(a to 1f, b to 1f))[Adjust.Contrast], 1e-4f)
    }

    @Test
    fun opposingTintsCancel() {
        val warm = Recipe(mapOf(Adjust.ShadowHue to 30f, Adjust.ShadowTint to 20f))
        val cool = Recipe(mapOf(Adjust.ShadowHue to 210f, Adjust.ShadowTint to 20f))
        assertEquals(0f, Stacking.combine(listOf(warm to 1f, cool to 1f))[Adjust.ShadowTint], 1e-3f)
    }

    @Test
    fun matchingTintsAddUp() {
        val a = Recipe(mapOf(Adjust.HighHue to 40f, Adjust.HighTint to 10f))
        val result = Stacking.combine(listOf(a to 1f, a to 1f))
        assertEquals(20f, result[Adjust.HighTint], 1e-3f)
        assertEquals(40f, result[Adjust.HighHue], 1e-2f)
    }

    @Test
    fun topLayerOptionsWin() {
        val look = Recipe(options = Options(frame = FrameStyle.Instant, stamp = Stamp.Orange))
        val mine = Recipe(options = Options(stamp = Stamp.Off))
        val result = Stacking.combine(listOf(look to 1f, mine to 1f)).options
        assertEquals(FrameStyle.Instant, result.frame)
        assertEquals(Stamp.Off, result.stamp)
    }

    @Test
    fun whiteBalanceKeepsBrightness() {
        val gain = LabUniforms.whiteBalanceGain(60f, -30f)
        assertEquals(1f, 0.2126f * gain[0] + 0.7152f * gain[1] + 0.0722f * gain[2], 1e-4f)
        assertTrue(gain[0] > gain[2])
    }

    @Test
    fun neutralPrimariesAreIdentity() {
        val m = LabUniforms.primaryMatrix(Recipe())
        val identity = floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f)
        for (i in 0 until 9) assertEquals(identity[i], m[i], 1e-4f)
    }

    @Test
    fun shiftedPrimariesKeepWhite() {
        val r = Recipe(mapOf(Adjust.RedPrimaryHue to 50f, Adjust.BluePrimarySat to 60f))
        val m = LabUniforms.primaryMatrix(r)
        for (row in 0 until 3) {
            val sum = m[row] + m[3 + row] + m[6 + row]
            assertEquals(1f, sum, 1e-3f)
        }
    }

    @Test
    fun gradeOffsetHasNoBrightness() {
        val o = LabUniforms.gradeOffset(200f, 50f)
        assertEquals(0f, 0.299f * o[0] + 0.587f * o[1] + 0.114f * o[2], 1e-4f)
        assertTrue(abs(o[2]) > 0.01f)
    }

    @Test
    fun stampShowsTwoDigitYearMonthDay() {
        val chars = LabUniforms.stampChars(java.time.LocalDate.of(1998, 10, 7))
        assertEquals(listOf(11f, 9f, 8f, 10f, 1f, 0f, 10f, 0f, 7f), chars.toList())
    }

    @Test
    fun instantFrameKeepsPhotoResolutionAndAddsBorders() {
        val g = FrameGeometry.compute(FrameStyle.Instant, CropRatio.Original, 0f, 1200, 900)
        assertEquals(900f, g.windowHeight, 1f)
        assertTrue(g.canvasHeight > g.windowHeight)
        assertTrue(g.windowBottom < g.canvasHeight - 0.2f * g.windowWidth)
    }

    @Test
    fun straightenZoomsToHideCorners() {
        val g = FrameGeometry.compute(FrameStyle.None, CropRatio.Original, 10f, 1600, 1200)
        assertTrue(g.zoom > 1.1f)
        assertEquals(1600, g.canvasWidth)
    }

    @Test
    fun cropRatioFollowsOrientation() {
        val portrait = FrameGeometry.compute(FrameStyle.None, CropRatio.ThreeTwo, 0f, 1000, 2000)
        assertTrue(portrait.canvasHeight > portrait.canvasWidth)
        assertEquals(1.5f, portrait.canvasHeight.toFloat() / portrait.canvasWidth, 0.01f)
    }

    @Test
    fun autoBrightensDarkPhotos() {
        val dark = IntArray(4096) { i -> grey(25 + i % 30) }
        val r = AutoFix.analyze(dark)
        assertTrue("exposure ${r[Adjust.Exposure]}", r[Adjust.Exposure] > 0.3f)
    }

    @Test
    fun autoDarkensBlownOutPhotos() {
        val bright = IntArray(4096) { i -> grey(if (i % 5 == 0) 255 else 215 + i % 25) }
        val r = AutoFix.analyze(bright)
        assertTrue(r[Adjust.Exposure] < 0f)
        assertTrue(r[Adjust.Highlights] < -20f)
    }

    @Test
    fun autoWarmsABlueCast() {
        val blue = IntArray(4096) { i -> rgb(130 + i % 30, 140 + i % 30, 165 + i % 30) }
        assertTrue(AutoFix.analyze(blue)[Adjust.Temp] > 5f)
    }

    @Test
    fun autoLeavesABalancedPhotoMostlyAlone() {
        val balanced = IntArray(4096) { i -> grey(i % 256) }
        val r = AutoFix.analyze(balanced)
        assertEquals(0f, r[Adjust.Exposure], 0.15f)
        assertEquals(0f, r[Adjust.Temp], 0.01f)
    }

    private fun grey(v: Int) = rgb(v, v, v)
    private fun rgb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}
