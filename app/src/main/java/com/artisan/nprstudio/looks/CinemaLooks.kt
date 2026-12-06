package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust.*
import com.artisan.nprstudio.lab.FrameStyle

private val CINEMA_VARIANTS = listOf(
    variant("Grade", "Just the color grade.") { },
    variant("Scope", "Wide 2.39:1 frame with black bars.") {
        frame(FrameStyle.Cinema); Vignette(-15); Halation(8)
    },
    variant("Film print", "Projected 35 mm print: grain, red halo, a little dust.") {
        Grain(16); Halation(14); Fade(4); Dust(10); SoftEdges(10); Contrast(4)
    }
)

val CINEMA_LOOKS = family(
    name = "Cinema",
    blurb = "Movie color grades, from blockbusters to art-house.",
    variants = CINEMA_VARIANTS
) {
    look("Blockbuster", "Teal shadows and orange skin, the summer-movie standard.") {
        Contrast(14); split(190, 22, 35, 18); HueOrange(-4); SatOrange(8); LumOrange(4); SatBlue(10)
        HueBlue(-10); SatGreen(-15); HueGreen(15); Saturation(-4); Blacks(-6); Rolloff(30)
    }
    look("Summer Action", "Brighter, hotter teal and orange.") {
        Temp(10); Contrast(18); Saturation(10); split(195, 18, 40, 20); Highlights(-10)
    }
    look("Bleach Bypass", "Skipped bleach: silver left in, color drained, contrast up.") {
        Saturation(-45); Contrast(35); Blacks(-12); Clarity(20); Highlights(-10); grain(18); Rolloff(20); Sharpen(10)
    }
    look("Green Code", "The green computer-world tint.") {
        Tint(-25); split(140, 22, 110, 16); Saturation(-20); Contrast(20); Blacks(-10); Temp(-4)
    }
    look("Paris Café", "Gold and green with bright reds, like a whimsical French film.") {
        Temp(16); Tint(-10); Saturation(14); SatRed(20); SatGreen(20); HueGreen(-10); split(110, 14, 45, 18)
        Contrast(10); Vignette(-15)
    }
    look("Pastel Hotel", "Symmetrical-storybook pastels: pink, butter yellow, soft contrast.") {
        Contrast(-10); Saturation(-4); Tint(6); Temp(6); split(340, 8, 50, 14); HueRed(8); LumRed(10)
        SatYellow(10); LumYellow(10); Fade(8); Highlights(-8)
    }
    look("Neon Rain", "Dark city in teal and magenta with glowing lights.") {
        Contrast(18); Exposure(-0.2); split(195, 26, 320, 18); Saturation(10); Blacks(-10); Bloom(25); Halation(10)
    }
    look("Orange Haze", "A dusty orange fog over everything.") {
        Temp(40); Saturation(-25); split(30, 30, 40, 26); Dehaze(-35); Contrast(-6); Bloom(15)
    }
    look("Wasteland", "Hot orange desert under a teal sky, hard contrast.") {
        Temp(20); Contrast(30); Saturation(18); SatOrange(20); SatBlue(20); HueBlue(-10); LumBlue(-15); Clarity(15)
    }
    look("Hong Kong Night", "Fluorescent green, neon red, grain and glow.") {
        Tint(-15); Temp(6); split(150, 16, 55, 12); Saturation(12); Contrast(12); grain(26); Halation(20); SatRed(16)
    }
    look("Moonlit", "Rich cyan and violet with glowing skin.") {
        split(185, 18, 300, 10); Saturation(16); Contrast(8); HueBlue(-15); SatAqua(20); Vibrance(10)
    }
    look("Desert Epic", "Beige and muted, with haze in the distance.") {
        Temp(18); Saturation(-30); Contrast(6); Dehaze(-15); split(35, 12, 40, 14); Fade(4)
    }
    look("Noir", "Hard black and white with deep shadows.") {
        blackAndWhite(); Contrast(35); Blacks(-20); Vignette(-30); grain(14); Clarity(10)
    }
    look("Selective Red", "Black and white, except anything red.") {
        keepOnlyReds(); Contrast(35); Blacks(-12)
    }
    look("Golden Western", "Dusty gold for frontier towns.") {
        Temp(25); Saturation(-20); split(30, 14, 45, 18); Contrast(14); grain(18); Dehaze(-10)
    }
    look("War Grit", "Cold, drained and harsh.") {
        Saturation(-55); Contrast(28); Temp(-8); split(200, 8, 50, 6); grain(26); Clarity(20); Sharpen(15)
    }
    look("Arctic Thriller", "Icy blue and very little color.") {
        Temp(-30); Saturation(-25); Contrast(12); split(210, 16, 200, 8)
    }
    look("Sickly City", "Green-yellow, low color, crushed blacks.") {
        Tint(-14); Temp(8); Saturation(-25); split(100, 14, 60, 12); Contrast(14); Blacks(-8)
    }
    look("Day for Night", "The old trick: shoot in daylight, grade it to look like night.") {
        Exposure(-1.2); Temp(-40); Saturation(-40); Contrast(14); Highlights(-40); split(220, 25, 210, 12)
    }
    look("Three-Strip", "1930s three-strip color: bold primaries, deep blacks.") {
        Saturation(30); Contrast(16); SatRed(20); SatBlue(15); SatGreen(10); Blacks(-10); Temp(4); Rolloff(30)
    }
    look("Two-Strip 1920s", "Early two-color film: only red-orange and blue-green survive.") {
        HueYellow(-35); HueGreen(35); HueBlue(-35); SatPurple(-60); SatMagenta(-40); split(180, 20, 20, 20)
        Contrast(10); Fade(6)
    }
    look("New Hollywood 70s", "Warm, grainy, low-contrast 70s cinema.") {
        Temp(16); Contrast(-8); Saturation(-10); Fade(10); grain(26); split(40, 10, 50, 12); Halation(10)
    }
    look("Neon 80s", "Magenta and electric blue.") {
        split(240, 20, 320, 20); Contrast(12); Saturation(14); Bloom(20)
    }
    look("Indie 90s", "Green tint, flat contrast, grain.") {
        Tint(-10); Contrast(-4); Saturation(-12); Fade(8); split(150, 10, 50, 8); grain(20)
    }
    look("Music Video", "Bright, glossy and saturated.") {
        Exposure(0.3); Contrast(10); Saturation(20); Highlights(-15); Bloom(20); Vibrance(15)
    }
    look("Prestige Drama", "Crushed blacks, muted color, teal shadows.") {
        Contrast(20); Blacks(-18); Saturation(-18); split(195, 12, 40, 8); Exposure(-0.15)
    }
    look("Horror Cold", "Dark, cold and green-grey.") {
        Exposure(-0.3); Temp(-14); Tint(-10); Saturation(-30); Contrast(18); Vignette(-35); grain(18)
    }
    look("Sci-Fi Blue", "Clean cold blue with white highlights.") {
        Temp(-20); Contrast(12); Saturation(-10); split(215, 16, 200, 6); Highlights(5)
    }
    look("Bollywood Bright", "Saturated warm color and glowing skin for song-and-dance scenes.") {
        Temp(10); Saturation(20); Vibrance(15); Contrast(8); LumOrange(10); SatRed(10); SatMagenta(15)
        Bloom(10); Highlights(-10)
    }
    look("Night Drive", "Pink and teal neon over warm street light.") {
        split(200, 22, 330, 18); Temp(6); Saturation(10); Contrast(12); Bloom(18); Halation(12)
    }
    look("Club Purple", "Purple-blue party light with glow.") {
        split(275, 24, 300, 14); Saturation(10); Contrast(10); Bloom(22)
    }
    look("Border Yellow", "Heavy yellow-orange heat.") {
        Temp(38); Tint(-6); Saturation(6); Contrast(16); split(45, 14, 50, 20)
    }
    look("Soft Coral", "Warm coral and red, soft and close.") {
        Temp(14); Tint(10); split(10, 12, 20, 14); Contrast(-8); Saturation(-4); Highlights(-10); Bloom(10)
    }
    look("Musical Dream", "Purple dusk skies and bold primary colors.") {
        split(250, 18, 320, 10); Saturation(18); Vibrance(15); Contrast(10); SatBlue(15); SatPurple(20)
    }
    look("Doll Pink", "Candy pink and bright.") {
        Tint(14); split(330, 14, 340, 14); Exposure(0.2); Saturation(12); SatMagenta(20); HueRed(12); LumRed(10)
        Contrast(4)
    }
    look("Theater Print", "Print film emulation: rich contrast, cyan shadows, warm highlights.") {
        Contrast(20); Blacks(-10); Saturation(4); split(185, 14, 40, 12); Rolloff(45); grain(10)
        rgbCurve("0,0 48,36 128,128 208,222 255,250")
    }
    look("Flat Log", "Ungraded camera log: grey and flat, the raw start of a grade.") {
        Contrast(-45); Saturation(-35); Fade(14); Highlights(-30); Shadows(30); Whites(-20); Blacks(20)
    }
    look("Natural Cold", "Natural light only: cool, crisp, low color.") {
        Temp(-12); Saturation(-20); Contrast(10); Clarity(10); split(205, 8, 50, 4)
    }
    look("Golden Hour Epic", "Warm backlight and glowing edges.") {
        Temp(18); Bloom(25); Highlights(-15); Contrast(6); Saturation(6); split(35, 8, 40, 18)
    }
    look("Anime Sky", "Bright saturated blue sky, clean whites.") {
        Saturation(18); SatBlue(25); LumBlue(-8); HueBlue(-6); Contrast(8); Exposure(0.15); Temp(-4)
        Highlights(-10); Vibrance(15)
    }
}
