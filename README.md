<p align="center">
  <img src="docs/images/icon.png" width="128" alt="Artisan NPR Studio icon">
</p>

<h1 align="center">Artisan NPR Studio</h1>

<p align="center">
  <b>A photo editor for Android with 1,011 one-tap looks.</b> Film stocks, instant prints, 2000s pocket cameras, movie colour grades and quick fixes for dark or blown-out photos, plus 134 art styles that turn a photo into a sketch or painting.<br>
  Fully offline and air-gapped by design. No AI models, no accounts, no permissions.
</p>

<p align="center">
  <a href="https://github.com/R-Dilipkumar/photo-art-filters-android/releases/latest"><img src="https://img.shields.io/github/v/release/R-Dilipkumar/photo-art-filters-android?label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/platform-Android%2010%2B-3DDC84.svg" alt="Platform: Android 10+">
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF.svg" alt="Kotlin + Jetpack Compose">
  <img src="https://img.shields.io/badge/OpenGL%20ES-3.0-5586A4.svg" alt="OpenGL ES 3.0">
  <img src="https://img.shields.io/badge/looks-1011-orange.svg" alt="1011 looks">
  <img src="https://img.shields.io/badge/art%20styles-134-orange.svg" alt="134 art styles">
</p>

<p align="center">
  <img src="docs/images/screenshot-v2.jpg" width="250" alt="Looks tab: the sample landscape as a Classic Instant print, with variant chips, the look strip and the family dial">
  <img src="docs/images/screenshot-v2-edit.jpg" width="250" alt="Edit tab: exposure, contrast, highlights and shadow sliders under the Blockbuster look with cinema bars">
  <img src="docs/images/screenshot-v2-frame.jpg" width="250" alt="Frame tab: an orange date stamp on the picture, with frame, stamp colour, date and crop choices">
</p>

## Features

- **1,011 looks in 13 families.** Turn the dial to a family, tap a look, then pick a variant such as **Pushed**, **Expired**, **Flash** or **Cold day**. A strength slider blends the look in from 0 to 100%.
- **Auto fix**, on for every new photo: it sets exposure, highlights, shadows, black and white points and a gentle white balance from the photo's histogram. Looks are applied on top, so they behave the same on dark and bright photos. One tap turns it off.
- **Full manual control** in the Edit tab: exposure, contrast, highlights, shadows, whites, blacks, warmth, tint, vibrance, saturation, an 8-colour mixer (hue, saturation, luminance), three-way colour grading, tone curves (RGB, red, green, blue), clarity, dehaze, sharpen, noise reduction, fade, soft highlights, black & white with lens filters, grain, red glow (halation), glow, vignette, flash, light leaks, colour fringe, soft corners, dust & scratches, a digicam processing look, a camcorder look, and primary-colour calibration.
- Sliders start from the look's values, so you see what a look did and change it from there. Double-tap a slider name to undo your change to it.
- **Frames**: instant prints (classic, square, mini, wide), peel-apart pack film with chemical edges, 35 mm film strip with sprocket holes and frame numbers, slide mount, black filed edge, white border, rounded and wavy vintage prints, cinema bars, Super 8 gate. Seven paper colours.
- **Date stamp** in the 7-segment style of old cameras (orange, red, yellow, green or white), using the date the photo was taken, today, or any date you pick.
- **Crop** to 1:1, 4:5, 4:3, 3:2, 16:9 or 2.39:1, **straighten** up to 45°, **rotate** in 90° steps.
- **Instant develop**: pick an instant look and the picture develops from dark over five seconds while the frame stays white. Shake the phone to speed it up.
- **134 art styles** in the Art tab (sketch, ink, paint, watercolour, print, comic, mosaic, retro, glitch and more), applied after your look. Each has its own sliders and colours.
- **Undo and redo** for every change. **Search** all looks by name, variant or description.
- Press and hold the picture to compare it with the original.
- **Save** a full-size JPEG (up to 3200 px on the long side) to `Pictures/ArtisanNPR`. It matches the preview.
- Air-gapped: works with no internet and asks for no permissions. The APK is about 3 MB.

<p align="center"><img src="docs/images/instant-develop.jpg" width="100%" alt="Four moments of an instant look developing: a dark grey-green print slowly turns into the full colour picture"></p>
<p align="center"><sub>Instant develop on a POCO X7 Pro: the print starts dark and reaches full colour after about five seconds.</sub></p>

## Download

