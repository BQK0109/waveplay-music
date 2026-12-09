package com.waveplay.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SpotifyBlack = Color(0xFF0A0A0A)
val SpotifySurface = Color(0xFF141414)
val SpotifySurfaceElevated = Color(0xFF1E1E1E)
val SpotifyChipBg = Color(0xFF262626)
val SpotifyGreen = Color(0xFF1ED760)
val SpotifyGreenDark = Color(0xFF159A43)
val SpotifyAvatarBlue = Color(0xFF539BF5)
val SpotifyTextMuted = Color(0xFFA7A7A7)

private val StarDarkGreenColorScheme = darkColorScheme(
    primary = SpotifyGreen,
    onPrimary = Color.Black,
    primaryContainer = SpotifyGreenDark,
    onPrimaryContainer = Color.White,
    secondary = SpotifyGreen,
    onSecondary = Color.Black,
    secondaryContainer = SpotifyChipBg,
    onSecondaryContainer = Color.White,
    background = SpotifyBlack,
    onBackground = Color.White,
    surface = SpotifySurface,
    onSurface = Color.White,
    surfaceVariant = SpotifySurfaceElevated,
    onSurfaceVariant = SpotifyTextMuted,
    outline = Color(0xFF333333)
)

@Composable
fun WavePlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StarDarkGreenColorScheme,
        content = content
    )
}
