package com.artisan.nprstudio.looks

import com.artisan.nprstudio.lab.Adjust.*
import com.artisan.nprstudio.lab.CropRatio
import com.artisan.nprstudio.lab.FrameStyle
import com.artisan.nprstudio.lab.LeakColor
import com.artisan.nprstudio.lab.Stamp

private val INSTANT_VARIANTS = listOf(
    variant("Fresh", "A new pack, shot at room temperature.") { },
    variant("Expired", "Old pack: faded, with a pink, orange or cyan shift.") { seed ->
        Fade(14); Saturation(-18); Contrast(-10); midtone(listOf(340, 20, 190)[(seed and 0x7fffffff) % 3], 16)
        Dust(15); Grain(8)
    },
    variant("Cold day", "Developed in the cold: blue cast, low contrast.") {
        Temp(-18); Contrast(-14); Saturation(-8); ShadowHue(220); ShadowTint(12)
    },
    variant("Hot day", "Developed in the heat: yellow-red tint, washed out.") {
        Temp(18); Tint(6); Saturation(-6); Fade(8); HighHue(40); HighTint(14)
    },
    variant("Dark", "Underexposed by the camera's meter.") {
        Exposure(-0.5); Contrast(8); Shadows(-10); Saturation(-4)
    },
    variant("Washed out", "Too much light. Pale and soft.") {
        Exposure(0.5); Highlights(-10); Contrast(-14); Fade(6); Saturation(-12)
    }
)

val INSTANT_LOOKS = family(
    name = "Instant",
    blurb = "Instant prints with their frames. Pick a frame color in the Frame tab.",
    variants = INSTANT_VARIANTS
) {
    look("Classic Instant", "The white-framed square everyone knows: soft, creamy, cyan shadows.") {
        frame(FrameStyle.Instant); Contrast(-8); Saturation(-6); Temp(4); split(185, 14, 45, 12); Fade(8)
        Rolloff(45); Bloom(10); Vignette(-18); grain(10); SoftEdges(15); Highlights(-10)
    }
    look("Dreamy 70s Instant", "Folding-camera film from the 70s. Warm and dreamy.") {
        frame(FrameStyle.Instant); Temp(10); Contrast(-12); Saturation(-10); split(30, 8, 40, 16); Fade(12)
        Bloom(18); SoftEdges(25); Vignette(-22)
    }
    look("Square Instant", "Sharper square prints with clean color.") {
        frame(FrameStyle.InstantSquare); Temp(-4); Contrast(6); Saturation(4); split(200, 8, 50, 4); Rolloff(30)
        grain(8)
    }
    look("Mini Instant", "Credit-card-sized prints. Cool, bright and crisp.") {
        frame(FrameStyle.InstantMini); Temp(-8); Contrast(4); Exposure(0.1); split(210, 10, 200, 4)
        Saturation(2); Highlights(-5)
    }
    look("Wide Instant", "Wide-format prints for groups and views.") {
        frame(FrameStyle.InstantWide); Temp(-5); Contrast(6); Saturation(4)
    }
    look("Peel Pack", "Peel-apart pack film with dark chemical edges.") {
        frame(FrameStyle.PeelApart); Temp(-6); Contrast(10); Saturation(6); split(190, 12, 60, 6); grain(12)
    }
    look("Peel Pack B&W", "Black-and-white peel-apart film.") {
        frame(FrameStyle.PeelApart); Mono(100); Contrast(16); grain(20); split(40, 6, 45, 4)
    }
    look("Instant B&W", "Black-and-white instant with a slight warm tone.") {
        frame(FrameStyle.Instant); Mono(100); Contrast(10); split(35, 8, 40, 6); Fade(6); Vignette(-15)
    }
    look("First Batch", "The unstable first runs of revived instant film: heavy casts, low contrast.") {
        frame(FrameStyle.Instant); Temp(14); Tint(8); Contrast(-18); Saturation(-22); split(200, 18, 40, 24)
        Fade(18); Bloom(12); Dust(20); Vignette(-25); SoftEdges(20)
    }
    look("Blue Duochrome", "Two-tone instant: blue and black.") {
        frame(FrameStyle.Instant); Mono(100); split(220, 40, 215, 25); Contrast(8); Fade(6)
    }
}

private val DIGICAM_VARIANTS = listOf(
    variant("Daylight", "Outside on a sunny day.") { },
    variant("Flash", "Pop-up flash at close range.") {
        Flash(65); Vignette(-30); Contrast(8); Temp(-4)
    },
    variant("Night", "Night shot with a tiny sensor: noise and glowing lights.") {
        Exposure(-0.35); Grain(25); GrainColor(30); Blacks(-10); Shadows(10); Bloom(15); Temp(6)
    },
    variant("Indoor", "Auto white balance gives up under house lights.") {
        Temp(30); Tint(-4); Saturation(-6); Grain(10); GrainColor(15); Exposure(-0.1)
    },
    variant("Cloudy", "Grey sky blown to white, cool shadows.") {
        Temp(-10); Contrast(-10); Saturation(-10); Exposure(0.1); Highlights(10)
    }
)

