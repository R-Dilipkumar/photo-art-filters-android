package com.artisan.nprstudio.lab

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

data class FrameGeometry(
    val canvasWidth: Int,
    val canvasHeight: Int,
    val windowLeft: Float,
    val windowTop: Float,
    val windowRight: Float,
    val windowBottom: Float,
    val cardLeft: Float,
    val cardTop: Float,
    val cardRight: Float,
    val cardBottom: Float,
    val windowCornerPx: Float,
    val cardCornerPx: Float,
    val stripVertical: Boolean,
    val cropCenterX: Float,
    val cropCenterY: Float,
    val cropHalfWidth: Float,
    val cropHalfHeight: Float,
    val rotationCos: Float,
    val rotationSin: Float,
    val zoom: Float
) {
    val windowWidth: Float get() = windowRight - windowLeft
    val windowHeight: Float get() = windowBottom - windowTop

    companion object {

        fun compute(
            frame: FrameStyle,
            crop: CropRatio,
            straightenDegrees: Float,
            sourceWidth: Int,
            sourceHeight: Int
        ): FrameGeometry {
            require(sourceWidth > 0 && sourceHeight > 0) { "Source size must be positive: ${sourceWidth}x$sourceHeight" }
            val sourceAspect = sourceWidth.toFloat() / sourceHeight
            val landscape = sourceAspect >= 1f
            val windowAspect = windowAspect(frame, crop, sourceAspect, landscape)

            val cropWidth: Float
            val cropHeight: Float
            if (sourceAspect > windowAspect) {
                cropHeight = sourceHeight.toFloat()
                cropWidth = cropHeight * windowAspect
            } else {
                cropWidth = sourceWidth.toFloat()
                cropHeight = cropWidth / windowAspect
            }

            val radians = Math.toRadians(straightenDegrees.toDouble())
            val a = cropWidth / 2f
            val b = cropHeight / 2f
            val absCos = abs(cos(radians)).toFloat()
            val absSin = abs(sin(radians)).toFloat()
            val zoom = max((a * absCos + b * absSin) / a, (a * absSin + b * absCos) / b)

            val w = cropWidth
            val h = cropHeight
            val short = min(w, h)
            var left = 0f
            var top = 0f
            var right = 0f
            var bottom = 0f
            var inset = 0f
            var windowCorner = 0f
            var cardCorner = 0f
            var stripVertical = false
            var canvasOverride: Pair<Float, Float>? = null

            when (frame) {
                FrameStyle.None -> Unit
                FrameStyle.Instant -> {
                    left = 0.057f * w; right = left; top = 0.082f * w; bottom = 0.297f * w
                }
                FrameStyle.InstantSquare -> {
                    left = 0.0806f * w; right = left; top = 0.113f * w; bottom = 0.274f * w
                }
                FrameStyle.InstantMini -> {
                    cardCorner = 0.065f * short
                    if (windowAspect < 1f) {
                        left = 0.087f * w; right = left; top = 0.141f * w; bottom = 0.380f * w
                    } else {
                        top = 0.087f * h; bottom = top; left = 0.141f * h; right = 0.380f * h
                    }
                }
                FrameStyle.InstantWide -> {
                    if (windowAspect >= 1f) {
                        left = 0.0455f * w; right = left; top = 0.0707f * w; bottom = 0.1717f * w
                    } else {
                        top = 0.0455f * h; bottom = top; left = 0.0707f * h; right = 0.1717f * h
                    }
                }
                FrameStyle.PeelApart -> {
                    left = 0.045f * short; right = left; top = left; bottom = 0.065f * short
                }
                FrameStyle.FilmStrip -> {
                    windowCorner = 0.012f * short
                    if (windowAspect >= 1f) {
                        left = 0.06f * w; right = left; top = 0.153f * w; bottom = top
                    } else {
                        stripVertical = true
                        top = 0.06f * h; bottom = top; left = 0.153f * h; right = left
                    }
                }
                FrameStyle.BlackEdge -> {
                    left = 0.04f * short; right = left; top = left; bottom = left
                }
                FrameStyle.WhiteBorder -> {
                    left = 0.055f * short; right = left; top = left; bottom = left
                }
                FrameStyle.RetroPrint -> {
                    inset = 0.035f * short
                    val border = 0.065f * short + inset
                    left = border; right = border; top = border; bottom = border
                    cardCorner = 0.045f * short
                }
                FrameStyle.Deckle -> {
                    inset = 0.035f * short
                    val border = 0.075f * short + inset
                    left = border; right = border; top = border; bottom = border
                }
                FrameStyle.SlideMount -> {
                    val mount = max(w, h) * 50f / 36f
                    left = (mount - w) / 2f; right = left; top = (mount - h) / 2f; bottom = top
                    windowCorner = 0.035f * short
                }
                FrameStyle.Cinema -> {
                    canvasOverride = w to w * 9f / 16f
                }
                FrameStyle.Super8 -> {
                    val margin = 0.07f * h
                    left = margin; right = margin; top = margin; bottom = margin
                    windowCorner = 0.09f * h
                }
            }

            val canvasW: Float
            val canvasH: Float
            if (canvasOverride != null) {
                canvasW = canvasOverride.first
                canvasH = canvasOverride.second
                left = 0f
                top = (canvasH - h) / 2f
            } else {
                canvasW = w + left + right
                canvasH = h + top + bottom
            }
            val canvasWidth = max(1, canvasW.roundToInt())
            val canvasHeight = max(1, canvasH.roundToInt())

            return FrameGeometry(
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                windowLeft = left,
                windowTop = top,
                windowRight = left + w,
                windowBottom = top + h,
                cardLeft = inset,
                cardTop = inset,
                cardRight = canvasWidth - inset,
                cardBottom = canvasHeight - inset,
                windowCornerPx = windowCorner,
                cardCornerPx = cardCorner,
                stripVertical = stripVertical,
                cropCenterX = sourceWidth / 2f,
                cropCenterY = sourceHeight / 2f,
                cropHalfWidth = cropWidth / 2f,
                cropHalfHeight = cropHeight / 2f,
                rotationCos = cos(radians).toFloat(),
                rotationSin = sin(radians).toFloat(),
                zoom = zoom
            )
        }

        private fun windowAspect(frame: FrameStyle, crop: CropRatio, sourceAspect: Float, landscape: Boolean): Float {
            fun oriented(longOverShort: Float) = if (landscape) longOverShort else 1f / longOverShort
            return when (frame) {
                FrameStyle.Instant -> 79f / 77f
                FrameStyle.InstantSquare -> 1f
                FrameStyle.InstantMini -> if (sourceAspect > 1.05f) 62f / 46f else 46f / 62f
                FrameStyle.InstantWide -> if (sourceAspect >= 0.95f) 99f / 62f else 62f / 99f
                FrameStyle.PeelApart -> oriented(95f / 73f)
                FrameStyle.FilmStrip, FrameStyle.SlideMount -> oriented(1.5f)
                FrameStyle.Cinema -> 2.39f
                FrameStyle.Super8 -> 4f / 3f
                else -> crop.longOverShort?.let { oriented(it) } ?: sourceAspect
            }
        }
    }
}
