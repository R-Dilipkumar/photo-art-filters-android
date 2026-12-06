package com.artisan.nprstudio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.artisan.nprstudio.lab.Curve
import com.artisan.nprstudio.lab.CurveChannel
import com.artisan.nprstudio.lab.CurvePoint
import kotlin.math.hypot

fun channelColor(channel: CurveChannel): Color = when (channel) {
    CurveChannel.Master -> Darkroom.Paper
    CurveChannel.Red -> Color(0xFFE5484D)
    CurveChannel.Green -> Color(0xFF4CB85C)
    CurveChannel.Blue -> Color(0xFF3D7BE0)
}

@Composable
fun CurveEditor(
    curve: Curve,
    channel: CurveChannel,
    onChange: (Curve) -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latest by rememberUpdatedState(curve)
    val onChangeNow by rememberUpdatedState(onChange)
    val onFinishedNow by rememberUpdatedState(onFinished)
    var dragging by remember { mutableIntStateOf(-1) }
    val lineColor = channelColor(channel)

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1.6f)
            .semantics { contentDescription = "${channel.label} tone curve. Drag to bend, double tap a point to remove it." }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { tap ->
                    val index = nearestPoint(latest, tap, size.width.toFloat(), size.height.toFloat())
                    if (index > 0 && index < latest.points.lastIndex) {
                        onChangeNow(latest.withoutPoint(index))
                        onFinishedNow()
                    }
                })
            }
            .pointerInput(Unit) {
                var working = latest
                detectDragGestures(
                    onDragStart = { start ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        working = latest
                        val index = nearestPoint(working, start, w, h)
                        if (index >= 0) {
                            dragging = index
                        } else {
                            val x = (start.x / w).coerceIn(0.02f, 0.98f)
                            working = working.withAdded(CurvePoint(x, working.eval(x)))
                            dragging = working.points.indexOfFirst { kotlin.math.abs(it.x - x) < 1e-4f }
                            onChangeNow(working)
                        }
                    },
                    onDragEnd = {
                        dragging = -1
                        onFinishedNow()
                    },
                    onDragCancel = {
                        dragging = -1
                        onFinishedNow()
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val index = dragging
                        val points = working.points
                        if (index !in points.indices) return@detectDragGestures
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val lowX = if (index == 0) 0f else points[index - 1].x + 0.02f
                        val highX = if (index == points.lastIndex) 1f else points[index + 1].x - 0.02f
                        val x = (change.position.x / w).coerceIn(lowX, maxOf(lowX, highX))
                        val y = (1f - change.position.y / h).coerceIn(0f, 1f)
                        working = working.withPoint(index, CurvePoint(x, y))
                        onChangeNow(working)
                    }
                )
            }
    ) {
        val w = size.width
        val h = size.height
        drawRect(Darkroom.Raised)
        for (i in 1..3) {
            val gx = w * i / 4f
            val gy = h * i / 4f
            drawLine(Darkroom.Line, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            drawLine(Darkroom.Line, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
        }
        drawLine(Darkroom.Faint, Offset(0f, h), Offset(w, 0f), strokeWidth = 1f)
        val path = Path()
        val steps = 96
        for (s in 0..steps) {
            val x = s / steps.toFloat()
            val px = x * w
            val py = (1f - curve.eval(x)) * h
            if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, lineColor, style = Stroke(width = 2.5.dp.toPx()))
        curve.points.forEachIndexed { i, p ->
            val center = Offset(p.x * w, (1f - p.y) * h)
            drawCircle(Darkroom.Body, radius = 7.dp.toPx(), center = center)
            drawCircle(if (i == dragging) Darkroom.Safelight else lineColor, radius = 5.dp.toPx(), center = center)
        }
    }
}

private fun nearestPoint(curve: Curve, at: Offset, w: Float, h: Float): Int {
    var best = -1
    var bestDistance = 48f
    curve.points.forEachIndexed { i, p ->
        val d = hypot(p.x * w - at.x, (1f - p.y) * h - at.y)
        if (d < bestDistance) {
            bestDistance = d
            best = i
        }
    }
    return best
}
