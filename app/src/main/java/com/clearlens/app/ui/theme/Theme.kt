package com.clearlens.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ClearLens v2.0 "Warm Ivory & Optical Emerald Studio" Palette
val LinenBackground = Color(0xFFF6F3EC)
val IvoryCard = Color(0xFFFFFFFF)
val SandSurface = Color(0xFFEDE7DA)
val SandBorder = Color(0xFFDED5C3)
val EmeraldPrimary = Color(0xFF0F6E5C)
val EmeraldSoft = Color(0xFFE0F2EC)
val EmeraldDeep = Color(0xFF0A4B3E)
val AmberGold = Color(0xFFD97706)
val AmberSoft = Color(0xFFFEF3C7)
val TerracottaStop = Color(0xFFC2412D)
val EspressoStage = Color(0xFF1A2120)
val StageBorder = Color(0xFF2E3B39)
val StageGold = Color(0xFFF5B942)
val StageMint = Color(0xFF52D1A6)
val InkPrimary = Color(0xFF171F1E)
val InkSecondary = Color(0xFF5A6662)

private val ClearLensLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = AmberGold,
    onSecondary = Color.White,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = Color(0xFF78350F),
    background = LinenBackground,
    onBackground = InkPrimary,
    surface = IvoryCard,
    onSurface = InkPrimary,
    surfaceVariant = SandSurface,
    onSurfaceVariant = InkSecondary,
    outline = SandBorder,
    error = TerracottaStop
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
fun ClearLensTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClearLensLightColorScheme,
        typography = ClearLensTypography,
        content = content
    )
}
