package com.clearlens.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.clearlens.app.model.AppThemeMode

@Immutable
data class ClearLensPalette(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val surfaceSoft: Color,
    val border: Color,
    val skyPrimary: Color,
    val skyDeep: Color,
    val skySoft: Color,
    val onSkyPrimary: Color,
    val stageBg: Color,
    val stageBorder: Color,
    val stageAccent: Color,
    val stageHighlight: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val warningBg: Color,
    val warningAccent: Color,
    val warningInk: Color,
    val stopAccent: Color
)

val LightBluePalette = ClearLensPalette(
    isDark = false,
    background = Color(0xFFF4F9FF),      // Crisp Ice White
    card = Color(0xFFFFFFFF),            // Pure White
    surfaceSoft = Color(0xFFEAF4FF),     // Soft Mist Blue
    border = Color(0xFFD0E4F7),          // Airy Sky Border
    skyPrimary = Color(0xFF0EA5E9),      // Crisp Optical Sky Blue
    skyDeep = Color(0xFF0284C7),         // Cerulean Sky
    skySoft = Color(0xFFE0F2FE),         // Light Sky Pill
    onSkyPrimary = Color(0xFFFFFFFF),
    stageBg = Color(0xFF0B1F3A),         // Midnight Sapphire Stage
    stageBorder = Color(0xFF1E3A5F),
    stageAccent = Color(0xFF38BDF8),
    stageHighlight = Color(0xFFBAE6FD),
    inkPrimary = Color(0xFF0F172A),
    inkSecondary = Color(0xFF475569),
    warningBg = Color(0xFFFEF3C7),
    warningAccent = Color(0xFFD97706),
    warningInk = Color(0xFF92400E),
    stopAccent = Color(0xFFDC2626)
)

val DarkSapphirePalette = ClearLensPalette(
    isDark = true,
    background = Color(0xFF081322),      // Deep Sapphire Night
    card = Color(0xFF0F2036),            // Elevated Ocean Navy
    surfaceSoft = Color(0xFF152B47),     // Muted Sapphire Surface
    border = Color(0xFF214068),          // Crisp Sky-Tinted Border
    skyPrimary = Color(0xFF38BDF8),      // Luminous Sky Blue
    skyDeep = Color(0xFF7DD3FC),         // Soft Ice Blue
    skySoft = Color(0xFF103152),         // Deep Sky Pill
    onSkyPrimary = Color(0xFF041525),
    stageBg = Color(0xFF06101E),         // Ultra-Deep Optical Stage
    stageBorder = Color(0xFF1E3A5F),
    stageAccent = Color(0xFF38BDF8),
    stageHighlight = Color(0xFFBAE6FD),
    inkPrimary = Color(0xFFF8FAFC),
    inkSecondary = Color(0xFF94A3B8),
    warningBg = Color(0xFF3B2A12),
    warningAccent = Color(0xFFF59E0B),
    warningInk = Color(0xFFFDE68A),
    stopAccent = Color(0xFFFB7185)
)

val LocalClearLensPalette = staticCompositionLocalOf { LightBluePalette }

private val LightColorScheme = lightColorScheme(
    primary = LightBluePalette.skyPrimary,
    onPrimary = LightBluePalette.onSkyPrimary,
    primaryContainer = LightBluePalette.skySoft,
    onPrimaryContainer = LightBluePalette.skyDeep,
    secondary = LightBluePalette.skyDeep,
    onSecondary = Color.White,
    background = LightBluePalette.background,
    onBackground = LightBluePalette.inkPrimary,
    surface = LightBluePalette.card,
    onSurface = LightBluePalette.inkPrimary,
    surfaceVariant = LightBluePalette.surfaceSoft,
    onSurfaceVariant = LightBluePalette.inkSecondary,
    outline = LightBluePalette.border,
    error = LightBluePalette.stopAccent
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSapphirePalette.skyPrimary,
    onPrimary = DarkSapphirePalette.onSkyPrimary,
    primaryContainer = DarkSapphirePalette.skySoft,
    onPrimaryContainer = DarkSapphirePalette.skyDeep,
    secondary = DarkSapphirePalette.skyDeep,
    onSecondary = DarkSapphirePalette.onSkyPrimary,
    background = DarkSapphirePalette.background,
    onBackground = DarkSapphirePalette.inkPrimary,
    surface = DarkSapphirePalette.card,
    onSurface = DarkSapphirePalette.inkPrimary,
    surfaceVariant = DarkSapphirePalette.surfaceSoft,
    onSurfaceVariant = DarkSapphirePalette.inkSecondary,
    outline = DarkSapphirePalette.border,
    error = DarkSapphirePalette.stopAccent
)

private val ClearLensTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 25.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 15.5.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 17.sp
    )
)

@Composable
fun ClearLensTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (useDark) DarkSapphirePalette else LightBluePalette

    CompositionLocalProvider(LocalClearLensPalette provides palette) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
            typography = ClearLensTypography,
            content = content
        )
    }
}
