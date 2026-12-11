package com.clearlens.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val OpticalBg = Color(0xFF070E18)
val OpticalSurface = Color(0xFF0F1B2D)
val OpticalSurfaceElevated = Color(0xFF16263E)
val OpticalBorder = Color(0xFF243B5A)
val OpticalCyan = Color(0xFF38BDF8)
val OpticalTeal = Color(0xFF2DD4BF)
val OpticalAmber = Color(0xFFF59E0B)
val OpticalCoral = Color(0xFFFB7185)
val OpticalTextPrimary = Color(0xFFF8FAFC)
val OpticalTextSecondary = Color(0xFF94A3B8)

private val ClearLensDarkColorScheme = darkColorScheme(
    primary = OpticalCyan,
    onPrimary = Color(0xFF04131E),
    primaryContainer = Color(0xFF0C3654),
    onPrimaryContainer = Color(0xFFD8F3FF),
    secondary = OpticalTeal,
    onSecondary = Color(0xFF031F1B),
    secondaryContainer = Color(0xFF0D3D38),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = OpticalAmber,
    background = OpticalBg,
    onBackground = OpticalTextPrimary,
    surface = OpticalSurface,
    onSurface = OpticalTextPrimary,
    surfaceVariant = OpticalSurfaceElevated,
    onSurfaceVariant = OpticalTextSecondary,
    outline = OpticalBorder,
    error = OpticalCoral
)

private val ClearLensTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun ClearLensTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClearLensDarkColorScheme,
        typography = ClearLensTypography,
        content = content
    )
}
