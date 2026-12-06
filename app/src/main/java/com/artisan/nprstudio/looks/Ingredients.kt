package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust.*
import com.artisan.nprstudio.lab.BwFilter
import com.artisan.nprstudio.lab.RecipeBuilder

fun RecipeBuilder.split(shadowHue: Number, shadowAmount: Number, highlightHue: Number, highlightAmount: Number) {
    ShadowHue(shadowHue)
    ShadowTint(shadowAmount)
    HighHue(highlightHue)
    HighTint(highlightAmount)
}

fun RecipeBuilder.midtone(hue: Number, amount: Number) {
    MidHue(hue)
    MidTint(amount)
}

fun RecipeBuilder.grain(amount: Number, size: Number = 0, color: Number = 0) {
    Grain(amount)
    GrainSize(size)
    GrainColor(color)
}

fun RecipeBuilder.negativeFilm() {
    Rolloff(40)
    Contrast(-6)
    Fade(4)
    Grain(16)
}

fun RecipeBuilder.slideFilm() {
    Contrast(18)
    Blacks(-10)
    Saturation(12)
    Rolloff(20)
    Grain(8)
    GrainSize(-30)
}

fun RecipeBuilder.blackAndWhite(filter: BwFilter = BwFilter.Neutral) {
    Mono(100)
    bwFilter(filter)
    Rolloff(30)
}

fun RecipeBuilder.crossCurves() {
    redCurve("0,0 64,48 128,142 192,228 255,255")
    greenCurve("0,0 64,58 128,136 192,208 255,250")
    blueCurve("0,34 64,74 128,116 192,158 255,196")
}

fun RecipeBuilder.ccdSensor() {
    Digital(35)
    Sharpen(25)
    Contrast(10)
    Highlights(6)
    grain(12, -40, 45)
    Bloom(8)
    Chromatic(12)
}

fun RecipeBuilder.toyLens() {
    Vignette(-35)
    SoftEdges(35)
    Chromatic(25)
    Grain(22)
}

fun RecipeBuilder.keepOnlyReds() {
    SatOrange(-100)
    SatYellow(-100)
    SatGreen(-100)
    SatAqua(-100)
    SatBlue(-100)
    SatPurple(-100)
    SatMagenta(-80)
    SatRed(40)
    Saturation(-30)
}

val EXPIRED_CASTS = listOf(330, 140, 55, 190, 20, 300)

fun castFor(seed: Int): Int = EXPIRED_CASTS[(seed and 0x7fffffff) % EXPIRED_CASTS.size]
