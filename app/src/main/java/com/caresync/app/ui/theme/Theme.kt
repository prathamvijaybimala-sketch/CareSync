package com.caresync.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caresync.app.domain.CyclePhase

/**
 * 60 / 30 / 10 Color System
 * - 60% Neutral warm canvas & elevated cards
 * - 30% Deep espresso-charcoal ink with opacity hierarchy (100% / 80% / 65%)
 * - 10% Intentional phase-specific accents
 */
object CareColors {
    val Canvas = Color(0xFFFAF6F2)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF3ECE6)
    val OutlineSoft = Color(0xFFE7DDD6)

    val InkPrimary = Color(0xFF1F1A1C)
    val InkBody = Color(0xCC1F1A1C)       // 80% opacity
    val InkSecondary = Color(0xA61F1A1C)  // 65% opacity

    val BrandRose = Color(0xFFD65A62)
    val BrandRoseSoft = Color(0xFFFCEEEF)

    val FollicularSage = Color(0xFF2F8F6B)
    val FollicularSageSoft = Color(0xFFE9F6F0)

    val OvulationAmber = Color(0xFFD4882A)
    val OvulationAmberSoft = Color(0xFFFDF4E7)

    val LutealLavender = Color(0xFF7A5CC7)
    val LutealLavenderSoft = Color(0xFFF2EEFA)

    val WarningCoral = Color(0xFFC84B4B)
    val SuccessGreen = Color(0xFF2E855A)
    val SuccessGreenSoft = Color(0xFFE8F6EE)
}

/**
 * Strict 8-point grid spacing tokens (4dp micro-step allowed by rule)
 */
object CareSpacing {
    val dp4 = 4.dp
    val dp8 = 8.dp
    val dp12 = 12.dp
    val dp16 = 16.dp
    val dp24 = 24.dp
    val dp32 = 32.dp
}

fun CyclePhase.accentColor(): Color = when (this) {
    CyclePhase.MENSTRUAL -> CareColors.BrandRose
    CyclePhase.FOLLICULAR -> CareColors.FollicularSage
    CyclePhase.OVULATION -> CareColors.OvulationAmber
    CyclePhase.LUTEAL -> CareColors.LutealLavender
}

fun CyclePhase.softTintColor(): Color = when (this) {
    CyclePhase.MENSTRUAL -> CareColors.BrandRoseSoft
    CyclePhase.FOLLICULAR -> CareColors.FollicularSageSoft
    CyclePhase.OVULATION -> CareColors.OvulationAmberSoft
    CyclePhase.LUTEAL -> CareColors.LutealLavenderSoft
}

private val CareLightColorScheme = lightColorScheme(
    primary = CareColors.BrandRose,
    onPrimary = Color.White,
    primaryContainer = CareColors.BrandRoseSoft,
    onPrimaryContainer = CareColors.InkPrimary,
    secondary = CareColors.LutealLavender,
    onSecondary = Color.White,
    secondaryContainer = CareColors.LutealLavenderSoft,
    onSecondaryContainer = CareColors.InkPrimary,
    tertiary = CareColors.FollicularSage,
    onTertiary = Color.White,
    background = CareColors.Canvas,
    onBackground = CareColors.InkPrimary,
    surface = CareColors.Surface,
    onSurface = CareColors.InkPrimary,
    surfaceVariant = CareColors.SurfaceMuted,
    onSurfaceVariant = CareColors.InkSecondary,
    outline = CareColors.OutlineSoft,
    error = CareColors.WarningCoral,
    onError = Color.White
)

/**
 * Disciplined typography scale:
 * - Single sans-serif family (+ monospace for large numeric metrics)
 * - Strictly 4 sizes (28sp, 20sp, 15sp, 12sp) and 2 weights (SemiBold, Normal)
 */
val CareTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = CareColors.InkPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = CareColors.InkPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = CareColors.InkPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = CareColors.InkBody
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = CareColors.InkSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = CareColors.InkSecondary
    )
)

val MetricNumberStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
    fontSize = 28.sp,
    lineHeight = 32.sp,
    color = CareColors.InkPrimary
)

val MetricCompactStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 24.sp,
    color = CareColors.InkPrimary
)

@Composable
fun CareSyncTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CareLightColorScheme,
        typography = CareTypography,
        content = content
    )
}