val DIGICAM_LOOKS = family(
    name = "Digicam",
    blurb = "2000s pocket cameras with small CCD sensors and an orange date stamp.",
    variants = DIGICAM_VARIANTS
) {
    look("Silver Pocket 2003", "Warm-neutral pocket camera with punchy JPEGs.") {
        ccdSensor(); stamp(Stamp.Orange); Temp(4); Tint(3); Saturation(10); Contrast(12)
    }
    look("Blue Steel 2005", "Cool, crisp and very saturated.") {
        ccdSensor(); stamp(Stamp.Orange); Temp(-12); Saturation(14); Contrast(14); SatBlue(15); Sharpen(35)
    }
    look("Warm Compact 2006", "Warm skin and teal-green leaves.") {
        ccdSensor(); stamp(Stamp.Orange); Temp(8); Saturation(8); HueGreen(8); SatGreen(10); LumOrange(6)
        Contrast(6)
    }
    look("Clean Compact 2004", "Neutral, slightly green, honest color.") {
        ccdSensor(); stamp(Stamp.Orange); Tint(-4); Saturation(4); Contrast(8)
    }
    look("Pink Flip 2006", "Bright pastel compact with blooming highlights.") {
        ccdSensor(); stamp(Stamp.Orange); Exposure(0.3); Tint(8); Saturation(-4); Highlights(10); Contrast(-4)
        Bloom(15); split(330, 6, 340, 10)
    }
    look("Green Cast 2005", "Green cast and firm contrast.") {
        ccdSensor(); stamp(Stamp.Orange); Tint(-10); Saturation(6); Contrast(10)
    }
    look("Vivid Zoom 2007", "Very vivid, very contrasty.") {
        ccdSensor(); stamp(Stamp.Orange); Saturation(18); Contrast(16); Vibrance(10)
    }
    look("Family Snap 2004", "Family camera: warm, saturated reds.") {
        ccdSensor(); stamp(Stamp.Orange); Temp(10); Saturation(14); SatRed(10); Contrast(10)
    }
    look("Slim Card 2006", "Thin card camera: cool, flat, noisy.") {
        ccdSensor(); stamp(Stamp.Orange); Temp(-6); Contrast(-2); Saturation(-2); Grain(22); GrainColor(65)
    }
    look("Flip Phone 2005", "VGA phone camera: blurry, noisy, odd colors.") {
        ccdSensor(); Digital(70); Sharpen(0); SoftEdges(30); grain(30, -20, 70); Tint(12); Saturation(-10)
        Contrast(18); Highlights(20); Blacks(-15); Chromatic(30)
    }
    look("Webcam 2001", "Early webcam: washed out, green-yellow, blocky.") {
        ccdSensor(); Digital(80); Tint(-14); Temp(6); Saturation(-18); Contrast(-8); Fade(6)
        grain(25, -20, 60); SoftEdges(15)
    }
    look("Floppy Disk 1999", "Saved to a floppy: low-res JPEG, oversharpened.") {
        ccdSensor(); stamp(Stamp.Yellow); Digital(75); Sharpen(40); Temp(-4); Saturation(6); Contrast(12)
    }
    look("Party Zoom 2008", "Club camera: saturated, magenta lean, bright lights.") {
        ccdSensor(); stamp(Stamp.Red); Saturation(16); Tint(6); Contrast(16); Bloom(12)
    }
    look("Golden CCD 2004", "Yellow-warm pocket camera.") {
        ccdSensor(); stamp(Stamp.Orange); Temp(16); Saturation(6); split(40, 8, 50, 12)
    }
}

private val TOY_VARIANTS = listOf(
    variant("Daylight", "Bright day, no flash.") { },
    variant("Flash", "Built-in flash.") {
        Flash(60); Vignette(-20)
    },
    variant("Expired", "Old film in a plastic camera.") { seed ->
        Fade(12); Saturation(-16); Grain(14); midtone(castFor(seed), 12)
    },
    variant("Cross", "Cross-processed slide film.") {
        crossCurves(); Contrast(16); Saturation(22)
    }
)

