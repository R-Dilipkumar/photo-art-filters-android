package com.artisan.nprstudio.lab

enum class Tool(val label: String) {
    Light("Light"),
    Color("Color"),
    Mixer("Mixer"),
    Grade("Grade"),
    Curves("Curves"),
    Detail("Detail"),
    Film("Film"),
    Effects("Effects"),
    Primaries("Primaries")
}

enum class Band(val label: String, val hueDegrees: Float, val swatchArgb: Long) {
    Red("Red", 0f, 0xFFE5484D),
    Orange("Orange", 30f, 0xFFF08C2E),
    Yellow("Yellow", 60f, 0xFFF2D13A),
    Green("Green", 120f, 0xFF4CB85C),
    Aqua("Aqua", 180f, 0xFF3CC6C9),
    Blue("Blue", 225f, 0xFF3D7BE0),
    Purple("Purple", 270f, 0xFF8E5BD6),
    Magenta("Magenta", 315f, 0xFFD94FAE)
}

enum class Adjust(
    val label: String,
    val tool: Tool?,
    val min: Float,
    val max: Float,
    val band: Band? = null
) {
    Exposure("Exposure", Tool.Light, -3f, 3f),
    Contrast("Contrast", Tool.Light, -100f, 100f),
    Highlights("Highlights", Tool.Light, -100f, 100f),
    Shadows("Shadows", Tool.Light, -100f, 100f),
    Whites("Whites", Tool.Light, -100f, 100f),
    Blacks("Blacks", Tool.Light, -100f, 100f),

    Temp("Warmth", Tool.Color, -100f, 100f),
    Tint("Tint", Tool.Color, -100f, 100f),
    Vibrance("Vibrance", Tool.Color, -100f, 100f),
    Saturation("Saturation", Tool.Color, -100f, 100f),

    HueRed("Hue", Tool.Mixer, -100f, 100f, Band.Red),
    SatRed("Saturation", Tool.Mixer, -100f, 100f, Band.Red),
    LumRed("Luminance", Tool.Mixer, -100f, 100f, Band.Red),
    HueOrange("Hue", Tool.Mixer, -100f, 100f, Band.Orange),
    SatOrange("Saturation", Tool.Mixer, -100f, 100f, Band.Orange),
    LumOrange("Luminance", Tool.Mixer, -100f, 100f, Band.Orange),
    HueYellow("Hue", Tool.Mixer, -100f, 100f, Band.Yellow),
    SatYellow("Saturation", Tool.Mixer, -100f, 100f, Band.Yellow),
    LumYellow("Luminance", Tool.Mixer, -100f, 100f, Band.Yellow),
    HueGreen("Hue", Tool.Mixer, -100f, 100f, Band.Green),
    SatGreen("Saturation", Tool.Mixer, -100f, 100f, Band.Green),
    LumGreen("Luminance", Tool.Mixer, -100f, 100f, Band.Green),
    HueAqua("Hue", Tool.Mixer, -100f, 100f, Band.Aqua),
    SatAqua("Saturation", Tool.Mixer, -100f, 100f, Band.Aqua),
    LumAqua("Luminance", Tool.Mixer, -100f, 100f, Band.Aqua),
    HueBlue("Hue", Tool.Mixer, -100f, 100f, Band.Blue),
    SatBlue("Saturation", Tool.Mixer, -100f, 100f, Band.Blue),
    LumBlue("Luminance", Tool.Mixer, -100f, 100f, Band.Blue),
    HuePurple("Hue", Tool.Mixer, -100f, 100f, Band.Purple),
    SatPurple("Saturation", Tool.Mixer, -100f, 100f, Band.Purple),
    LumPurple("Luminance", Tool.Mixer, -100f, 100f, Band.Purple),
    HueMagenta("Hue", Tool.Mixer, -100f, 100f, Band.Magenta),
    SatMagenta("Saturation", Tool.Mixer, -100f, 100f, Band.Magenta),
    LumMagenta("Luminance", Tool.Mixer, -100f, 100f, Band.Magenta),

    ShadowHue("Shadows color", Tool.Grade, 0f, 360f),
    ShadowTint("Shadows amount", Tool.Grade, 0f, 100f),
    MidHue("Midtones color", Tool.Grade, 0f, 360f),
    MidTint("Midtones amount", Tool.Grade, 0f, 100f),
    HighHue("Highlights color", Tool.Grade, 0f, 360f),
    HighTint("Highlights amount", Tool.Grade, 0f, 100f),
    Balance("Balance", Tool.Grade, -100f, 100f),

    Clarity("Clarity", Tool.Detail, -100f, 100f),
    Dehaze("Dehaze", Tool.Detail, -100f, 100f),
    Sharpen("Sharpen", Tool.Detail, 0f, 100f),
    Denoise("Noise reduction", Tool.Detail, 0f, 100f),

    Fade("Fade", Tool.Film, 0f, 100f),
    Rolloff("Soft highlights", Tool.Film, 0f, 100f),
    Mono("Black & white", Tool.Film, 0f, 100f),
    Grain("Grain", Tool.Film, 0f, 100f),
    GrainSize("Grain size", Tool.Film, -100f, 100f),
    GrainColor("Color noise", Tool.Film, 0f, 100f),
    Halation("Red glow", Tool.Film, 0f, 100f),
    Bloom("Glow", Tool.Film, 0f, 100f),

    Vignette("Vignette", Tool.Effects, -100f, 100f),
    VignetteSize("Vignette size", Tool.Effects, -100f, 100f),
    Flash("Flash", Tool.Effects, 0f, 100f),
    Leak("Light leak", Tool.Effects, 0f, 100f),
    LeakAngle("Leak position", Tool.Effects, 0f, 360f),
    Chromatic("Color fringe", Tool.Effects, 0f, 100f),
    SoftEdges("Soft corners", Tool.Effects, 0f, 100f),
    Dust("Dust & scratches", Tool.Effects, 0f, 100f),
    Digital("Digicam", Tool.Effects, 0f, 100f),
    Video("Camcorder", Tool.Effects, 0f, 100f),

    RedPrimaryHue("Red hue", Tool.Primaries, -100f, 100f),
    RedPrimarySat("Red saturation", Tool.Primaries, -100f, 100f),
    GreenPrimaryHue("Green hue", Tool.Primaries, -100f, 100f),
    GreenPrimarySat("Green saturation", Tool.Primaries, -100f, 100f),
    BluePrimaryHue("Blue hue", Tool.Primaries, -100f, 100f),
    BluePrimarySat("Blue saturation", Tool.Primaries, -100f, 100f),

    Straighten("Straighten", null, -45f, 45f);

    val isAngle: Boolean get() = this in ANGLE_FOR_AMOUNT.values

    fun clamp(value: Float): Float = value.coerceIn(min, max)

    companion object {
        val ANGLE_FOR_AMOUNT: Map<Adjust, Adjust> = mapOf(
            ShadowTint to ShadowHue,
            MidTint to MidHue,
            HighTint to HighHue,
            Leak to LeakAngle
        )

        fun inTool(tool: Tool): List<Adjust> = entries.filter { it.tool == tool }

        fun mixer(band: Band): Triple<Adjust, Adjust, Adjust> {
            val ofBand = entries.filter { it.band == band }
            return Triple(ofBand[0], ofBand[1], ofBand[2])
        }
    }
}
