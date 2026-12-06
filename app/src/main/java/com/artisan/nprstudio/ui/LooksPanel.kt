package com.artisan.nprstudio.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.artisan.nprstudio.looks.LookCatalog
import com.artisan.nprstudio.looks.LookGroup
import kotlin.math.roundToInt

@Composable
fun LooksPanel(state: StudioState, vm: StudioViewModel, modifier: Modifier = Modifier) {
    var searching by rememberSaveable { mutableStateOf(false) }
    val look = state.look
    Column(modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextChip("Auto fix", state.edit.autoOn) { vm.toggleAuto() }
            if (look != null && !searching) {
                Slider(
                    value = state.edit.lookStrength,
                    onValueChange = { vm.setStrength(it) },
                    onValueChangeFinished = { vm.endGesture() },
                    colors = SliderDefaults.colors(
                        thumbColor = Darkroom.Paper,
                        activeTrackColor = Darkroom.Safelight,
                        inactiveTrackColor = Darkroom.Line
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .semantics { contentDescription = "Look strength" }
                )
                Text("${(state.edit.lookStrength * 100).roundToInt()}%", style = NumberStyle)
            } else {
                Spacer(Modifier.weight(1f))
            }
            TextButton(onClick = {
                searching = !searching
                if (!searching) vm.search("")
            }) {
                Text(if (searching) "Close" else "Search", color = Darkroom.Safelight)
            }
        }

        if (searching) {
            SearchBox(state, vm, onPicked = { searching = false; vm.search("") })
            return@Column
        }

        val family = LookCatalog.families[state.familyIndex]
        val group = look?.let { LookCatalog.group(it.groupId) }
        if (group != null && group.looks.size > 1) {
            ChipRow(
                options = group.looks,
                selected = look?.takeIf { it.groupId == group.id },
                label = { it.variant },
                onSelect = { vm.selectLook(it.id) },
                contentPadding = PaddingValues(horizontal = 12.dp)
            )
        }
        val note = when {
            look != null && look.variantNote.isNotEmpty() -> "${look.description} ${look.variantNote}"
            group != null -> group.description
            else -> family.blurb
        }
        Text(
            note,
            style = MaterialTheme.typography.bodySmall,
            color = Darkroom.Muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        LookStrip(
            groups = family.groups,
            selectedGroupId = look?.groupId,
            thumbnails = state.lookThumbs,
            onNone = { vm.clearLook() },
            onSelect = { vm.selectGroup(it) }
        )
        Spacer(Modifier.weight(1f))
        CategoryDial(
            categories = LookCatalog.families.map { it.name },
            selected = state.familyIndex,
            onSelected = vm::selectFamily
        )
    }
}

@Composable
private fun LookStrip(
    groups: List<LookGroup>,
    selectedGroupId: String?,
    thumbnails: Map<String, Bitmap>,
    onNone: () -> Unit,
    onSelect: (String) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(groups) { listState.scrollToItem(0) }
    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "none") {
            Tile(label = "None", selected = selectedGroupId == null, bitmap = null, fit = false, onClick = onNone)
        }
        items(groups, key = { it.id }) { group ->
            Tile(
                label = group.name,
                selected = group.id == selectedGroupId,
                bitmap = thumbnails[group.base.id],
                fit = group.base.recipe.options.frame != null,
                onClick = { onSelect(group.id) }
            )
        }
    }
}

@Composable
fun Tile(label: String, selected: Boolean, bitmap: Bitmap?, fit: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        Modifier
            .width(74.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(68.dp)
                .clip(shape)
                .background(Darkroom.Raised)
                .border(
                    if (selected) BorderStroke(2.dp, Darkroom.Safelight) else BorderStroke(1.dp, Darkroom.Line),
                    shape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                val image = remember(bitmap) { bitmap.asImageBitmap() }
                Image(
                    bitmap = image,
                    contentDescription = label,
                    contentScale = if (fit) ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (selected) 2.dp else 1.dp)
                        .clip(RoundedCornerShape(5.dp))
                )
            } else {
                Text("—", color = Darkroom.Faint)
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Darkroom.Safelight else Darkroom.Paper,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}

@Composable
private fun SearchBox(state: StudioState, vm: StudioViewModel, onPicked: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Column(Modifier.padding(horizontal = 12.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Darkroom.Raised)
                .border(1.dp, Darkroom.Line, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            if (state.searchQuery.isEmpty()) {
                Text("Try: portrait, expired, flash, teal, night", color = Darkroom.Faint, style = MaterialTheme.typography.bodyMedium)
            }
            BasicTextField(
                value = state.searchQuery,
                onValueChange = vm::search,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Darkroom.Paper),
                cursorBrush = SolidColor(Darkroom.Safelight),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus)
                    .semantics { contentDescription = "Search looks" }
            )
        }
        val results = state.searchResults
        Text(
            when {
                state.searchQuery.isBlank() -> "${LookCatalog.count} looks to search"
                results.isEmpty() -> "No look matches"
                else -> "${results.size} found"
            },
            style = MaterialTheme.typography.labelSmall,
            color = Darkroom.Muted,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        LazyColumn(Modifier.fillMaxWidth().height(200.dp)) {
            items(results, key = { it.id }) { look ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            vm.selectLook(look.id)
                            onPicked()
                        }
                        .padding(vertical = 8.dp)
                ) {
                    Text(look.fullName, style = MaterialTheme.typography.bodyMedium, color = Darkroom.Paper)
                    Text(look.family, style = MaterialTheme.typography.labelSmall, color = Darkroom.Muted)
                }
            }
        }
    }
}
