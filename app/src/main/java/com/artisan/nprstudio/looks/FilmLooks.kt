package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust.*
import com.artisan.nprstudio.lab.BwFilter
import com.artisan.nprstudio.lab.recipe

private val COLOR_FILM_VARIANTS = listOf(
    variant("Box speed", "Shot and developed as the box says.") { },
    variant("Bright", "Shot a stop and a half over: airy, pastel, soft.") {
        Exposure(0.45); Highlights(-25); Shadows(20); Contrast(-10); Saturation(-6); Fade(4); Rolloff(20)
    },
    variant("Pushed", "Pushed two stops in the lab. Harder contrast, bigger grain.") {
        Contrast(22); Blacks(-10); Shadows(-8); Saturation(8); Grain(18); GrainSize(25); Highlights(5)
    },
    variant("Expired", "Years past its date: faded blacks, a color cast, more grain.") { seed ->
        Fade(12); Contrast(-10); Saturation(-18); Grain(16); GrainSize(15); Blacks(8)
        midtone(castFor(seed), 12); HighHue(castFor(seed + 1)); HighTint(8)
    },
    variant("Cross", "Developed in slide chemicals: yellow-green highlights, blue shadows.") {
        crossCurves(); Contrast(18); Saturation(20)
    },
    variant("Flash", "Direct on-camera flash: bright subject, dark background.") {
        Flash(55); Vignette(-20); Contrast(6)
    }
)