val TOY_LOOKS = family(
    name = "Toy & Disposable",
    blurb = "Plastic lenses, light leaks and throwaway cameras.",
    variants = TOY_VARIANTS
) {
    look("Plastic 120", "Square medium-format toy camera: dark corners, leaks, blur.") {
        toyLens(); crop(CropRatio.Square); Vignette(-55); SoftEdges(55); Leak(30); LeakAngle(40)
        Contrast(12); Saturation(8)
    }
    look("Dream Box", "Soft pastel squares with a glow.") {
        toyLens(); crop(CropRatio.Square); Vignette(-40); SoftEdges(60); Bloom(20); Leak(25); LeakAngle(300)
        leakColor(LeakColor.Pink); Contrast(-6); Saturation(-4); Fade(6)
    }
    look("Tunnel Lens", "Saturated center, dark tunnel around it.") {
        toyLens(); Vignette(-60); VignetteSize(-30); Contrast(22); Saturation(22); SoftEdges(25)
    }
    look("Disposable Classic", "Throwaway camera: warm, grainy, a little soft.") {
        toyLens(); Vignette(-20); Temp(10); grain(30, 10); SoftEdges(25); Contrast(8); Saturation(8)
        split(30, 6, 45, 12)
    }
    look("Disposable Cool", "Throwaway camera with cooler greens.") {
        toyLens(); Vignette(-20); Temp(-2); Tint(-4); grain(28, 10); Saturation(10); Contrast(6)
    }
    look("Disposable B&W", "Black-and-white throwaway camera.") {
        toyLens(); Vignette(-25); Mono(100); Contrast(10); grain(30, 10); SoftEdges(25)
    }
    look("Half Frame", "Two shots per frame: smaller negatives, bigger grain.") {
        toyLens(); Vignette(-15); grain(38, 25); SoftEdges(20); Temp(6); Contrast(4)
    }
    look("Pinhole", "No lens at all: soft everywhere, deep vignette.") {
        toyLens(); SoftEdges(80); Vignette(-55); Bloom(25); Contrast(-10); Saturation(-15); grain(18)
    }
    look("Sprocket Pano", "Wide frames with the film sprockets showing.") {
        toyLens(); frame(FrameStyle.FilmStrip); Vignette(-20); Contrast(14); Saturation(10); grain(26)
    }
    look("Kids Camera", "Cheap digital toy camera: blocky and very saturated.") {
        toyLens(); Digital(60); Saturation(20); Contrast(14); grain(20, -30, 50)
    }
    look("Pink Leak", "Bold color and a pink leak.") {
        toyLens(); Contrast(18); Saturation(26); Vignette(-30); Leak(20); LeakAngle(200); leakColor(LeakColor.Pink)
    }
    look("Underwater Box", "Waterproof throwaway: blue-green and soft.") {
        toyLens(); Temp(-20); Tint(-10); Saturation(-10); SoftEdges(40); grain(26); split(185, 16, 170, 8)
    }
}

private val VIDEO_VARIANTS = listOf(
    variant("Day", "Shot in daylight.") { },
    variant("Night", "Low light: noise, glow, dull color.") {
        Exposure(-0.4); Grain(25); GrainColor(20); Saturation(-14); Shadows(10); Bloom(12)
    },
    variant("Worn tape", "Played too many times.") {
        Video(30); Saturation(-18); Fade(10); Dust(10); Contrast(-8)
    }
)

val VIDEO_LOOKS = family(
    name = "Home Video",
    blurb = "Camcorders, tape and home movie film.",
    variants = VIDEO_VARIANTS
) {
    look("Camcorder 1989", "VHS camcorder: soft picture, bleeding color, white date.") {
        Video(60); stamp(Stamp.White); Saturation(10); Contrast(6); grain(15, 0, 40); Temp(4)
    }
    look("Tape 1996", "Sharper tape with cooler color.") {
        Video(40); stamp(Stamp.White); Temp(-4); Saturation(6); Contrast(10)
    }
    look("Digital Tape 2003", "Early digital video: crisp, cool, oversharpened.") {
        Digital(40); Video(15); Sharpen(25); Temp(-6); Contrast(10); Saturation(8)
    }
    look("Super 8 1975", "Home movie film: warm, saturated, grainy, rounded gate.") {
        frame(FrameStyle.Super8); Temp(14); Saturation(14); Contrast(14); grain(34, 20); Vignette(-20)
        Halation(12); SoftEdges(15)
    }
    look("16mm Doc 1985", "Documentary film: honest color and coarse grain.") {
        grain(36, 20); Tint(-4); Contrast(6); Saturation(-6); Halation(8); Vignette(-12)
    }
    look("Security Cam", "Grey-green CCTV still with a timestamp.") {
        Saturation(-70); Tint(-10); Digital(60); Contrast(12); grain(20); stamp(Stamp.White); Vignette(-15)
    }
    look("Webcam Call 2009", "A dim laptop webcam.") {
        Digital(70); Exposure(0.2); grain(30, 0, 60); Saturation(-10); Tint(-6); SoftEdges(20)
    }
    look("Music TV 1994", "Saturated tape with purple shadows.") {
        Video(45); Saturation(25); Contrast(18); split(280, 10, 40, 10)
    }
    look("Silent Film 1920", "A frame from an old silent movie, scratches and all.") {
        Mono(100); Contrast(26); Vignette(-45); Dust(60); grain(40, 20); SoftEdges(30); split(40, 6, 45, 8)
    }
    look("Nature Doc 1980", "Warm documentary film for TV.") {
        Temp(8); Saturation(10); Contrast(10); grain(22); Video(10)
    }
}
