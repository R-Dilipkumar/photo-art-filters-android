package com.artisan.nprstudio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.artisan.nprstudio.lab.Adjust
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

fun snapToNeutral(adjust: Adjust, value: Float): Float = when {
    adjust == Adjust.Exposure -> if (abs(value) < 0.04f) 0f else (value * 100f).roundToInt() / 100f
    adjust.isAngle -> value.roundToInt().toFloat()
    abs(value) < 1.5f -> 0f
    else -> value.roundToInt().toFloat()
}

fun formatAdjust(adjust: Adjust, value: Float): String = when {
    adjust == Adjust.Exposure -> if (value == 0f) "0" else String.format(Locale.US, "%+.2f", value)
    adjust.isAngle -> "${value.roundToInt()}°"
    adjust == Adjust.Straighten -> if (value == 0f) "0°" else String.format(Locale.US, "%+.1f°", value)
    adjust.min < 0f -> if (value.roundToInt() == 0) "0" else String.format(Locale.US, "%+d", value.roundToInt())
    value.roundToInt() == 0 -> "Off"
    else -> value.roundToInt().toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValueSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onFinished: () -> Unit,
    onReset: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .pointerInput(onReset) { detectTapGestures(onDoubleTap = { onReset?.invoke() }) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(valueText, style = NumberStyle)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            onValueChangeFinished = onFinished,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = Darkroom.Paper),
            track = { ValueTrack(value, range) },
            modifier = Modifier
                .height(32.dp)
                .semantics { contentDescription = "$label $valueText" }
        )
    }
}

@Composable
private fun ValueTrack(value: Float, range: ClosedFloatingPointRange<Float>) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        val span = range.endInclusive - range.start
        fun xOf(v: Float) = ((v - range.start) / span).coerceIn(0f, 1f) * size.width
        val y = size.height / 2f
        drawLine(Darkroom.Line, Offset(0f, y), Offset(size.width, y), strokeWidth = size.height, cap = StrokeCap.Round)
        val origin = if (range.start < 0f && range.endInclusive > 0f) 0f else range.start
        drawLine(
            Darkroom.Safelight, Offset(xOf(origin), y), Offset(xOf(value), y),
            strokeWidth = size.height, cap = StrokeCap.Round
        )
        if (origin != range.start) {
            val x = xOf(origin)
            drawLine(Darkroom.Faint, Offset(x, -size.height * 1.5f), Offset(x, size.height * 2.5f), strokeWidth = 2f)
        }
    }
}

@Composable
fun AdjustSlider(
    adjust: Adjust,
    shown: Float,
    onChange: (Adjust, Float) -> Unit,
    onFinished: () -> Unit,
    onReset: (Adjust) -> Unit,
    label: String = adjust.label
) {
    ValueSlider(
        label = label,
        valueText = formatAdjust(adjust, shown),
        value = shown,
        range = adjust.min..adjust.max,
        onChange = { onChange(adjust, snapToNeutral(adjust, it)) },
        onFinished = onFinished,
        onReset = { onReset(adjust) }
    )
}

@Composable
fun HueSlider(
    label: String,
    hue: Float,
    onChange: (Float) -> Unit,
    onFinished: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("${hue.roundToInt()}°", style = NumberStyle)
        }
        Box(contentAlignment = Alignment.Center) {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(6.dp)
            ) {
                val stops = (0..12).map { Color.hsv(it * 30f % 360f, 0.75f, 0.95f) }
                drawRoundRect(
                    brush = Brush.horizontalGradient(stops),
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(size.height / 2f)
                )
            }
            Slider(
                value = hue,
                onValueChange = { onChange(it.roundToInt().toFloat()) },
                onValueChangeFinished = onFinished,
                valueRange = 0f..360f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.hsv(hue % 360f, 0.75f, 0.95f),
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent
                ),
                modifier = Modifier
                    .height(32.dp)
                    .semantics { contentDescription = "$label ${hue.roundToInt()} degrees" }
            )
        }
    }
}

@Composable
fun <T> ChipRow(
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    Row(
        modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (option in options) {
            TextChip(label(option), option == selected) { onSelect(option) }
        }
    }
}

@Composable
fun TextChip(text: String, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier
            .clip(shape)
            .background(if (selected) Darkroom.SafelightDim else Darkroom.Raised)
            .border(1.dp, if (selected) Darkroom.Safelight else Darkroom.Line, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = when {
                !enabled -> Darkroom.Faint
                selected -> Darkroom.Paper
                else -> Darkroom.Muted
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun Swatch(color: Color, selected: Boolean, description: String, size: Dp = 30.dp, onClick: () -> Unit) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .border(if (selected) 3.dp else 1.dp, if (selected) Darkroom.Safelight else Darkroom.Line, CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(Locale.US),
        style = ModeStyle,
        color = Darkroom.Faint,
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}