val COLOR_FILM_LOOKS = family(
    name = "Color Film",
    blurb = "Color negative stocks: soft highlights, grain and each film's own color.",
    variants = COLOR_FILM_VARIANTS
) {
    look("Warm Portrait 160", "Very soft contrast and quiet, natural skin.") {
        negativeFilm(); Temp(6); Contrast(-14); Saturation(-8); Vibrance(6); split(200, 6, 40, 8)
        HueOrange(-4); SatOrange(-6); LumOrange(6); grain(10, -30); Rolloff(50); Fade(5)
    }
    look("Warm Portrait 400", "The wedding film. Peachy skin, olive greens, soft blues.") {
        negativeFilm(); Temp(8); Tint(3); Contrast(-10); Saturation(-4); Vibrance(8); HueOrange(-5); SatOrange(-4)
        LumOrange(8); HueGreen(12); SatGreen(-15); HueBlue(-6); SatBlue(-10); split(205, 8, 40, 12)
        grain(18); Rolloff(50); Fade(6); Highlights(-10)
    }
    look("Warm Portrait 800", "Warmer and grainier, made for dim rooms.") {
        negativeFilm(); Temp(12); Contrast(-2); Saturation(4); split(195, 10, 35, 14); grain(30, 15)
        Fade(6); HueGreen(10); SatGreen(-10)
    }
    look("Vivid 100", "Saturated reds and deep blue skies with very fine grain.") {
        negativeFilm(); Contrast(18); Saturation(18); Vibrance(10); SatRed(15); HueRed(4); SatBlue(15); LumBlue(-12)
        HueBlue(-4); SatOrange(8); HueOrange(-6); grain(8, -40); Rolloff(30); Temp(3); split(220, 6, 35, 6)
    }
    look("Golden 200", "Yellow-gold summer snapshots.") {
        negativeFilm(); Temp(16); Contrast(4); Saturation(6); HueYellow(-6); SatYellow(12); LumYellow(6)
        HueGreen(-8); split(35, 8, 50, 18); grain(22)
    }
    look("Budget 200", "Cheap drugstore film. Warm, a bit muddy, grainy.") {
        negativeFilm(); Temp(12); Contrast(6); Saturation(-2); split(25, 6, 45, 14); grain(26, 10); Fade(6)
        Blacks(6); HueGreen(-6); SatBlue(-12)
    }
    look("Everyday 400", "Punchy, warm consumer film with visible grain.") {
        negativeFilm(); Temp(10); Contrast(12); Saturation(12); SatRed(10); SatYellow(10); grain(28, 10)
        split(210, 6, 40, 10); Rolloff(35)
    }
    look("Green 400", "Cool, contrasty, with emerald greens and teal shadows.") {
        negativeFilm(); Temp(-4); Tint(-6); Contrast(10); Saturation(6); HueGreen(10); SatGreen(12); HueBlue(-10)
        SatAqua(10); split(165, 10, 330, 4); grain(22); Rolloff(30)
    }
    look("Green 200", "Cool and pastel with a green lean.") {
        negativeFilm(); Temp(-6); Tint(-8); Contrast(2); Saturation(-4); split(160, 10, 60, 6); HueGreen(6)
        grain(20); Fade(6)
    }
    look("Pastel 400", "Mint greens, pale cyan sky, glowing skin.") {
        negativeFilm(); Exposure(0.2); Contrast(-18); Saturation(-10); Highlights(-15); Shadows(15); Tint(-4)
        Temp(-2); HueGreen(16); LumGreen(10); SatGreen(-12); HueBlue(-10); LumBlue(8); split(175, 10, 40, 6)
        Fade(10); grain(14); Rolloff(55)
    }
    look("Natural 160", "Neutral, a touch cool, low color.") {
        negativeFilm(); Temp(-3); Contrast(-10); Saturation(-10); HueGreen(6); split(190, 5, 45, 4)
        grain(10, -25); Rolloff(45)
    }
    look("True 100", "Accurate color and fine grain.") {
        negativeFilm(); Temp(-2); Contrast(6); Saturation(4); Vibrance(6); grain(8, -35); Rolloff(30)
    }
    look("Tungsten 800", "Night film. Street lights get red halos; daylight turns teal.") {
        negativeFilm(); Temp(-22); Tint(-4); Contrast(8); Saturation(6); Halation(55); grain(30, 15)
        split(190, 14, 30, 8); HueRed(4); SatBlue(10); Rolloff(30); Blacks(-4)
    }
    look("Daylight Cine 50", "Fine-grain movie stock: clean, slightly cool, faint halos.") {
        negativeFilm(); Temp(-4); Contrast(6); Saturation(6); Halation(30); grain(8, -35); split(200, 6, 35, 6)
        Rolloff(35)
    }
    look("Cine 250D", "Daylight movie stock, flat and wide, made for grading.") {
        negativeFilm(); Contrast(-8); Saturation(-6); Rolloff(55); Fade(4); split(195, 8, 40, 8); grain(14)
        Halation(12)
    }
    look("Cine 500T", "Tungsten movie stock: cool cast, soft contrast.") {
        negativeFilm(); Temp(-16); Contrast(-4); Saturation(-4); split(200, 12, 35, 8); grain(24); Halation(18)
        Rolloff(50)
    }
    look("Punchy 200", "Red-heavy European film with strong contrast.") {
        negativeFilm(); Temp(6); Contrast(14); Saturation(10); SatRed(20); HueRed(3); LumRed(-6); SatBlue(8)
        HueBlue(6); grain(24); split(220, 8, 20, 8)
    }
    look("Wild 800", "Saturated, contrasty, grainy, with dark corners.") {
        negativeFilm(); Temp(8); Contrast(18); Saturation(20); SatRed(12); grain(40, 25); Vignette(-25)
        Halation(10); split(250, 8, 30, 10)
    }
    look("Rose 100", "Soft film with pink skin and gentle color.") {
        negativeFilm(); Tint(8); split(320, 6, 20, 8); Contrast(-8); Saturation(-4); LumRed(6); grain(14)
    }
    look("Night 1600", "High-speed film for dark places. Muted color, heavy grain.") {
        negativeFilm(); Exposure(0.15); Contrast(-2); Saturation(-10); grain(45, 30, 10); split(160, 10, 40, 6)
        Shadows(10); Fade(6)
    }
    look("Ember 200", "New-old film with strong red halos and hard contrast.") {
        negativeFilm(); Contrast(16); Saturation(6); Halation(45); grain(34, 20); Temp(6); SatRed(12)
        split(15, 8, 30, 10); Rolloff(25)
    }
    look("Studio Neg 160", "Pro portrait film: low color, soft, neutral skin.") {
        negativeFilm(); Contrast(-12); Saturation(-14); Temp(-2); Rolloff(50); Fade(3); grain(8, -30)
    }
    look("Lab Scan Cool", "The cool minilab scanner look: cyan blues, minty greens.") {
        negativeFilm(); Temp(-6); Tint(-4); HueBlue(-12); HueGreen(10); SatAqua(12); Contrast(6); grain(18)
        split(185, 8, 330, 4)
    }
    look("Lab Scan Warm", "The warm minilab scanner look: golden skin, neutral greens.") {
        negativeFilm(); Temp(10); Tint(2); LumOrange(6); Contrast(8); Saturation(6); grain(18); split(30, 6, 45, 10)
    }
    look("Redscale", "Film loaded backwards: everything turns red, orange and yellow.") {
        negativeFilm(); Temp(45); Tint(10); Saturation(-20); Contrast(10); grain(30, 10)
        greenCurve("0,0 128,110 255,205"); blueCurve("0,0 128,30 255,90")
    }
    look("Holiday 400", "Bright everyday film for beach and travel snaps.") {
        negativeFilm(); Exposure(0.15); Temp(6); Contrast(10); Saturation(14); SatAqua(14); HueBlue(-6)
        grain(24); Highlights(-10)
    }
}

