package com.artisan.nprstudio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.artisan.nprstudio.lab.Adjust
import com.artisan.nprstudio.lab.CropRatio
import com.artisan.nprstudio.lab.FrameStyle
import com.artisan.nprstudio.lab.Paper
import com.artisan.nprstudio.lab.Stamp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val PAPER_FRAMES = setOf(
    FrameStyle.Instant, FrameStyle.InstantSquare, FrameStyle.InstantMini, FrameStyle.InstantWide,
    FrameStyle.PeelApart, FrameStyle.WhiteBorder, FrameStyle.RetroPrint, FrameStyle.Deckle, FrameStyle.SlideMount
)

private val FIXED_SHAPE_FRAMES = setOf(
    FrameStyle.Instant, FrameStyle.InstantSquare, FrameStyle.InstantMini, FrameStyle.InstantWide,
    FrameStyle.PeelApart, FrameStyle.FilmStrip, FrameStyle.SlideMount, FrameStyle.Cinema, FrameStyle.Super8
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FramePanel(state: StudioState, vm: StudioViewModel, modifier: Modifier = Modifier) {
    val options = state.final.options.resolved()
    var pickingDate by remember { mutableStateOf(false) }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        SectionLabel("Frame")
        ChipRow(FrameStyle.entries, options.frame, { it.label }, { f -> vm.setOptions { it.copy(frame = f) } })

        if (options.frame in PAPER_FRAMES) {
            SectionLabel("Paper")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (paper in Paper.entries) {
                    Swatch(Color(0xFF000000.toInt() or paper.rgb), paper == options.paper, "${paper.label} paper") {
                        vm.setOptions { it.copy(paper = paper) }
                    }
                }
            }
        }

        SectionLabel("Date stamp")
        ChipRow(Stamp.entries, options.stamp, { it.label }, { s -> vm.setOptions { it.copy(stamp = s) } })
        if (options.stamp != Stamp.Off) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    state.stampDate.toString(),
                    style = NumberStyle.copy(color = Darkroom.Paper),
                    modifier = Modifier.weight(1f)
                )
                if (state.photoDate != null) {
                    TextChip("Photo date", state.edit.customStampDate == null) { vm.setStampDate(null) }
                }
                TextChip("Today", state.edit.customStampDate == LocalDate.now()) { vm.setStampDate(LocalDate.now()) }
                TextChip("Pick", false) { pickingDate = true }
            }
        }

        SectionLabel("Crop")
        val cropLocked = options.frame in FIXED_SHAPE_FRAMES
        ChipRow(
            CropRatio.entries,
            if (cropLocked) null else options.crop,
            { it.label },
            { c -> vm.setOptions { it.copy(crop = c) } }
        )
        if (cropLocked) {
            Text(
                "This frame sets its own shape, so crop is ignored.",
                style = MaterialTheme.typography.labelSmall,
                color = Darkroom.Faint,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(8.dp))
        AdjustSlider(Adjust.Straighten, state.final[Adjust.Straighten], vm::setAdjust, vm::endGesture, vm::resetAdjust)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextChip("Rotate 90°", false) { vm.rotate() }
            TextChip("Use the look's frame", false) { vm.resetFrameChoices() }
        }
        Text(" ", modifier = Modifier.padding(bottom = 8.dp))
    }

    if (pickingDate) {
        val initial = state.stampDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial)
        DatePickerDialog(
            onDismissRequest = { pickingDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        vm.setStampDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    pickingDate = false
                }) { Text("Use date") }
            },
            dismissButton = { TextButton(onClick = { pickingDate = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
