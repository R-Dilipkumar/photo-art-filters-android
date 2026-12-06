package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust.*
import com.artisan.nprstudio.lab.BwFilter
import com.artisan.nprstudio.lab.CropRatio
import com.artisan.nprstudio.lab.FrameStyle
import com.artisan.nprstudio.lab.Stamp

private val VINTAGE_VARIANTS = listOf(
    variant("Fresh", "As it looked when it was new.") { },
    variant("Aged", "Years later: faded, warmer, softer.") {
        Fade(10); Saturation(-12); Temp(8); Contrast(-8); Grain(6)
    },
    variant("Damaged", "Scratched and spotted, like a print kept loose in a drawer.") {
        Dust(55); Fade(6); Vignette(-15)
    }
)

val VINTAGE_LOOKS = family(
    name = "Vintage",
    blurb = "Photos as they looked in other decades.",
    variants = VINTAGE_VARIANTS
) {
    look("Autochrome 1910", "The first color process: dotty, pastel, soft.") {
        Saturation(-30); split(40, 10, 50, 14); SoftEdges(20); grain(45, 40, 60); Fade(10); Contrast(-10)
        Vignette(-25)
    }
    look("Hand-Tinted 1930", "Black and white with brushed-on color.") {
        Mono(70); Saturation(-20); split(30, 10, 40, 10); Contrast(6); Fade(8); Vignette(-20)
    }
    look("Lantern Slide 1910", "Hand-colored glass slide on a projector.") {
        Mono(60); split(210, 14, 45, 10); Vignette(-40); SoftEdges(30); Dust(25)
    }
    look("Studio Color 1939", "Bold studio color from the golden age.") {
        Saturation(30); Contrast(14); SatRed(20); SatYellow(15); Temp(6); Blacks(-10)
    }
    look("Wartime Color 1943", "Muted European color film with a green-blue cast.") {
        Saturation(-14); Tint(-8); Temp(-4); split(170, 12, 60, 10); Contrast(6); grain(18)
    }
    look("Newsreel 1940", "Black-and-white news footage.") {
        blackAndWhite(); Contrast(20); grain(34, 15); Dust(40); Vignette(-30); SoftEdges(20)
    }
    look("Chrome Slide 1955", "A 50s slide: warm reds, deep blacks.") {
        Temp(8); Contrast(18); SatRed(20); HueBlue(-10); Blacks(-12); grain(10)
    }
    look("Magazine 1958", "Printed magazine color: warm with strong reds.") {
        Temp(8); Saturation(10); SatRed(15); Contrast(12); Fade(6); grain(12)
    }
    look("Postcard 1960", "Over-bright printed postcard with a wavy edge.") {
        frame(FrameStyle.Deckle); Saturation(25); SatBlue(20); HueBlue(-10); Temp(4); Contrast(10); Fade(4)
    }
    look("Faded Print 1965", "The cyan dye has faded, so everything drifts to magenta.") {
        Tint(18); Temp(10); Saturation(-20); Fade(14); Contrast(-14); split(330, 10, 20, 16); grain(14); Vignette(-15)
    }
    look("Slide Fade 1968", "An old slide gone red, with blues almost gone.") {
        Tint(20); Temp(6); SatBlue(-40); SatAqua(-30); Contrast(10); Fade(8)
    }
    look("Square Print 1972", "Square snapshot with a rounded white border.") {
        crop(CropRatio.Square); frame(FrameStyle.RetroPrint); Temp(14); Saturation(-12); Fade(12)
        split(40, 10, 50, 18); Contrast(-6); grain(16)
    }
    look("Instamatic 1968", "Square cartridge-camera prints: cyan lean, soft.") {
        crop(CropRatio.Square); Temp(-4); Saturation(-10); split(180, 10, 40, 10); Fade(10); SoftEdges(15)
    }
    look("Soviet Color 1970", "Eastern-bloc film: green cast, muted, grainy.") {
        Tint(-12); Saturation(-20); split(150, 12, 50, 10); grain(28); Fade(8)
    }
    look("Photo Booth 1970", "A booth strip: flash, hard contrast, black and white.") {
        blackAndWhite(); Contrast(24); Flash(40); grain(20); Vignette(-10)
    }
    look("Snapshot 1977", "Warm orange-yellow family snapshot.") {
        Temp(20); Tint(4); Saturation(-16); Fade(12); split(30, 12, 45, 18); Contrast(-10); grain(18)
    }
    look("Drugstore Print 1984", "Glossy one-hour lab print with a white border.") {
        frame(FrameStyle.WhiteBorder); Temp(8); Contrast(12); Saturation(12); grain(16)
    }
    look("Mall Studio 1992", "Soft-focus portrait studio, pink and glowing.") {
        Tint(6); Temp(-4); Bloom(20); SoftEdges(20); Saturation(4); Contrast(-4)
    }
    look("Holiday 1996", "90s holiday print with the date burned in.") {
        frame(FrameStyle.WhiteBorder); stamp(Stamp.Orange); Temp(8); Saturation(10); Contrast(8)
        split(160, 6, 45, 8); grain(20)
    }
    look("Inkjet 2001", "Home-printed photo: oversaturated with a cyan shift.") {
        Saturation(20); Tint(-8); Contrast(10); Digital(30); Fade(4)
    }
    look("Wallet Photo", "Carried for years: yellowed, faded, worn.") {
        frame(FrameStyle.RetroPrint); Temp(18); Saturation(-30); Fade(16); Contrast(-10); Dust(30); Vignette(-20)
    }
    look("Sun-Bleached", "Left in a sunny window: blues gone, everything pale.") {
        Exposure(0.3); Saturation(-40); Fade(20); SatBlue(-50); Temp(10); Contrast(-18); Highlights(10)
    }
    look("Blue-Sensitive Plate", "Early glass plate: reds go black, skies go white.") {
        blackAndWhite(BwFilter.Blue); Contrast(16); Vignette(-30); SoftEdges(25); split(40, 8, 45, 10); grain(14)
    }
    look("Album Page 1950", "Black-and-white print on a deckled card.") {
        frame(FrameStyle.Deckle); blackAndWhite(); Contrast(12); split(40, 8, 45, 12); Fade(6); grain(12)
    }
}