private val SLIDE_VARIANTS = listOf(
    variant("Box speed", "Developed normally.") { },
    variant("Pushed", "Pushed one stop: denser color, harder contrast.") {
        Contrast(14); Saturation(10); Blacks(-8); Grain(10); GrainSize(15)
    },
    variant("Faded", "An old slide from a box in the attic: magenta and faded.") {
        midtone(330, 14); Fade(10); Contrast(-12); Saturation(-15); Temp(4)
    },
    variant("Cross", "Slide film in negative chemicals: wild contrast, yellow-green cast.") {
        crossCurves(); Temp(10); Tint(-15); Contrast(20); Saturation(25)
    },
    variant("Projector", "Thrown on a screen by a warm bulb.") {
        Temp(14); Vignette(-40); VignetteSize(-20); Bloom(18); SoftEdges(25)
    }
)

val SLIDE_LOOKS = family(
    name = "Slide Film",
    blurb = "Reversal film: deep blacks, rich color, little room for mistakes.",
    variants = SLIDE_VARIANTS
) {
    look("Velvet 50", "Landscape slide film. Greens and blues at full strength.") {
        slideFilm(); Contrast(26); Saturation(26); Vibrance(10); SatGreen(18); LumGreen(-8); SatBlue(20)
        LumBlue(-14); SatRed(12); Temp(4); Tint(4); Blacks(-16)
    }
    look("Velvet 100", "Saturated, a little gentler than its slower sibling.") {
        slideFilm(); Contrast(20); Saturation(18); SatGreen(12); SatBlue(12); Tint(3)
    }
    look("Neutral 100", "Balanced, slightly cool, the all-round slide.") {
        slideFilm(); Contrast(14); Saturation(6); Temp(-4); Tint(2); Blacks(-8)
    }
    look("Soft Slide 100", "Soft slide film made for skin.") {
        slideFilm(); Contrast(6); Saturation(4); Highlights(-10); LumOrange(6); Temp(2)
    }
    look("Chrome 100", "Clean modern slide with a blue lean.") {
        slideFilm(); Temp(-8); Contrast(12); Saturation(10); SatBlue(14); HueBlue(-4); LumBlue(-6)
        split(220, 8, 200, 4)
    }
    look("Chrome 64", "Classic 1960s slide: warm reds, cyan skies, deep shadows.") {
        slideFilm(); Contrast(20); Blacks(-14); Temp(6); SatRed(18); HueRed(4); SatYellow(10); HueYellow(-4)
        HueBlue(-10); SatBlue(4); LumBlue(-10); split(200, 6, 40, 8); Saturation(6); Grain(10)
    }
    look("Chrome 25", "The slowest classic slide. Very deep blacks, very fine grain.") {
        slideFilm(); Contrast(22); Blacks(-18); Temp(4); SatRed(12); HueBlue(-8); grain(4, -50)
    }
    look("Warm Slide 100", "Warm consumer slide film.") {
        slideFilm(); Temp(6); Contrast(14); Saturation(10); SatYellow(8)
    }
    look("Cool Slide 100", "Cool consumer slide with bright greens.") {
        slideFilm(); Temp(-6); Contrast(12); Saturation(10); SatGreen(10); HueGreen(6)
    }
    look("Retro Slide 100", "Older European slide: soft, green-blue lean.") {
        slideFilm(); Contrast(8); Saturation(-4); Tint(-6); split(180, 10, 50, 6); Fade(4)
    }
    look("Wedding Slide 200", "Brighter slide stock with pastel tones.") {
        slideFilm(); Exposure(0.2); Contrast(6); Saturation(2); Highlights(-12); split(330, 4, 40, 8)
    }
}

