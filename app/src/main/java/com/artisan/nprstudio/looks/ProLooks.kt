package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust.*
import com.artisan.nprstudio.lab.BwFilter

private val PRO_VARIANTS = listOf(
    variant("Natural", "As designed.") { },
    variant("Warm", "Shifted toward gold.") { Temp(12); Tint(3); HighHue(40); HighTint(6) },
    variant("Cool", "Shifted toward blue.") { Temp(-12); ShadowHue(210); ShadowTint(6) },
    variant("Matte", "Lifted blacks for a softer print.") { Fade(14); Contrast(-8); Blacks(6) }
)

val PRO_LOOKS = family(
    name = "Pro Edits",
    blurb = "Styles that wedding, portrait, food and travel photographers sell as presets.",
    variants = PRO_VARIANTS
) {
    look("Clean Bright", "Bright and true to life. A safe start for almost any photo.") {
        Exposure(0.25); Contrast(6); Highlights(-20); Shadows(20); Whites(10); Blacks(-6); Vibrance(12); Clarity(6)
    }
    look("Light & Airy", "Pale, soft and bright, the wedding-blog look.") {
        Exposure(0.45); Contrast(-14); Highlights(-30); Shadows(30); Whites(12); Saturation(-10); Temp(4)
        LumOrange(10); LumBlue(12); Fade(4)
    }
    look("Dark & Moody", "Deep shadows, muted greens, quiet color.") {
        Exposure(-0.3); Contrast(16); Highlights(-30); Shadows(-10); Blacks(-12); Saturation(-20)
        HueGreen(14); SatGreen(-30); LumGreen(-20); split(200, 8, 40, 8); Vignette(-20)
    }
    look("Matte Film", "Faded blacks and fine grain.") {
        Fade(14); Contrast(-8); Saturation(-8); grain(12); split(200, 6, 40, 8); Rolloff(30)
    }
    look("Rich Contrast", "Strong blacks, bright whites, full color.") {
        Contrast(26); Blacks(-14); Whites(10); Clarity(12); Vibrance(10); Highlights(-15)
    }
    look("Crisp Detail", "Extra texture for architecture and landscapes.") {
        Clarity(25); Sharpen(35); Dehaze(8); Contrast(8); Vibrance(8)
    }
    look("Soft Glow", "A gentle haze over the highlights.") {
        Bloom(25); Contrast(-8); Highlights(-10); Saturation(-4); Temp(4); Clarity(-15)
    }
    look("Warm Wedding", "Bright, creamy skin and soft highlights.") {
        Exposure(0.2); Temp(10); Contrast(-6); Highlights(-25); Shadows(15); LumOrange(12); SatOrange(-8)
        HueOrange(-4); Saturation(-6); Fade(4)
    }
    look("Peach Tone", "Warm pink-orange cast with soft contrast.") {
        Temp(10); Tint(6); split(20, 8, 25, 14); LumOrange(8); SatOrange(-6); Contrast(-6); Fade(6)
    }
    look("Bronze", "Metallic warmth with low color.") {
        Temp(20); Saturation(-14); Contrast(16); split(30, 12, 40, 14); Clarity(10); SatOrange(10)
    }
    look("Chocolate", "Brown shadows, dark and rich.") {
        Temp(12); Saturation(-22); Contrast(14); Exposure(-0.15); split(25, 18, 35, 10); Blacks(-8)
    }
    look("Olive", "Greens pushed to khaki, a little faded.") {
        Tint(-8); Temp(8); HueGreen(-14); SatGreen(-20); HueYellow(-10); split(80, 10, 50, 8); Contrast(6); Fade(6)
    }
    look("Teal Moody", "Teal shadows and warm skin.") {
        split(185, 18, 35, 8); Saturation(-14); Contrast(14); HueGreen(20); HueBlue(-14); SatOrange(6); Exposure(-0.15)
    }
    look("Faded Teal", "Soft blue-green fade.") {
        Fade(12); split(180, 14, 40, 10); Contrast(-10); Saturation(-10)
    }
    look("Creamy", "Low contrast, warm whites.") {
        Temp(8); Tint(2); Highlights(-25); Whites(-10); Contrast(-10); Fade(8); split(45, 6, 50, 10); Saturation(-6)
    }
    look("Honey", "Golden highlights and warm yellows.") {
        Temp(16); split(40, 10, 50, 16); SatYellow(10); LumYellow(8); Contrast(4); Saturation(4)
    }
    look("Vanilla", "Pale and calm with little color.") {
        Exposure(0.2); Temp(6); Saturation(-14); Fade(8); Highlights(-15); Contrast(-8)
    }
    look("Dusty Rose", "Muted pink with faded blacks.") {
        Tint(10); split(340, 10, 20, 10); Saturation(-18); Fade(10); Contrast(-6); LumRed(6)
    }
    look("Sage", "Soft grey-green, low color.") {
        Tint(-6); HueGreen(10); SatGreen(-30); LumGreen(8); Saturation(-10); Fade(8); Contrast(-4)
    }
    look("Sandstone", "Dry beige tones.") {
        Temp(12); Saturation(-16); split(35, 10, 40, 8); Contrast(6); Dehaze(-6)
    }
    look("Copper", "Orange skin and metal, blues turned down.") {
        Temp(18); Tint(4); SatOrange(18); HueOrange(4); SatBlue(-30); Contrast(12); split(25, 10, 30, 8)
    }
    look("Slate", "Cold blue-grey with firm contrast.") {
        Temp(-10); Saturation(-30); Contrast(14); Clarity(12); split(210, 10, 200, 4)
    }
    look("Glossy Magazine", "Polished skin and clean, full color.") {
        Contrast(14); Saturation(10); Vibrance(10); Highlights(-20); Shadows(10); Clarity(8); Whites(8); LumOrange(8)
    }
    look("Fashion Editorial", "Hard contrast, low color, sharp detail.") {
        Contrast(22); Saturation(-18); Blacks(-12); Clarity(15); split(220, 8, 40, 6); Sharpen(20)
    }
    look("Food Warm", "Golden, appetizing tones for cooked food.") {
        Temp(10); Vibrance(20); Saturation(8); Contrast(10); Highlights(-12); Shadows(10); Clarity(8); SatOrange(10)
    }
    look("Food Fresh", "Bright greens for salads and fruit.") {
        Exposure(0.2); Vibrance(18); Contrast(8); SatGreen(12); Temp(2); Clarity(10); Highlights(-10)
    }
    look("Product White", "Clean white background, true color.") {
        Exposure(0.3); Whites(20); Highlights(-10); Contrast(10); Saturation(4); Clarity(6); Temp(-2)
    }
    look("Real Estate Bright", "Bright rooms with the windows still visible.") {
        Exposure(0.3); Shadows(40); Highlights(-40); Whites(10); Clarity(10); Vibrance(10); Temp(-2); Dehaze(8)
    }
    look("Portrait Clean", "Even skin and a little more light on faces.") {
        Exposure(0.15); Contrast(4); Highlights(-15); Shadows(10); LumOrange(10); SatOrange(-6); Clarity(-10); Vibrance(6)
    }
    look("Portrait Glow", "Soft glowing skin.") {
        Bloom(18); LumOrange(12); Temp(6); Highlights(-15); Clarity(-15); Contrast(-4)
    }
    look("Street Gritty", "Hard light, low color, texture everywhere.") {
        Contrast(24); Clarity(30); Saturation(-30); Sharpen(25); grain(18); Vignette(-18); Blacks(-10)
    }
    look("Travel Vivid", "Clear air and full color.") {
        Vibrance(25); Saturation(10); Dehaze(12); Clarity(10); Contrast(10); Highlights(-15)
    }
    look("Landscape Punch", "Detailed land, deep blue sky.") {
        Dehaze(15); Clarity(18); Vibrance(20); Contrast(14); Highlights(-25); Shadows(20); SatBlue(10); LumBlue(-12)
    }
    look("Sky Drama", "Darkens the sky and brings out clouds.") {
        LumBlue(-30); SatBlue(20); Highlights(-30); Clarity(15); Dehaze(12); Contrast(10)
    }
    look("HDR Look", "Everything visible, from bright sky to dark corners.") {
        Shadows(60); Highlights(-60); Clarity(40); Vibrance(20); Contrast(-10); Dehaze(10); Whites(10); Blacks(-10)
    }
    look("Soft Skin", "Smooths skin texture for close portraits.") {
        Denoise(35); Clarity(-25); LumOrange(10); SatOrange(-8); Highlights(-10)
    }
    look("Night Portrait", "Brighter faces in low light, with less noise.") {
        Exposure(0.2); Shadows(20); Denoise(30); Temp(-4); Contrast(6); Bloom(10)
    }
    look("Golden Portrait", "Late-sun warmth on skin.") {
        Temp(12); LumOrange(10); split(35, 6, 40, 12); Highlights(-12); Bloom(10)
    }
    look("Black & White Pro", "Clean black and white with a yellow filter for skies.") {
        blackAndWhite(BwFilter.Yellow); Contrast(18); Clarity(12); Highlights(-10); Blacks(-10)
    }
    look("Minimal White", "Bright, nearly colorless, very clean.") {
        Exposure(0.35); Contrast(-6); Saturation(-30); Whites(15); Highlights(-10); Fade(4)
    }
}