**[Download the latest APK](https://github.com/R-Dilipkumar/photo-art-filters-android/releases/latest/download/photo-art-filters-android.apk)**. Or see all [releases](https://github.com/R-Dilipkumar/photo-art-filters-android/releases).

1. Download the APK on your phone.
2. Open it. If Android asks, allow installs from your browser or file manager.
3. Open **Artisan NPR Studio**, tap **Open** to pick a photo, turn the dial, and tap a look.

## Looks

<p align="center"><img src="docs/images/looks-showcase.jpg" width="100%" alt="Twenty looks on the built-in sample picture, from Warm Portrait 400 and Redscale to Classic Instant, Silver Pocket 2003 with a date stamp, Blockbuster with cinema bars and Super 8"></p>

| Family | Looks | Variants of each look |
|---|---|---|
| Fix (23) | Tame Highlights, Rescue Overexposed, Brighten Dark Photo, Fix Backlit, Remove Haze, Fix Yellow Indoor Light, Fix Green Tint, Clean Night Noise, Restore Old Photo, Undo Phone Processing and more | none |
| Pro Edits (160) | 40 styles that photographers sell as presets: Clean Bright, Light & Airy, Dark & Moody, Matte Film, Warm Wedding, Teal Moody, Food Warm, Real Estate Bright, HDR Look, Soft Skin and more | Natural, Warm, Cool, Matte |
| Color Film (156) | 26 negative films: Warm Portrait 160/400/800, Vivid 100, Golden 200, Green 400, Pastel 400, Tungsten 800, Cine 500T, Ember 200, Redscale and more | Box speed, Bright, Pushed, Expired, Cross, Flash |
| Slide Film (55) | 11 slide films: Velvet 50, Chrome 64, Chrome 25, Neutral 100, Soft Slide 100 and more | Box speed, Pushed, Faded, Cross, Projector |
| Black & White (85) | 17 films: Grit 400, Fine 100, Pan 50, Grain 3200, Street 1600, Silver Screen, Low Key Noir and more | No filter, Yellow, Orange, Red, Green lens filters |
| Instant (60) | Classic Instant, Dreamy 70s Instant, Square, Mini and Wide Instant, Peel Pack, First Batch, Blue Duochrome and more, each with its frame | Fresh, Expired, Cold day, Hot day, Dark, Washed out |
| Digicam (70) | 14 pocket cameras from 1999 to 2008: Silver Pocket 2003, Blue Steel 2005, Pink Flip 2006, Flip Phone 2005, Floppy Disk 1999 and more, with date stamp | Daylight, Flash, Night, Indoor, Cloudy |
| Toy & Disposable (48) | Plastic 120, Dream Box, Tunnel Lens, Disposable Classic, Half Frame, Pinhole, Sprocket Pano and more | Daylight, Flash, Expired, Cross |
| Cinema (120) | 40 movie grades: Blockbuster, Bleach Bypass, Green Code, Paris Café, Pastel Hotel, Neon Rain, Day for Night, Two-Strip 1920s, Theater Print and more | Grade, Scope (2.39:1 bars), Film print |
| Vintage (72) | Autochrome 1910 to Inkjet 2001: Faded Print 1965, Square Print 1972, Snapshot 1977, Photo Booth 1970, Wallet Photo and more | Fresh, Aged, Damaged |
| Darkroom (39) | Sepia, selenium, gold and split toning, Cyanotype, Platinum, Van Dyke Brown, Lith, Salt and Albumen prints, Tintype | Print, Faded, Deep |
| Mood & Scenery (93) | Golden Hour, Blue Hour, Misty Morning, Moody Forest, Autumn Gold, Monsoon Green, Festival Lights, Dreamy Infrared, Snow Day and more | Regular, Light, Dark |
| Home Video (30) | Camcorder 1989, Tape 1996, Super 8 1975, 16mm Doc 1985, Security Cam, Silent Film 1920 and more | Day, Night, Worn tape |

Look names are the app's own. Many describe the character of a well-known film or camera; no brand made or endorsed them.

## Art styles

<p align="center"><img src="docs/images/styles-2.jpg" width="100%" alt="Ink, Paint and Watercolor styles on the built-in sample picture"></p>

| Group | Styles |
|---|---|
| Sketch (12) | Ballpoint Pen, Blueprint, Chalkboard, Charcoal, Colored Pencil, Graphite Sketch, Pastel Chalk, Sanguine Chalk, Scribble Lines, Silverpoint, Soft Pencil, Wax Crayon |
| Ink (12) | Banknote Engraving, Cross-Hatching, Etching, Ink Bleed, Line Art, Linocut Colour, Pen & Ink Stipple, Scratchboard, Stencil Graffiti, Sumi-e Ink Wash, Woodcut, XDoG Ink |
| Paint (14) | Acrylic (SNN), Anisotropic Kuwahara, Classic Oil Paint, Expressionist, Fauvism, Generalized Kuwahara, Gouache, Impasto Knife 3D, Impressionist, Palette Knife, Pointillism, Seurat Dots, Smearing Paint, Van Gogh Swirls |
| Watercolor (8) | Dry Brush, Loose Watercolor, Pastel Wash, Splatter Watercolor, Urban Sketch, Watercolor Pencil, Wet Watercolor, Wet-in-Wet Bloom |
| Print (11) | Ben-Day Dots, CMYK Halftone, Duotone, Halftone, Line Halftone, Lithograph, Mezzotint, Newsprint, Risograph, Rubber Stamp, Screen Print |
| Comic & Pop (10) | Anime Scenery, Cartoon, Cel Shading, Comic Book, Lichtenstein, Manga, Poster, Sin City, Vector Illustration, Warhol Pop Art |
| Mosaic (12) | ASCII Art, Ceramic Tiles, Cross Stitch, Crystallize, Dot Grid, Hexagon Mosaic, Knitted Sweater, Low Poly, Pixel Art, Stained Glass, Toy Bricks, Triangle Mosaic |
| Retro (10) | 1-Bit Dither, 8-bit Console, CGA Graphics, CRT Monitor, Colour Dither, Commodore 64, Game Boy, LED Matrix, Teletext, VHS Tape |
| Film (16) | Bleach Bypass, Cross Process, Cyanotype, Daguerreotype, Dreamy Glow, Film Negative, Film Noir, Infrared, Instant Photo, Light Leak, Lomo, Sepia, Solarize, Technicolor, Tilt-Shift, Vintage Film |
| Glitch & Neon (10) | Digital Rain, Glitch, Holographic, Neon Glow, Night Vision, Pixel Sort, RGB Split, Synthwave, Thermal Camera, X-Ray |
| Distort (9) | Fisheye, Frosted Glass, Glass Blocks, Kaleidoscope, Mirror, Tiny Planet, Twirl, Water Ripple, Wave Warp |
| Stylize (10) | Black & White Threshold, Bokeh Blur, Emboss, Gold Relief, Gradient Map, Oil Slick, Paper Cut-Out, Posterize, Silhouette, Topographic Map |

<details>
<summary><b>See every style</b> (contact sheets on the built-in sample picture)</summary>

![Sketch and Ink](docs/images/styles-1.jpg)
![Ink, Paint and Watercolor](docs/images/styles-2.jpg)
![Watercolor, Print and Comic](docs/images/styles-3.jpg)
![Comic and Mosaic](docs/images/styles-4.jpg)
![Retro and Film](docs/images/styles-5.jpg)
![Film, Glitch and Distort](docs/images/styles-6.jpg)
![Distort and Stylize](docs/images/styles-7.jpg)

</details>

## How it works

A photo goes through up to three GPU passes:

1. **Develop**: white balance, exposure, tone (highlights, shadows, whites, blacks, contrast), curves, colour mixer, grading, vibrance and fade, in one shader (`app/src/main/assets/lab/develop.glsl`).
2. **Art style** (optional): one of the 134 art shaders, reading the developed photo.
3. **Finish**: lens and film effects (grain, halation, glow, flash, leaks, vignette, fringe, dust), the frame and the date stamp (`lab/finish.glsl`).

A look is a list of slider values, tone curves and frame choices. Auto fix, the look (times its strength) and your own edits are three layers that add up. Colour tints add as vectors, so a warm look and a cool edit cancel each other. The 1,011 looks are about 280 recipes, each with variants that change it the way the real process would (pushing film adds contrast and grain; expired film fades and picks up a colour cast).

Each art style is a small GPU program (an OpenGL ES 3.0 fragment shader) in its own file under `app/src/main/assets/shaders/`. Many are well-known image-art methods: colour-dodge sketching, Winnemöller's XDoG, classic and 8-sector Kuwahara (Papari), the symmetric-nearest-neighbour filter, line integral convolution for brush strokes, bilateral filtering, CMYK halftone screens, Bayer and Floyd–Steinberg dithering, and Voronoi mosaics.

- On a mid-range phone (Mali-G720), a 1280 px preview renders in **13 ms on average**, and the slowest style takes 52 ms.
- On the same phone, each of the 1,011 looks renders a 640 × 400 picture in 10 to 13 ms on average, including the copy back from the GPU.
- Wide effects read from pre-blurred copies of the photo (mipmaps), so they cost the same at any size. Sizes are set relative to the image, which is why the 3200 px export matches the preview.

## Add your own look

Looks live in `app/src/main/java/com/artisan/nprstudio/looks/`. Add a line to a family:

```kotlin
look("My Film 200", "Warm highlights, cyan shadows, a little grain.") {
    negativeFilm(); Temp(12); split(190, 14, 40, 12); grain(20)
}
```

The look gets every variant of its family. `./gradlew testDebugUnitTest` checks that ids are unique, values are in range and every variant differs from its base.

## Add your own art style

1. Copy [`tools/shader_template.frag`](tools/shader_template.frag) to `app/src/main/assets/shaders/my_style.frag`.
2. Edit the header. It sets the name, the dial group, and the controls:

   ```glsl
   // @name My Style
   // @category Stylize
   // @desc One line shown above the controls.
   // @param  uAmount "Amount" 0.0 1.0 0.5
   // @color  uTint "Tint" #E8436B
   // @toggle uInvert "Invert" 0
   // @choice uMode "Mode" "Soft|Hard" 0

   vec3 effect(vec2 uv) {
       return mix(src(uv), uTint, uAmount);
   }
   ```

3. Check it: `python tools/check_shaders.py my_style`
4. Build and run. The style shows up on its own, and a new `@category` name becomes a new spot on the dial.

You write one function, `vec3 effect(vec2 uv)`. The shared helpers in [`prelude.glsl`](app/src/main/assets/glsl/prelude.glsl) (blur, edges, Kuwahara, noise, dithering, colour tools and more) are listed in the template.

## Good to know

- Auto fix and **Rescue Overexposed** can bring back detail that is still in the photo. Areas that are pure white in the file have no detail left, so they stay white or light grey; no slider can recover them from a JPEG.
- Shaking the phone during instant develop only speeds up the animation. Real instant prints should not be shaken while they develop.
- Needs Android 10 or newer and a GPU with OpenGL ES 3.0 (almost every phone from the last 8+ years).
- Tested on a POCO X7 Pro (Android 16, Mali-G720 GPU) and the Android emulator. Other phones have not been tried yet.
- The preview works at up to 1280 px. Export works at up to 3200 px. On a phone whose GPU can't handle that size, saving fails with a message.
- Ink outlines and Floyd–Steinberg dithering run on the CPU, so they add a little time to each update.
- The app started from a research blueprint. [`AUDIT.md`](AUDIT.md) records the problems found in it and how they were fixed.

## Build from source

Requirements: JDK 17+ and the Android SDK (platform 36). The NDK is optional; it's only needed for the shader check.

```bash
git clone https://github.com/R-Dilipkumar/photo-art-filters-android.git
```

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. For a signed release build, add a `keystore.properties` in the project root (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) and run `./gradlew assembleRelease`. Without that file, the release build is unsigned.

Check that every shader compiles and its header is valid (uses `glslc` from the Android NDK):

```bash
python tools/check_shaders.py
```

Run the tests: the parser tests on your computer, and the GPU tests on a phone or emulator. The GPU tests render every style at its default, minimum and maximum settings.

```bash
./gradlew testDebugUnitTest connectedDebugAndroidTest
```

The debug build has its own package name, `com.artisan.nprstudio.debug`, so it installs next to the release app, and the GPU tests remove only the debug copy when they finish.

Render every look into contact sheets (debug build, on a phone or emulator). To use your own photo, copy it into the debug app's files folder first; otherwise the built-in sample is used:

```bash
adb push test.jpg /data/local/tmp/
adb shell run-as com.artisan.nprstudio.debug mkdir -p files
adb shell run-as com.artisan.nprstudio.debug cp /data/local/tmp/test.jpg files/
adb shell am start -n com.artisan.nprstudio.debug/com.artisan.nprstudio.debug.ContactSheetActivity --es photo test.jpg --es tag t1
adb exec-out run-as com.artisan.nprstudio.debug ls files/sheets
```

Open the editor on a chosen look and tab, for screenshots without tapping through the app (`--es tab` takes Looks, Edit, Art or Frame; `--es photo` takes a file from the files folder):

```bash
adb shell am start -n com.artisan.nprstudio.debug/com.artisan.nprstudio.debug.ScreenshotActivity --es look instant/classic-instant/fresh --es tab Looks
```

Render every art style into contact sheets on a connected phone (optionally on your own photo):

```bash
bash tools/contact_sheets.sh path/to/photo.jpg
```

## License

MIT, © 2026 Dilipkumar R. See [LICENSE](LICENSE).
