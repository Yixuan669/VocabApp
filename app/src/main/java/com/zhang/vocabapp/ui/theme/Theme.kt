package com.zhang.vocabapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenDark,
    secondary = Green,
    onSecondary = White,
    secondaryContainer = GreenLight,
    onSecondaryContainer = GreenDark,
    background = Cream,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    surfaceVariant = White,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = White,
    outline = OutlineBeige,
    outlineVariant = OutlineBeige
)

private val DarkColors = darkColorScheme(
    primary = GreenBright,
    onPrimary = GreenDark,
    primaryContainer = GreenDeep,
    onPrimaryContainer = GreenLight,
    secondary = GreenBright,
    onSecondary = GreenDark,
    secondaryContainer = GreenDeep,
    onSecondaryContainer = GreenLight,
    background = DarkBackground,
    onBackground = TextLight,
    surface = DarkSurface,
    onSurface = TextLight,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = TextLightMuted,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurface,
    surfaceContainerHighest = DarkSurface,
    outline = GreenDeep,
    outlineVariant = GreenDeep
)

/**
 * App theme with fixed brand colours (cream + white + green).
 * Dynamic wallpaper colours are turned off so the app looks the same on every phone.
 */
@Composable
fun VocabAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}