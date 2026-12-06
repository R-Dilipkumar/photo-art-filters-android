package com.artisan.nprstudio.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object Darkroom {
    val Body = Color(0xFF0E0D0C)
    val Panel = Color(0xFF171513)
    val Raised = Color(0xFF221F1C)
    val Line = Color(0xFF3A3531)
    val Paper = Color(0xFFEDE6DA)
    val Muted = Color(0xFFA0978A)
    val Faint = Color(0xFF6B635A)
    val Safelight = Color(0xFFFF8A1E)
    val SafelightDim = Color(0xFF7A4315)
}

private val darkroomColors = darkColorScheme(
    primary = Darkroom.Safelight,
    onPrimary = Color(0xFF1C0F04),
    primaryContainer = Darkroom.SafelightDim,
    onPrimaryContainer = Darkroom.Paper,
    secondary = Darkroom.Paper,
    onSecondary = Darkroom.Body,
    secondaryContainer = Darkroom.Raised,
    onSecondaryContainer = Darkroom.Paper,
    background = Darkroom.Body,
    onBackground = Darkroom.Paper,
    surface = Darkroom.Panel,
    onSurface = Darkroom.Paper,
    surfaceVariant = Darkroom.Raised,
    onSurfaceVariant = Darkroom.Muted,
    surfaceContainer = Darkroom.Panel,
    surfaceContainerHigh = Darkroom.Raised,
    surfaceContainerHighest = Darkroom.Raised,
    outline = Darkroom.Line,
    outlineVariant = Darkroom.Line
)

private val base = Typography()

private val darkroomType = base.copy(
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    labelSmall = base.labelSmall.copy(letterSpacing = 0.4.sp),
    labelMedium = base.labelMedium.copy(letterSpacing = 0.2.sp)
)

val NumberStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Darkroom.Muted)

val ModeStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)

@Composable
fun DarkroomTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkroomColors, typography = darkroomType, content = content)
}
