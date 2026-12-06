package com.artisan.nprstudio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.artisan.nprstudio.lab.Adjust
import com.artisan.nprstudio.lab.Band
import com.artisan.nprstudio.lab.BwFilter
import com.artisan.nprstudio.lab.CurveChannel
import com.artisan.nprstudio.lab.LeakColor
import com.artisan.nprstudio.lab.Tool

@Composable
fun EditPanel(state: StudioState, vm: StudioViewModel, modifier: Modifier = Modifier) {
    var tool by rememberSaveable { mutableStateOf(Tool.Light) }
    val final = state.final
    Column(modifier.fillMaxSize()) {
        ChipRow(
            options = Tool.entries,
            selected = tool,
            label = { it.label },
            onSelect = { tool = it },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        )
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            when (tool) {
                Tool.Mixer -> MixerTool(state, vm)
                Tool.Grade -> GradeTool(state, vm)
                Tool.Curves -> CurvesTool(state, vm)
                else -> for (adjust in Adjust.inTool(tool)) {
                    AdjustSlider(adjust, final[adjust], vm::setAdjust, vm::endGesture, vm::resetAdjust)
                    if (adjust == Adjust.Mono && final[Adjust.Mono] > 0f) {
                        val filter = final.options.bwFilter ?: BwFilter.Neutral
                        Text("Lens filter", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
                        ChipRow(BwFilter.entries, filter, { it.label }, { f -> vm.setOptions { it.copy(bwFilter = f) } })
                    }
                    if (adjust == Adjust.LeakAngle && final[Adjust.Leak] > 0f) {
                        val color = final.options.leakColor ?: LeakColor.Warm
                        Text("Leak color", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
                        ChipRow(LeakColor.entries, color, { it.label }, { c -> vm.setOptions { it.copy(leakColor = c) } })
                    }
                }
            }
            Spacer(Modifier.padding(4.dp))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Double-tap a slider name to undo your change to it.",
                style = MaterialTheme.typography.labelSmall,
                color = Darkroom.Faint,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            )
            TextButton(onClick = vm::resetEdits, enabled = !state.edit.mine.isNeutral) {
                Text("Reset my edits", color = if (state.edit.mine.isNeutral) Darkroom.Faint else Darkroom.Safelight)
            }
        }
    }
}

@Composable
private fun MixerTool(state: StudioState, vm: StudioViewModel) {
    var band by rememberSaveable { mutableStateOf(Band.Orange) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        for (b in Band.entries) {
            Swatch(Color(b.swatchArgb), b == band, "${b.label} colors", size = 28.dp) { band = b }
        }
    }
    Text("${band.label} colors", style = MaterialTheme.typography.labelMedium, color = Darkroom.Muted)
    val (hue, sat, lum) = Adjust.mixer(band)
    for (adjust in listOf(hue, sat, lum)) {
        AdjustSlider(adjust, state.final[adjust], vm::setAdjust, vm::endGesture, vm::resetAdjust)
    }
}

@Composable
private fun GradeTool(state: StudioState, vm: StudioViewModel) {
    val final = state.final
    val zones = listOf(
        Triple("Shadows", Adjust.ShadowHue, Adjust.ShadowTint),
        Triple("Midtones", Adjust.MidHue, Adjust.MidTint),
        Triple("Highlights", Adjust.HighHue, Adjust.HighTint)
    )
    for ((name, hue, amount) in zones) {
        SectionLabel(name)
        HueSlider("Color", final[hue], { vm.setAdjust(hue, it) }, vm::endGesture)
        AdjustSlider(amount, final[amount], vm::setAdjust, vm::endGesture, vm::resetAdjust, label = "Amount")
    }
    SectionLabel("Blend")
    AdjustSlider(Adjust.Balance, final[Adjust.Balance], vm::setAdjust, vm::endGesture, vm::resetAdjust)
}

@Composable
private fun CurvesTool(state: StudioState, vm: StudioViewModel) {
    var channel by rememberSaveable { mutableStateOf(CurveChannel.Master) }
    val curves = state.edit.mine.editableCurves
    ChipRow(CurveChannel.entries, channel, { it.label }, { channel = it }, contentPadding = PaddingValues(vertical = 6.dp))
    CurveEditor(
        curve = curves[channel],
        channel = channel,
        onChange = { vm.setCurves(curves.with(channel, it)) },
        onFinished = vm::endGesture
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Drag the line to bend it. Double-tap a point to remove it. Your curve sits on top of the look's.",
            style = MaterialTheme.typography.labelSmall,
            color = Darkroom.Faint,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = {
            vm.setCurves(curves.with(channel, com.artisan.nprstudio.lab.Curve.IDENTITY))
            vm.endGesture()
        }) {
            Text("Straighten", color = Darkroom.Safelight)
        }
    }
}
