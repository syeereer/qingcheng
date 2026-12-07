package com.qingcheng.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val QingChengColors = lightColorScheme(
    primary = Ink,
    onPrimary = White,
    primaryContainer = Lime,
    onPrimaryContainer = Ink,
    secondary = Sky,
    onSecondary = White,
    secondaryContainer = PaperDeep,
    onSecondaryContainer = Ink,
    tertiary = Lime,
    onTertiary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperDeep,
    onSurfaceVariant = InkSoft,
    error = DangerText,
    onError = White,
    outline = Line,
)

@Composable
fun QingChengTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QingChengColors,
        typography = QingChengTypography,
        content = content,
    )
}
