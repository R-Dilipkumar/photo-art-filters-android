package com.artisan.nprstudio.lab

enum class FrameStyle(val label: String, val shaderId: Int) {
    None("None", 0),
    Instant("Instant", 1),
    InstantSquare("Square", 2),
    InstantMini("Mini", 3),
    InstantWide("Wide", 4),
    PeelApart("Peel-apart", 5),
    FilmStrip("Film strip", 6),
    BlackEdge("Black edge", 7),
    WhiteBorder("White border", 8),
    RetroPrint("Rounded print", 9),
    Deckle("Wavy print", 10),
    SlideMount("Slide", 11),
    Cinema("Cinema bars", 12),
    Super8("Super 8", 13)
}

enum class Paper(val label: String, val rgb: Int) {
    White("White", 0xF4F2EC),
    Cream("Cream", 0xEDE3CC),
    Black("Black", 0x161514),
    Pink("Pink", 0xF2C9CF),
    Mint("Mint", 0xC8E6D2),
    Sky("Sky", 0xC5DBEF),
    Butter("Butter", 0xF3E4A6)
}

enum class Stamp(val label: String, val rgb: Int, val glows: Boolean) {
    Off("Off", 0x000000, false),
    Orange("Orange", 0xFF8A1E, true),
    Red("Red", 0xFF3B2F, true),
    Yellow("Yellow", 0xFFD43A, true),
    Green("Green", 0x7DFF6E, true),
    White("White", 0xF5F5F0, false)
}

enum class BwFilter(val label: String, val red: Float, val green: Float, val blue: Float) {
    Neutral("None", 0.30f, 0.59f, 0.11f),
    Yellow("Yellow", 0.38f, 0.57f, 0.05f),
    Orange("Orange", 0.52f, 0.44f, 0.04f),
    Red("Red", 0.74f, 0.26f, 0.0f),
    Green("Green", 0.16f, 0.78f, 0.06f),
    Blue("Blue", 0.10f, 0.32f, 0.58f),
    Infrared("Infrared", 0.62f, 0.92f, -0.54f)
}

enum class LeakColor(val label: String, val inner: Int, val outer: Int) {
    Warm("Warm", 0xFFC24A, 0xFF5A1F),
    Red("Red", 0xFF6A3D, 0xE0122B),
    Pink("Pink", 0xFFB0C8, 0xF0407A),
    Blue("Blue", 0x9BD8FF, 0x3A5BFF),
    Gold("Gold", 0xFFF0A0, 0xF2A21C)
}

enum class CropRatio(val label: String, val longOverShort: Float?) {
    Original("Original", null),
    Square("1:1", 1f),
    FourFive("4:5", 1.25f),
    FourThree("4:3", 4f / 3f),
    ThreeTwo("3:2", 1.5f),
    Wide("16:9", 16f / 9f),
    Scope("2.39:1", 2.39f)
}

data class Options(
    val frame: FrameStyle? = null,
    val paper: Paper? = null,
    val stamp: Stamp? = null,
    val bwFilter: BwFilter? = null,
    val leakColor: LeakColor? = null,
    val crop: CropRatio? = null
) {
    fun over(below: Options) = Options(
        frame = frame ?: below.frame,
        paper = paper ?: below.paper,
        stamp = stamp ?: below.stamp,
        bwFilter = bwFilter ?: below.bwFilter,
        leakColor = leakColor ?: below.leakColor,
        crop = crop ?: below.crop
    )

    fun resolved() = ResolvedOptions(
        frame = frame ?: FrameStyle.None,
        paper = paper ?: Paper.White,
        stamp = stamp ?: Stamp.Off,
        bwFilter = bwFilter ?: BwFilter.Neutral,
        leakColor = leakColor ?: LeakColor.Warm,
        crop = crop ?: CropRatio.Original
    )
}

data class ResolvedOptions(
    val frame: FrameStyle,
    val paper: Paper,
    val stamp: Stamp,
    val bwFilter: BwFilter,
    val leakColor: LeakColor,
    val crop: CropRatio
)
