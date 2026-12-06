package com.artisan.nprstudio.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.pow
import kotlin.math.sqrt

private const val DEVELOP_SECONDS = 5f
private const val SHAKE_BOOST = 5f
private const val SHAKE_THRESHOLD = 13f

@Composable
fun DevelopingImage(
    image: ImageBitmap,
    window: RectF,
    revealToken: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    var progress by remember { mutableFloatStateOf(1f) }
    var speed by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(revealToken) {
        if (revealToken == 0) return@LaunchedEffect
        progress = 0f
        speed = 1f
        var last = withFrameNanos { it }
        while (progress < 1f) {
            val now = withFrameNanos { it }
            val seconds = (now - last) / 1_000_000_000f
            last = now
            progress = (progress + seconds / DEVELOP_SECONDS * speed).coerceAtMost(1f)
            speed = 1f + (speed - 1f) * (1f - seconds * 1.5f).coerceIn(0f, 1f)
        }
    }

    val developing = progress < 1f
    ShakeListener(enabled = developing) { speed = SHAKE_BOOST }

    Canvas(modifier.semantics { this.contentDescription = contentDescription }) {
        val scale = min(size.width / image.width, size.height / image.height)
        val shownWidth = image.width * scale
        val shownHeight = image.height * scale
        val left = (size.width - shownWidth) / 2f
        val top = (size.height - shownHeight) / 2f
        drawImage(
            image,
            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
            dstSize = IntSize(shownWidth.roundToInt(), shownHeight.roundToInt()),
            filterQuality = FilterQuality.Medium
        )
        if (developing) {
            val srcOffset = IntOffset((window.left * image.width).roundToInt(), (window.top * image.height).roundToInt())
            val srcSize = IntSize(
                ((window.right - window.left) * image.width).roundToInt().coerceAtLeast(1),
                ((window.bottom - window.top) * image.height).roundToInt().coerceAtLeast(1)
            )
            val dstOffset = IntOffset(
                (left + window.left * shownWidth).roundToInt(), (top + window.top * shownHeight).roundToInt()
            )
            val dstSize = IntSize(
                ((window.right - window.left) * shownWidth).roundToInt().coerceAtLeast(1),
                ((window.bottom - window.top) * shownHeight).roundToInt().coerceAtLeast(1)
            )
            drawImage(
                image, srcOffset, srcSize, dstOffset, dstSize,
                colorFilter = ColorFilter.colorMatrix(developMatrix(progress)),
                filterQuality = FilterQuality.Medium
            )
            drawRect(
                Color(0xFF22302E).copy(alpha = (1f - progress).pow(1.6f) * 0.9f),
                topLeft = Offset(dstOffset.x.toFloat(), dstOffset.y.toFloat()),
                size = Size(dstSize.width.toFloat(), dstSize.height.toFloat())
            )
        }
    }
}

private fun developMatrix(progress: Float): ColorMatrix {
    val saturation = progress.pow(1.5f)
    val brightness = 0.35f + 0.65f * progress
    return ColorMatrix().apply {
        setToSaturation(saturation)
        timesAssign(ColorMatrix().apply { setToScale(brightness, brightness, brightness * (1.1f - 0.1f * progress), 1f) })
    }
}

@Composable
private fun ShakeListener(enabled: Boolean, onShake: () -> Unit) {
    val context = LocalContext.current
    DisposableEffect(enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = Triple(event.values[0], event.values[1], event.values[2])
                val force = sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH
                if (force > SHAKE_THRESHOLD) onShake()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onDispose { manager?.unregisterListener(listener) }
    }
}