private val MONO_VARIANTS = listOf(
    variant("No filter", "Plain panchromatic film.") { },
    variant("Yellow", "Yellow filter: slightly darker sky, nicer skin.") { bwFilter(BwFilter.Yellow) },
    variant("Orange", "Orange filter: darker sky, brighter skin and brick.") { bwFilter(BwFilter.Orange) },
    variant("Red", "Red filter: near-black sky, bright clouds, strong drama.") { bwFilter(BwFilter.Red); Contrast(6) },
    variant("Green", "Green filter: lighter leaves, darker lips and freckles.") { bwFilter(BwFilter.Green) }
)

val MONO_LOOKS = family(
    name = "Black & White",
    blurb = "Black-and-white films, each with five lens filter options.",
    variants = MONO_VARIANTS
) {
    look("Grit 400", "The classic press film: punchy contrast, gritty grain.") {
        blackAndWhite(); Contrast(22); Blacks(-8); grain(38, 15); Clarity(10)
    }
    look("Classic 400", "Moderate contrast and a forgiving, even grain.") {
        blackAndWhite(); Contrast(12); grain(32, 10)
    }
    look("Smooth 100", "Fine grain and crisp edges.") {
        blackAndWhite(); Contrast(10); grain(10, -40); Sharpen(15)
    }
    look("Smooth 400", "Fast film with tight grain.") {
        blackAndWhite(); Contrast(14); grain(18, -15)
    }
    look("Fine 100", "Silver highlights, deep blacks, almost no grain.") {
        blackAndWhite(); Contrast(16); Blacks(-12); grain(8, -45); Clarity(8); Whites(6)
    }
    look("Pan 50", "Slow film with glossy, high contrast.") {
        blackAndWhite(); Contrast(24); grain(6, -50); Blacks(-12); Whites(8)
    }
    look("Grain 3200", "Huge grain and soft contrast for dark rooms.") {
        blackAndWhite(); Contrast(-4); grain(60, 45); Shadows(10); Fade(4)
    }
    look("Press 3200", "Dramatic contrast with big grain.") {
        blackAndWhite(); Contrast(30); grain(55, 40); Blacks(-14)
    }
    look("Street 1600", "Pushed hard: crushed blacks, blown whites, rough grain.") {
        blackAndWhite(); Contrast(45); Blacks(-25); Whites(15); grain(50, 30); Clarity(20); Vignette(-20)
    }
    look("Soft 125", "Gentle contrast with a long grey scale.") {
        blackAndWhite(); Contrast(4); grain(18); Rolloff(45)
    }
    look("Docu 400", "Budget film. Softer contrast, more grain.") {
        blackAndWhite(); Contrast(6); grain(30, 20); Fade(4)
    }
    look("Silver Screen", "Old movie stock: deep blacks and dark corners.") {
        blackAndWhite(); Contrast(20); grain(26); Blacks(-10); Vignette(-12)
    }
    look("Matte 400", "Faded blacks and visible grain.") {
        blackAndWhite(); Contrast(-6); Fade(14); grain(26)
    }
    look("High Key 100", "Bright, light grey tones.") {
        blackAndWhite(); Exposure(0.4); Contrast(-10); Highlights(-10); Whites(20); grain(8)
    }
    look("Low Key Noir", "Mostly shadow, with small pools of light.") {
        blackAndWhite(); Exposure(-0.4); Contrast(28); Blacks(-20); Vignette(-30); grain(20)
    }
    look("Silver Gelatin", "A fine darkroom print: rich mid-greys, clean whites.") {
        blackAndWhite(); Contrast(14); Clarity(6); Highlights(-8); grain(12)
    }
    look("Newsprint 400", "Grainy, contrasty, a bit soft, like old newspaper photos.") {
        blackAndWhite(); Contrast(26); grain(40, 25); SoftEdges(15); Fade(6)
    }
}

