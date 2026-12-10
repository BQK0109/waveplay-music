package com.waveplay.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppThemePalette(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val descVi: String,
    val descEn: String,
    val bg: Color,
    val surface: Color,
    val elevated: Color,
    val chipBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val playerGradientTop: Color,
    val playerGradientMid: Color,
    val isLight: Boolean = false
)

val THEME_MODERN = AppThemePalette(
    id = "modern",
    nameVi = "Hiện đại & Sôi động",
    nameEn = "Modern Vibrant",
    descVi = "Đen than • Xanh lá Neon",
    descEn = "Neutral Black • Neon Green",
    bg = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    elevated = Color(0xFF282828),
    chipBg = Color(0xFF2A2A2A),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB3B3B3),
    accent = Color(0xFF1DB954),
    accentSecondary = Color(0xFF00E5FF),
    onAccent = Color.Black,
    playerGradientTop = Color(0xFF163A24),
    playerGradientMid = Color(0xFF18241C),
    isLight = false
)

val THEME_MIDNIGHT = AppThemePalette(
    id = "midnight",
    nameVi = "Đêm & Thư giãn",
    nameEn = "Deep Midnight",
    descVi = "Xanh đêm sâu • Tím & Hổ phách",
    descEn = "Deep Midnight • Violet & Amber",
    bg = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    elevated = Color(0xFF273549),
    chipBg = Color(0xFF283548),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    accent = Color(0xFF8B5CF6),
    accentSecondary = Color(0xFFF59E0B),
    onAccent = Color.White,
    playerGradientTop = Color(0xFF2B1D54),
    playerGradientMid = Color(0xFF1A233A),
    isLight = false
)

val THEME_HIFI = AppThemePalette(
    id = "hifi",
    nameVi = "Sang trọng & Hi-Fi",
    nameEn = "Audiophile Hi-Fi",
    descVi = "Đen Obsidian • Đỏ Ruby & Vàng Gold",
    descEn = "Obsidian • Ruby Red & Gold",
    bg = Color(0xFF09090B),
    surface = Color(0xFF18181B),
    elevated = Color(0xFF27272A),
    chipBg = Color(0xFF27272A),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFFA1A1AA),
    accent = Color(0xFFFA243C),
    accentSecondary = Color(0xFFEAB308),
    onAccent = Color.White,
    playerGradientTop = Color(0xFF42101A),
    playerGradientMid = Color(0xFF1D1114),
    isLight = false
)

val THEME_LIGHT = AppThemePalette(
    id = "light",
    nameVi = "Tối giản Sáng",
    nameEn = "Minimal Light",
    descVi = "Trắng tinh • Hồng San hô",
    descEn = "Pure White • Coral Pink",
    bg = Color(0xFFFFFFFF),
    surface = Color(0xFFF4F4F5),
    elevated = Color(0xFFE4E4E7),
    chipBg = Color(0xFFE4E4E7),
    textPrimary = Color(0xFF09090B),
    textSecondary = Color(0xFF71717A),
    accent = Color(0xFFFF2D55),
    accentSecondary = Color(0xFFFF2D55),
    onAccent = Color.White,
    playerGradientTop = Color(0xFFFFE4EA),
    playerGradientMid = Color(0xFFF8F8FA),
    isLight = true
)

val ALL_APP_THEMES = listOf(THEME_MODERN, THEME_MIDNIGHT, THEME_HIFI, THEME_LIGHT)

fun paletteFor(themeId: String): AppThemePalette =
    ALL_APP_THEMES.firstOrNull { it.id == themeId } ?: THEME_MIDNIGHT

val LocalAppPalette = staticCompositionLocalOf { THEME_MIDNIGHT }

// Static fallback aliases (Midnight defaults)
val MidnightBg = THEME_MIDNIGHT.bg
val MidnightSurface = THEME_MIDNIGHT.surface
val MidnightElevated = THEME_MIDNIGHT.elevated
val MidnightChipBg = THEME_MIDNIGHT.chipBg
val TextPrimary = THEME_MIDNIGHT.textPrimary
val TextSecondary = THEME_MIDNIGHT.textSecondary
val AccentViolet = THEME_MIDNIGHT.accent
val AccentVioletDark = Color(0xFF5B21B6)
val AccentAmber = THEME_MIDNIGHT.accentSecondary

val SpotifyBlack = MidnightBg
val SpotifySurface = MidnightSurface
val SpotifySurfaceElevated = MidnightElevated
val SpotifyChipBg = MidnightChipBg
val SpotifyGreen = AccentViolet
val SpotifyGreenDark = AccentVioletDark
val SpotifyAvatarBlue = AccentAmber
val SpotifyTextMuted = TextSecondary

@Composable
fun WavePlayTheme(
    themeId: String = "midnight",
    content: @Composable () -> Unit
) {
    val palette = paletteFor(themeId)
    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            onSecondary = Color.White,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.elevated,
            onSurfaceVariant = palette.textSecondary,
            outline = Color(0xFFD4D4D8)
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            onSecondary = Color.Black,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.elevated,
            onSurfaceVariant = palette.textSecondary,
            outline = Color(0xFF334155)
        )
    }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
