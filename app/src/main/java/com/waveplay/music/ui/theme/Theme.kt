package com.waveplay.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Deep Midnight Chill / Lo-fi / Podcast Palette
val MidnightBg = Color(0xFF0F172A)          // Xanh đêm sâu
val MidnightSurface = Color(0xFF1E293B)     // Xanh đá đậm (Card / Mini-player)
val MidnightElevated = Color(0xFF273549)    // Thẻ nổi / Dialog
val MidnightChipBg = Color(0xFF283548)      // Nền chip chưa chọn
val TextPrimary = Color(0xFFF8FAFC)         // Trắng khói
val TextSecondary = Color(0xFF94A3B8)       // Xám xanh nhạt
val AccentViolet = Color(0xFF8B5CF6)        // Tím Violet chủ đạo
val AccentVioletDark = Color(0xFF5B21B6)    // Tím đậm
val AccentAmber = Color(0xFFF59E0B)         // Vàng hổ phách ấm (LIVE / Timer / Star)

// Aliases so existing imports stay clean
val SpotifyBlack = MidnightBg
val SpotifySurface = MidnightSurface
val SpotifySurfaceElevated = MidnightElevated
val SpotifyChipBg = MidnightChipBg
val SpotifyGreen = AccentViolet
val SpotifyGreenDark = AccentVioletDark
val SpotifyAvatarBlue = AccentAmber
val SpotifyTextMuted = TextSecondary

private val MidnightChillColorScheme = darkColorScheme(
    primary = AccentViolet,
    onPrimary = Color.White,
    primaryContainer = AccentVioletDark,
    onPrimaryContainer = TextPrimary,
    secondary = AccentAmber,
    onSecondary = Color(0xFF1E1B18),
    secondaryContainer = MidnightChipBg,
    onSecondaryContainer = TextPrimary,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF334155)
)

@Composable
fun WavePlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MidnightChillColorScheme,
        content = content
    )
}
