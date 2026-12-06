package com.artisan.nprstudio.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.artisan.nprstudio.looks.LookCatalog
import kotlinx.coroutines.delay
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DarkroomTheme {
                StudioScreen()
            }
        }
    }
}

@Composable
fun StudioScreen(vm: StudioViewModel = viewModel(), initialTab: EditorTab = EditorTab.Looks) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(vm::loadPhoto)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Darkroom.Body)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        TopBar(
            state = state,
            onOpen = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            onUndo = vm::undo,
            onRedo = vm::redo,
            onSave = vm::export
        )
        Preview(state, vm, Modifier.weight(1f))
        ModeTabs(tab) { tab = it }
        Box(
            Modifier
                .fillMaxWidth()
                .height(PANEL_HEIGHT)
                .background(Darkroom.Panel)
        ) {
            when (tab) {
                EditorTab.Looks -> LooksPanel(state, vm)
                EditorTab.Edit -> EditPanel(state, vm)
                EditorTab.Art -> ArtPanel(state, vm)
                EditorTab.Frame -> FramePanel(state, vm)
            }
        }
    }
}

private val PANEL_HEIGHT = 318.dp
private val TOP_BUTTON_PADDING = PaddingValues(horizontal = 9.dp, vertical = 8.dp)

@Composable
private fun TopBar(
    state: StudioState,
    onOpen: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 10.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onOpen, contentPadding = TOP_BUTTON_PADDING) { Text("Open", color = Darkroom.Paper) }
        // weight(1f): the buttons keep their size, the title wraps if space is short.
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        ) {
            Text(
                state.look?.name ?: "No look",
                style = MaterialTheme.typography.titleSmall,
                color = Darkroom.Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                state.look?.let { listOf(it.variant, it.family).filter(String::isNotEmpty).joinToString(" · ") }
                    ?: "${LookCatalog.count} looks",
                style = MaterialTheme.typography.labelSmall,
                color = Darkroom.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        TextButton(onClick = onUndo, enabled = state.canUndo, contentPadding = TOP_BUTTON_PADDING) {
            Text("Undo", color = if (state.canUndo) Darkroom.Paper else Darkroom.Faint)
        }
        TextButton(onClick = onRedo, enabled = state.canRedo, contentPadding = TOP_BUTTON_PADDING) {
            Text("Redo", color = if (state.canRedo) Darkroom.Paper else Darkroom.Faint)
        }
        Button(
            onClick = onSave,
            enabled = !state.busy,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Darkroom.Safelight, contentColor = Darkroom.Body),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text("Save")
        }
    }
}

@Composable
private fun Preview(state: StudioState, vm: StudioViewModel, modifier: Modifier) {
    var holding by remember { mutableStateOf(false) }
    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3500)
            vm.dismissMessage()
        }
    }
    // Preview. Press and hold to see the original photo.
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    holding = true
                    tryAwaitRelease()
                    holding = false
                })
            },
        contentAlignment = Alignment.Center
    ) {
        val shown = if (holding) state.source else state.rendered
        if (shown != null) {
            val image = remember(shown) { shown.asImageBitmap() }
            if (holding) {
                Image(image, "Original photo", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            } else {
                DevelopingImage(image, state.renderedWindow, state.revealToken, "Edited photo", Modifier.fillMaxSize())
            }
        }
        if (holding) {
            Tag("ORIGINAL", Modifier.align(Alignment.TopStart))
        }
        if (state.busy) {
            CircularProgressIndicator(
                color = Darkroom.Safelight,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(18.dp)
            )
        }
        val message = state.message
        if (message != null) {
            Text(
                message,
                style = MaterialTheme.typography.labelMedium,
                color = Darkroom.Paper,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Darkroom.Raised)
                    .clickable { vm.dismissMessage() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        } else if (!state.hasPhoto && state.look == null) {
            Text(
                "Sample picture. Tap Open to use your own photo. Hold the picture to see the original.",
                style = MaterialTheme.typography.labelSmall,
                color = Darkroom.Muted,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
private fun Tag(text: String, modifier: Modifier) {
    Text(
        text,
        style = ModeStyle,
        color = Darkroom.Body,
        modifier = modifier
            .padding(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Darkroom.Safelight)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun ModeTabs(selected: EditorTab, onSelect: (EditorTab) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Darkroom.Panel)
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        for (tab in EditorTab.entries) {
            val isSelected = tab == selected
            Column(
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onSelect(tab) }
                    .semantics {
                        role = Role.Tab
                        this.selected = isSelected
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    tab.label.uppercase(Locale.US),
                    style = ModeStyle,
                    color = if (isSelected) Darkroom.Safelight else Darkroom.Muted
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Darkroom.Safelight else Darkroom.Panel)
                )
            }
        }
    }
}
