package com.qingcheng.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.qingcheng.app.data.settings.AppTheme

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

private val GameColors = lightColorScheme(
    primary = GameInk,
    onPrimary = GameWhite,
    primaryContainer = GameLime,
    onPrimaryContainer = GameInk,
    secondary = Sky,
    onSecondary = GameWhite,
    secondaryContainer = GamePaperDeep,
    onSecondaryContainer = GameInk,
    tertiary = GameTomato,
    onTertiary = GameWhite,
    background = GamePaper,
    onBackground = GameInk,
    surface = GamePaper,
    onSurface = GameInk,
    surfaceVariant = GamePaperDeep,
    onSurfaceVariant = GameInkSoft,
    error = DangerText,
    onError = GameWhite,
    outline = GameLine,
)

val LocalAppTheme = staticCompositionLocalOf { AppTheme.MINIMAL }

@Composable
fun QingChengTheme(
    theme: AppTheme = AppTheme.MINIMAL,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalAppTheme provides theme) {
        MaterialTheme(
            colorScheme = if (theme == AppTheme.GAME) GameColors else QingChengColors,
            typography = QingChengTypography,
            content = content,
        )
    }
}
