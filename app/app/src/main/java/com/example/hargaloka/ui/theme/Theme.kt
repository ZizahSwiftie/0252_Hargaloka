package com.example.hargaloka.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = HargalokaGreen,
    onPrimary = Color.White,
    primaryContainer = HargalokaGreenLight,
    onPrimaryContainer = HargalokaGreenDark,
    secondary = HargalokaGreenDark,
    onSecondary = Color.White,
    secondaryContainer = HargalokaGreenLight,
    onSecondaryContainer = HargalokaGreenDark,
    background = HargalokaBackground,
    onBackground = HargalokaOnBackground,
    surface = HargalokaSurface,
    onSurface = HargalokaOnBackground,
    surfaceVariant = HargalokaSurfaceVariant,
    onSurfaceVariant = HargalokaOnSurfaceVariant
)

@Composable
fun HargalokaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}