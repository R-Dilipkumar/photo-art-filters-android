package com.artisan.nprstudio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun ArtPanel(state: StudioState, vm: StudioViewModel, modifier: Modifier = Modifier) {
    val art = state.edit.art
    val def = vm.artDef(art?.shaderId)
    Column(modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextChip("Off", art == null) { vm.artOff() }
            Text(
                def?.name ?: "Turn the photo into a drawing, painting or print. Applied after your look.",
                style = MaterialTheme.typography.bodySmall,
                color = if (def != null) Darkroom.Paper else Darkroom.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        if (art != null && def != null) {
            ControlsPanel(
                shader = def,
                values = art.values,
                colors = art.colors,
                finish = art.finish,
                post = art.post,
                onValue = vm::setArtValue,
                onColor = vm::setArtColor,
                onFinish = vm::setArtFinish,
                onPost = vm::setArtPost,
                onReset = vm::resetArt,
                onSurprise = vm::surpriseArt,
                onFinished = vm::endGesture,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        ShaderStrip(
            shaders = state.artShaders,
            selectedId = art?.shaderId,
            thumbnails = state.artThumbs,
            onSelect = vm::selectArt
        )
        CategoryDial(
            categories = state.artCategories,
            selected = state.artCategoryIndex,
            onSelected = vm::selectArtCategory
        )
    }
}
