package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust.*

val FIX_LOOKS = family(
    name = "Fix",
    blurb = "One tap repairs for common photo problems.",
    variants = emptyList()
) {
    look("Tame Highlights", "Pulls a bright sky or a shiny face back down.") {
        Exposure(-0.4); Highlights(-50); Whites(-20); Contrast(8); Rolloff(40); Saturation(6)
    }
    look("Rescue Overexposed", "For washed-out shots. Areas that are pure white stay white; everything else gets its detail back.") {
        Exposure(-0.6); Highlights(-80); Whites(-15); Contrast(14); Rolloff(60); Dehaze(12); Saturation(10); Blacks(-8)
    }
    look("Brighten Dark Photo", "Lifts a dim photo without blowing out the sky.") {
        Exposure(0.7); Shadows(40); Highlights(-20); Blacks(6); Vibrance(8)
    }
    look("Rescue Underexposed", "Strong lift for very dark shots, with noise cleanup.") {
        Exposure(1.3); Shadows(50); Highlights(-40); Denoise(25); Blacks(10); Vibrance(10)
    }
    look("Fix Backlit", "Subject too dark against a bright window or sky.") {
        Shadows(70); Highlights(-50); Exposure(0.2); Clarity(10); Vibrance(10)
    }
    look("Remove Haze", "Cuts through fog, smog and window glare.") {
        Dehaze(45); Contrast(8); Vibrance(10); Blacks(-6)
    }
    look("Add Punch", "Flat photo in, crisp photo out.") {
        Contrast(20); Clarity(12); Vibrance(18); Blacks(-10); Whites(8)
    }
    look("Soften Harsh Light", "Midday sun with hard shadows? This evens it out.") {
        Contrast(-18); Highlights(-35); Shadows(25); Clarity(-8)
    }
    look("Warm Up", "Adds warmth to a cold or bluish photo.") {
        Temp(18)
    }
    look("Cool Down", "Takes the yellow out of a too-warm photo.") {
        Temp(-18)
    }
    look("Fix Yellow Indoor Light", "Neutralizes the orange cast of bulbs at night.") {
        Temp(-40); Tint(4); Saturation(-4)
    }
    look("Fix Blue Shade", "Open shade and cloudy days turn skin blue. This warms it back.") {
        Temp(28); Tint(4)
    }
    look("Fix Green Tint", "Office tube lights leave a green cast; this removes it.") {
        Tint(30); Temp(4)
    }
    look("Fix Pink Tint", "Removes a magenta cast from screens and cheap LEDs.") {
        Tint(-25)
    }
    look("Clean Night Noise", "Smooths the color speckles in low-light phone shots.") {
        Denoise(60); Sharpen(10); Shadows(10)
    }
    look("Sharpen Details", "More bite in hair, leaves and text.") {
        Sharpen(50); Clarity(15)
    }
    look("Natural Skin", "Brighter, calmer skin tones without the plastic look.") {
        LumOrange(12); SatOrange(-10); HueOrange(-3); Clarity(-10); Denoise(15)
    }
    look("Deeper Sky", "Darker, bluer sky with clouds that stand out.") {
        LumBlue(-25); SatBlue(20); Highlights(-25); Dehaze(10)
    }
    look("Greener Greens", "Fresher grass and leaves.") {
        SatGreen(25); LumGreen(8); HueGreen(-4)
    }
    look("Restore Old Photo", "For scans of faded color prints: deeper blacks, less yellow.") {
        Blacks(-30); Whites(20); Contrast(18); Temp(-20); Saturation(20); Dehaze(15); Denoise(15)
    }
    look("Clean Old B&W Scan", "Neutral grey tones and solid blacks for old black-and-white prints.") {
        Mono(100); Contrast(22); Blacks(-20); Whites(15); Denoise(20)
    }
    look("Undo Phone Processing", "Tones down the over-sharpened, over-bright phone camera look.") {
        Clarity(-18); Saturation(-12); Contrast(6); Highlights(10); Shadows(-10); Grain(6)
    }
    look("Brighter Faces", "Lifts shadows and skin tones a little.") {
        Shadows(25); LumOrange(15); Exposure(0.1)
    }
}
