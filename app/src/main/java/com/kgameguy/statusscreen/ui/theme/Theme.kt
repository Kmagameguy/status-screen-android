package com.kgameguy.statusscreen.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightScheme = lightColorScheme(
    primary = Palette.Navy,              onPrimary = Color.White,
    primaryContainer = Palette.Tint,     onPrimaryContainer = Palette.Navy,
    secondary = Palette.Muted,           onSecondary = Color.White,
    secondaryContainer = Palette.Highlight, onSecondaryContainer = Palette.Ink,
    background = Palette.Sky,            onBackground = Palette.Ink,
    surface = Palette.Window,            onSurface = Palette.Ink,
    surfaceVariant = Palette.Tint,       onSurfaceVariant = Palette.Muted,
    outline = Palette.Navy,              outlineVariant = Palette.Shadow,
)

private val DarkScheme = darkColorScheme(
    primary = Palette.Shadow,            onPrimary = Palette.NavyDeep,
    primaryContainer = Palette.Navy,     onPrimaryContainer = Palette.Tint,
    secondary = Color(0xFFB9CDEA),       onSecondary = Palette.NavyDeep,
    secondaryContainer = Palette.Highlight, onSecondaryContainer = Palette.Ink,
    background = Color(0xFF0E1A38),      onBackground = Palette.Tint,
    surface = Palette.Ink,               onSurface = Palette.Tint,
    surfaceVariant = Palette.Navy,       onSurfaceVariant = Color(0xFFB9CDEA),
    outline = Palette.Shadow,            outlineVariant = Color(0xFF0A1228),
)

internal val StatusShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),  // text fields
    small      = RoundedCornerShape(8.dp),
    medium     = RoundedCornerShape(12.dp),
    large      = RoundedCornerShape(12.dp), // windows
)

@Composable
fun StatusScreenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = StatusTypography,
        shapes = StatusShapes,
        content = content,
    )
}