private val DARKROOM_VARIANTS = listOf(
    variant("Print", "A fresh print.") { },
    variant("Faded", "Decades in an album: lifted blacks, yellowed paper.") {
        Fade(12); Contrast(-10); HighHue(50); HighTint(10)
    },
    replacing("Deep", "Longer in the toner bath: stronger color, firmer contrast.") { base, _ ->
        base.with(ShadowTint, base[ShadowTint] * 1.5f).with(HighTint, base[HighTint] * 1.4f) + recipe { Contrast(10) }
    }
)

val DARKROOM_LOOKS = family(
    name = "Darkroom",
    blurb = "Toned prints and old print processes.",
    variants = DARKROOM_VARIANTS
) {
    look("Sepia Print", "Warm brown toning.") {
        blackAndWhite(); split(30, 30, 38, 22); Contrast(6); Fade(4)
    }
    look("Selenium Print", "Purple-brown shadows and neutral highlights.") {
        blackAndWhite(); split(300, 14, 30, 4); Contrast(12); Blacks(-8)
    }
    look("Gold Toned", "Blue-black tones from gold toner.") {
        blackAndWhite(); split(215, 12, 210, 6); Contrast(10)
    }
    look("Split Toned", "Cool shadows, warm highlights.") {
        blackAndWhite(); split(250, 12, 35, 20)
    }
    look("Cyanotype", "Prussian blue, the blueprint process.") {
        blackAndWhite(); split(210, 50, 200, 28); Contrast(10); Whites(-6); grain(6)
    }
    look("Platinum Print", "Soft warm greys with a very long scale.") {
        blackAndWhite(); split(35, 10, 40, 8); Contrast(-10); Fade(6); Rolloff(50); Blacks(6)
    }
    look("Van Dyke Brown", "Dark chocolate brown.") {
        blackAndWhite(); split(25, 40, 30, 24); Contrast(8); Fade(3)
    }
    look("Lith Print", "Hard grainy shadows and soft peach highlights.") {
        blackAndWhite(); Contrast(25); Highlights(-20); split(20, 22, 15, 26); grain(30, 20); Blacks(-12)
    }
    look("Salt Print", "An 1840s print: soft, red-brown, low contrast.") {
        blackAndWhite(); split(20, 30, 30, 20); Contrast(-16); Fade(10); Bloom(10); Vignette(-18)
    }
    look("Albumen Print", "Victorian albums: purple-brown with yellowed whites.") {
        blackAndWhite(); split(330, 10, 45, 24); Contrast(6); Fade(6); Vignette(-22)
    }
    look("Warmtone Fiber", "Warm black on fiber paper.") {
        blackAndWhite(); split(40, 8, 45, 8); Contrast(10)
    }
    look("Coldtone Print", "Crisp cool black on resin paper.") {
        blackAndWhite(); split(220, 8, 210, 4); Contrast(14)
    }
    look("Tintype", "Wet plate on metal: dark, silvery, sharp in the middle, soft at the edges.") {
        blackAndWhite(BwFilter.Blue); Contrast(20); Exposure(-0.15); Vignette(-35); split(40, 10, 50, 6)
        SoftEdges(30); Dust(30); Clarity(15)
    }
}
