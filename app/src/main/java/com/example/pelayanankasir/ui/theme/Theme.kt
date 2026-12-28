package com.example.pelayanankasir.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SeafoodLightColorScheme = lightColorScheme(
    primary = OceanBlueDark,
    onPrimary = Color.White,
    primaryContainer = SeaTintSoft,
    onPrimaryContainer = OceanBlueDark,
    secondary = MarineTeal,
    onSecondary = Color.White,
    secondaryContainer = SeaTintSoft,
    onSecondaryContainer = MarineTeal,
    tertiary = SandyGold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF3D6),
    onTertiaryContainer = Color(0xFF6E4700),
    background = SeafoamLight,
    onBackground = SeaTextDark,
    surface = SeaCardBg,
    onSurface = SeaTextDark,
    surfaceVariant = SeaTintSoft,
    onSurfaceVariant = SeaTextDark,
    error = CoralRed,
    onError = Color.White
)

@Composable
fun PelayananKasirTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SeafoodLightColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