private val MOOD_VARIANTS = listOf(
    variant("Regular", "As designed.") { },
    variant("Light", "Brighter and airier.") {
        Exposure(0.35); Highlights(-20); Shadows(25); Contrast(-12); Fade(6); Saturation(-6)
    },
    variant("Dark", "Darker and moodier.") {
        Exposure(-0.3); Contrast(14); Shadows(-15); Blacks(-10); Saturation(-10); Vignette(-25); Highlights(-10)
    }
)

val MOOD_LOOKS = family(
    name = "Mood & Scenery",
    blurb = "Looks for places, weather and times of day.",
    variants = MOOD_VARIANTS
) {
    look("Golden Hour", "The last hour of sun.") {
        Temp(20); Tint(4); Saturation(8); Highlights(-10); Shadows(8); split(30, 6, 40, 16); Bloom(10)
    }
    look("Blue Hour", "Just after sunset: deep blue with warm lights.") {
        Temp(-18); Tint(6); Saturation(6); split(225, 14, 260, 8); Contrast(6)
    }
    look("Sunset Fire", "Pushes orange and red skies further.") {
        Temp(24); Tint(10); Saturation(24); SatOrange(15); SatRed(15); Contrast(12); Highlights(-15); Dehaze(10)
    }
    look("Misty Morning", "Soft fog and pale color.") {
        Dehaze(-30); Contrast(-10); Saturation(-14); Temp(-6); Highlights(-5); Shadows(10); Fade(8)
    }
    look("Rainy Day", "Cool, wet and grey.") {
        Temp(-14); Saturation(-24); Contrast(4); split(210, 12, 200, 6); Clarity(8); Blacks(-6)
    }
    look("Moody Forest", "Dark teal-green woods.") {
        Exposure(-0.2); Contrast(14); Saturation(-14); HueGreen(16); SatGreen(-20); LumGreen(-14); HueYellow(-12)
        split(170, 12, 45, 8); Blacks(-10); Clarity(10)
    }
    look("Autumn Gold", "Turns green leaves toward yellow and orange.") {
        Temp(14); HueOrange(-4); SatOrange(20); HueYellow(-12); SatYellow(15); HueGreen(-25); SatGreen(-10); Contrast(8)
    }
    look("Spring Bloom", "Fresh greens and bright flowers.") {
        Exposure(0.15); Saturation(12); Vibrance(15); HueGreen(-6); LumGreen(10); SatMagenta(15); LumRed(5)
        Contrast(-4); Highlights(-10)
    }
    look("Winter Frost", "Cold, bright and clean.") {
        Temp(-16); Saturation(-20); Exposure(0.2); Whites(10); split(210, 12, 200, 6); Clarity(6)
    }
    look("Summer Beach", "Turquoise water and bright sand.") {
        Exposure(0.2); Temp(6); Saturation(14); HueBlue(-10); SatAqua(20); LumAqua(10); Highlights(-15); Vibrance(12)
    }
    look("Tropical", "Lush greens and clear water.") {
        Saturation(22); Vibrance(18); HueGreen(-10); SatGreen(20); SatAqua(20); HueBlue(-8); Contrast(10); Temp(6)
    }
    look("Desert Dust", "Dry and warm, with the blue taken out.") {
        Temp(16); Saturation(-12); HueOrange(-4); SatOrange(10); SatBlue(-20); Dehaze(-10); Contrast(6)
        split(35, 8, 40, 10)
    }
    look("Mountain Clear", "Crisp air and far-off detail.") {
        Dehaze(25); Clarity(15); Saturation(8); SatBlue(12); LumBlue(-10); Contrast(10); Temp(-4)
    }
    look("City Neon", "Signs glow in teal and pink.") {
        split(200, 16, 320, 14); Saturation(20); Contrast(14); Exposure(-0.1); Bloom(18); Halation(8); Blacks(-10)
    }
    look("Night Lights", "Brighter night shots with tamed lamps.") {
        Exposure(0.2); Shadows(25); Highlights(-30); Saturation(12); Bloom(15); Denoise(30); Temp(-6)
    }
    look("Coffee Shop", "Warm browns and low color.") {
        Temp(12); Saturation(-16); Contrast(6); split(30, 14, 40, 10); Fade(8); HueOrange(-4); Blacks(4)
    }
    look("Candlelight", "Warm, low and glowing.") {
        Temp(30); Tint(6); Exposure(-0.15); Saturation(-6); Vignette(-30); Bloom(18); Shadows(10)
    }
    look("Pastel Dream", "Soft pinks and baby blues.") {
        Exposure(0.25); Contrast(-18); Saturation(-10); Fade(12); Highlights(-15); split(300, 8, 190, 8)
        LumRed(8); LumBlue(12); Tint(4)
    }
    look("Dark Academia", "Old library browns and olive greens.") {
        Temp(10); Saturation(-30); Contrast(12); Exposure(-0.2); split(30, 14, 40, 8); HueGreen(14); SatGreen(-20)
        Vignette(-20); grain(12)
    }
    look("Cottage Garden", "Soft, warm and floral.") {
        Temp(10); Saturation(-6); HueGreen(-8); LumGreen(8); Fade(10); Contrast(-8); Bloom(12); split(60, 6, 45, 10)
    }
    look("Vapor Pink", "Purple and pink with a glow.") {
        split(280, 18, 330, 20); Saturation(16); Tint(12); Contrast(-4); Bloom(15)
    }
    look("Cyber Night", "Hard teal and magenta with color fringes.") {
        split(190, 22, 300, 20); Saturation(20); Contrast(18); Exposure(-0.2); Bloom(18); Chromatic(15)
    }
    look("Ocean Deep", "Deep blues and clear aqua.") {
        Temp(-10); HueBlue(-10); SatBlue(20); LumBlue(-15); SatAqua(20); HueAqua(6); Contrast(10); Clarity(8)
    }
    look("Lavender Field", "Lifts purples and violets.") {
        split(270, 12, 300, 10); SatPurple(25); LumPurple(10); Temp(-4); Tint(6); Exposure(0.1)
    }
    look("Cherry Blossom", "Light pink and airy.") {
        Exposure(0.2); Tint(8); LumRed(12); SatRed(-10); HueRed(8); SatMagenta(10); LumMagenta(10); Contrast(-6)
        Highlights(-10)
    }
    look("Monsoon Green", "Rain-soaked greens and grey skies.") {
        Temp(-6); Tint(-6); Saturation(10); SatGreen(25); HueGreen(6); LumGreen(-6); Contrast(10); Clarity(8)
        split(160, 10, 200, 6); Dehaze(8)
    }
    look("Festival Lights", "Lamps, candles and strings of light, all glowing.") {
        Temp(16); Saturation(18); Bloom(22); Halation(10); Shadows(10); Highlights(-15); SatOrange(15); SatYellow(10)
    }
    look("Dreamy Infrared", "Black and white infrared: white leaves, dark sky, glow.") {
        blackAndWhite(BwFilter.Infrared); Bloom(35); Contrast(14); Exposure(0.15)
    }
    look("Storm", "Dark dramatic sky before rain.") {
        Exposure(-0.15); Contrast(20); Highlights(-35); Clarity(20); Dehaze(15); Saturation(-18); Temp(-8); LumBlue(-20)
    }
    look("Snow Day", "Bright white snow that stays white.") {
        Exposure(0.35); Temp(-8); Whites(15); Saturation(-6); split(210, 10, 200, 4); Contrast(4)
    }
    look("Neon Arcade", "Saturated reds and blues under arcade light.") {
        split(240, 18, 350, 16); Saturation(24); Contrast(12); Bloom(16); Exposure(-0.1)
    }
}
