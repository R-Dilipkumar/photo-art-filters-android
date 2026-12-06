package com.artisan.nprstudio.debug

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.artisan.nprstudio.ui.DarkroomTheme
import com.artisan.nprstudio.ui.EditorTab
import com.artisan.nprstudio.ui.StudioScreen
import com.artisan.nprstudio.ui.StudioViewModel
import java.io.File

class ScreenshotActivity : ComponentActivity() {

    private val studio: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val requestedTab = intent.getStringExtra("tab")
        val tab = EditorTab.entries.firstOrNull { it.name.equals(requestedTab, ignoreCase = true) } ?: EditorTab.Looks
        if (savedInstanceState == null) {
            intent.getStringExtra("photo")?.let { studio.loadPhoto(Uri.fromFile(File(filesDir, it))) }
            if (!intent.getBooleanExtra("auto", true)) studio.toggleAuto()
            intent.getStringExtra("look")?.let { studio.selectLook(it) }
        }
        setContent {
            DarkroomTheme {
                StudioScreen(studio, initialTab = tab)
            }
        }
    }
}
