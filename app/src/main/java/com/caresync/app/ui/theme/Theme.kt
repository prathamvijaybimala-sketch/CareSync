package com.caresync.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.caresync.app.domain.CyclePhase

/**
 * 60/30/10 Warm Wellness Palette
 * - 60%: Neutral warm ivory / deep warm charcoal canvas
 * - 30%: Ink text + crisp cards with opacity hierarchy
 * - 10%: Phase-adaptive accent color + 5-8% tinted highlights
 */
data class PhasePalette(
    val accent: Color,
    val softTint: Color,
    val ringTrack: Color,
    val onAccent: Color = Color.White
)

object CareSyncColors {
    val LightCanvas = Color(0xFFFAF7F2)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceSubtle = Color(0xFFF3EEE7)
    val LightInk = Color(0xFF1F1A24)

    val DarkCanvas = Color(0xFF141217)
    val DarkSurface = Color(0xFF1F1C24)
    val DarkSurfaceSubtle = Color(0xFF2A2631)
    val DarkInk = Color(0xFFF6F2EC)

    val MenstrualAccent = Color(0xFFD45B63)
    val FollicularAccent = Color(0xFF2D9B73)
    val OvulationAccent = Color(0xFFD9822B)
    val LutealAccent = Color(0xFF7D5EC0)

    fun paletteFor(phase: CyclePhase, darkTheme: Boolean): PhasePalette {
        val accent = when (phase) {
            CyclePhase.MENSTRUAL -> MenstrualAccent
            CyclePhase.FOLLICULAR -> FollicularAccent
            CyclePhase.OVULATION -> OvulationAccent
            CyclePhase.LUTEAL -> LutealAccent
        }
        return PhasePalette(
            accent = accent,
            softTint = accent.copy(alpha = if (darkTheme) 0.16f else 0.08f),
            ringTrack = if (darkTheme) Color(0xFF312C38) else Color(0xFFEBE4DC)
        )
    }
}

val LocalPhasePalette = staticCompositionLocalOf {
    CareSyncColors.paletteFor(CyclePhase.FOLLICULAR, darkTheme = false)
}

@Composable
fun CareSyncTheme(
    activePhase: CyclePhase = CyclePhase.FOLLICULAR,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val phasePalette = CareSyncColors.paletteFor(activePhase, darkTheme)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = phasePalette.accent,
            onPrimary = Color.White,
            secondary = phasePalette.accent.copy(alpha = 0.85f),
            background = CareSyncColors.DarkCanvas,
            onBackground = CareSyncColors.DarkInk,
            surface = CareSyncColors.DarkSurface,
            onSurface = CareSyncColors.DarkInk,
            surfaceVariant = CareSyncColors.DarkSurfaceSubtle,
            onSurfaceVariant = CareSyncColors.DarkInk.copy(alpha = 0.72f),
            outline = CareSyncColors.DarkInk.copy(alpha = 0.14f)
        )
    } else {
        lightColorScheme(
            primary = phasePalette.accent,
            onPrimary = Color.White,
            secondary = phasePalette.accent.copy(alpha = 0.85f),
            background = CareSyncColors.LightCanvas,
            onBackground = CareSyncColors.LightInk,
            surface = CareSyncColors.LightSurface,
            onSurface = CareSyncColors.LightInk,
            surfaceVariant = CareSyncColors.LightSurfaceSubtle,
            onSurfaceVariant = CareSyncColors.LightInk.copy(alpha = 0.70f),
            outline = CareSyncColors.LightInk.copy(alpha = 0.10f)
        )
    }

    CompositionLocalProvider(LocalPhasePalette provides phasePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
