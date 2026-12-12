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
    val nameZh: String,
    val descVi: String,
    val descEn: String,
    val descZh: String,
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

// 1. Modern Vibrant (Spotify / Tidal)
val THEME_MODERN = AppThemePalette(
    id = "modern",
    nameVi = "Hiện đại & Sôi động",
    nameEn = "Modern Vibrant",
    nameZh = "现代活力",
    descVi = "Đen than • Xanh lá Neon",
    descEn = "Neutral Black • Neon Green",
    descZh = "炭黑 • 霓虹绿",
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

// 2. Deep Midnight (Chill / Lo-fi / Podcast)
val THEME_MIDNIGHT = AppThemePalette(
    id = "midnight",
    nameVi = "Đêm & Thư giãn",
    nameEn = "Deep Midnight",
    nameZh = "深邃午夜",
    descVi = "Xanh đêm sâu • Tím & Hổ phách",
    descEn = "Deep Midnight • Violet & Amber",
    descZh = "深邃午夜蓝 • 紫罗兰与琥珀",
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

// 3. Audiophile Hi-Fi (Apple Music Dark)
val THEME_HIFI = AppThemePalette(
    id = "hifi",
    nameVi = "Sang trọng & Hi-Fi",
    nameEn = "Audiophile Hi-Fi",
    nameZh = "尊享 Hi-Fi",
    descVi = "Đen Obsidian • Đỏ Ruby & Vàng Gold",
    descEn = "Obsidian • Ruby Red & Gold",
    descZh = "曜石黑 • 宝石红与鎏金",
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

// 4. Minimal Light (Apple Music Light)
val THEME_LIGHT = AppThemePalette(
    id = "light",
    nameVi = "Tối giản Sáng",
    nameEn = "Minimal Light",
    nameZh = "极简浅色",
    descVi = "Trắng tinh • Hồng San hô",
    descEn = "Pure White • Coral Pink",
    descZh = "纯净白 • 珊瑚粉",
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

// 5. Retro Vinyl / Analog
val THEME_RETRO = AppThemePalette(
    id = "retro",
    nameVi = "Hoài cổ & Ấm áp",
    nameEn = "Retro Vinyl",
    nameZh = "复古黑胶",
    descVi = "Nâu than trầm • Cam cháy & Đồng cổ",
    descEn = "Warm Charcoal • Retro Orange",
    descZh = "暖炭棕 • 复古焦糖橙",
    bg = Color(0xFF1C1917),
    surface = Color(0xFF292524),
    elevated = Color(0xFF36312E),
    chipBg = Color(0xFF3A3431),
    textPrimary = Color(0xFFF5F5F4),
    textSecondary = Color(0xFFA8A29E),
    accent = Color(0xFFEA580C),
    accentSecondary = Color(0xFFD97706),
    onAccent = Color.White,
    playerGradientTop = Color(0xFF4A210A),
    playerGradientMid = Color(0xFF2C1E18),
    isLight = false
)

// 6. Cyberpunk / Synthwave
val THEME_CYBERPUNK = AppThemePalette(
    id = "cyberpunk",
    nameVi = "Tương lai & Điện tử",
    nameEn = "Cyberpunk Neon",
    nameZh = "赛博朋克",
    descVi = "Tím vũ trụ • Hồng Neon & Xanh điện quang",
    descEn = "Cosmic Purple • Neon Pink & Cyan",
    descZh = "宇宙深紫 • 霓虹粉与电光青",
    bg = Color(0xFF0D0221),
    surface = Color(0xFF190B36),
    elevated = Color(0xFF26124D),
    chipBg = Color(0xFF2B1556),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFC084FC),
    accent = Color(0xFFFF007F),
    accentSecondary = Color(0xFF00F0FF),
    onAccent = Color.White,
    playerGradientTop = Color(0xFF420636),
    playerGradientMid = Color(0xFF1B093B),
    isLight = false
)

// 7. Nature & Healing (Organic / Ambient)
val THEME_NATURE = AppThemePalette(
    id = "nature",
    nameVi = "Thiên nhiên & Chữa lành",
    nameEn = "Organic Forest",
    nameZh = "自然疗愈",
    descVi = "Xanh rừng đêm • Ngọc lục bảo & Vàng nắng",
    descEn = "Forest Night • Emerald & Sun Gold",
    descZh = "夜林绿 • 祖母绿与暖阳金",
    bg = Color(0xFF0C1814),
    surface = Color(0xFF152620),
    elevated = Color(0xFF1F362E),
    chipBg = Color(0xFF1E352D),
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFF6EE7B7),
    accent = Color(0xFF10B981),
    accentSecondary = Color(0xFFFBBF24),
    onAccent = Color.Black,
    playerGradientTop = Color(0xFF0D3B2B),
    playerGradientMid = Color(0xFF11261E),
    isLight = false
)

// 8. Wabi-Sabi Paper Light
val THEME_WABISABI = AppThemePalette(
    id = "wabisabi",
    nameVi = "Tối giản Kiểu Nhật",
    nameEn = "Wabi-Sabi Paper",
    nameZh = "日式侘寂",
    descVi = "Giấy kem ấm • Đỏ đất nung Terracotta",
    descEn = "Warm Paper • Terracotta Red",
    descZh = "暖纸米色 • 陶土红",
    bg = Color(0xFFF4F1EA),
    surface = Color(0xFFE8E3D9),
    elevated = Color(0xFFDDD6C9),
    chipBg = Color(0xFFDFD8CB),
    textPrimary = Color(0xFF1F1E1C),
    textSecondary = Color(0xFF6E6A63),
    accent = Color(0xFFC2410C),
    accentSecondary = Color(0xFFB45309),
    onAccent = Color.White,
    playerGradientTop = Color(0xFFEAD7C8),
    playerGradientMid = Color(0xFFEFEAE0),
    isLight = true
)

// 9. Monochrome OLED
val THEME_OLED = AppThemePalette(
    id = "oled",
    nameVi = "Tương phản Cao OLED",
    nameEn = "Monochrome OLED",
    nameZh = "极致黑 OLED",
    descVi = "Đen tuyền OLED • Đỏ tín hiệu & Acid",
    descEn = "Pure OLED Black • Signal Red & Acid",
    descZh = "极致纯黑 • 信号红与荧光绿",
    bg = Color(0xFF000000),
    surface = Color(0xFF141414),
    elevated = Color(0xFF1F1F1F),
    chipBg = Color(0xFF262626),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF8E8E93),
    accent = Color(0xFFFF3B30),
    accentSecondary = Color(0xFFCCFF00),
    onAccent = Color.White,
    playerGradientTop = Color(0xFF2B0A08),
    playerGradientMid = Color(0xFF121212),
    isLight = false
)

val ALL_APP_THEMES = listOf(
    THEME_MODERN,
    THEME_MIDNIGHT,
    THEME_HIFI,
    THEME_LIGHT,
    THEME_RETRO,
    THEME_CYBERPUNK,
    THEME_NATURE,
    THEME_WABISABI,
    THEME_OLED
)

fun paletteFor(themeId: String): AppThemePalette =
    ALL_APP_THEMES.firstOrNull { it.id == themeId } ?: THEME_MIDNIGHT

val LocalAppPalette = staticCompositionLocalOf { THEME_MIDNIGHT }

// Static fallback aliases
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
            outline = Color(0xFFCCC6BA)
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
