package com.audiooo.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * Audiooo is a dark-only, AMOLED-first application: the scheme is fixed and
 * never follows the system light/dark setting.
 */
private val ObsidianColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = OnAccent,
    primaryContainer = AccentContainer,
    onPrimaryContainer = Accent,
    secondary = ObsidianTextSecondary,
    onSecondary = ObsidianBlack,
    secondaryContainer = ObsidianSurfaceSecondary,
    onSecondaryContainer = ObsidianTextPrimary,
    tertiary = Accent,
    onTertiary = OnAccent,
    background = ObsidianBlack,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceSecondary,
    onSurfaceVariant = ObsidianTextSecondary,
    surfaceTint = Accent,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceSecondary,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = ObsidianSurfaceElevated,
    inverseSurface = ObsidianTextPrimary,
    inverseOnSurface = ObsidianBlack,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = ObsidianRed,
    onError = ObsidianBlack,
    scrim = ObsidianBlack,
)

@Composable
fun AudioooTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ObsidianColorScheme,
        typography = AudioooTypography,
        shapes = AudioooShapes,
        content = content,
    )
}
