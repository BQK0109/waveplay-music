package com.waveplay.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandBlue = Color(0xFF174374)
val BrandBlueLight = Color(0xFF255F9E)
val BrandAccent = Color(0xFF56B4FF)
val DeepNavyBg = Color(0xFF0A1628)
val NavySurface = Color(0xFF102542)
val NavySurfaceVariant = Color(0xFF19355C)

private val WaveBlueColorScheme = darkColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueLight,
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = BrandAccent,
    onSecondary = Color(0xFF06203B),
    secondaryContainer = Color(0xFF1E4976),
    onSecondaryContainer = Color(0xFFE0F2FE),
    background = DeepNavyBg,
    onBackground = Color(0xFFF1F5F9),
    surface = NavySurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = Color(0xFFB3C7E0),
    outline = Color(0xFF2C5282)
)

@Composable
fun WavePlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WaveBlueColorScheme,
        content = content
    )
}
