package com.caresync.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.caresync.app.domain.CyclePhase
import com.caresync.app.domain.CycleSnapshot
import com.caresync.app.ui.theme.CareSyncColors
import com.caresync.app.ui.theme.CareSyncType
import com.caresync.app.ui.theme.LocalPhasePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PhaseRingCanvas(
    snapshot: CycleSnapshot,
    discreetMode: Boolean,
    modifier: Modifier = Modifier,
    ringSize: Dp = 228.dp
) {
    val palette = LocalPhasePalette.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.cycleProgress.coerceIn(0.03f, 1f),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "cycleRingProgress"
    )

    val cycleLen = snapshot.effectiveCycleLength.coerceAtLeast(21)
    val periodLen = snapshot.periodDuration.coerceIn(2, 10)
    val ovulationDay = (cycleLen - 14).coerceIn(periodLen + 2, cycleLen - 6)

    val menstrualSweep = (periodLen.toFloat() / cycleLen) * 360f
    val follicularSweep = (((ovulationDay - 2) - periodLen).coerceAtLeast(1).toFloat() / cycleLen) * 360f
    val ovulationSweep = (3f / cycleLen) * 360f
    val lutealSweep = (360f - menstrualSweep - follicularSweep - ovulationSweep).coerceAtLeast(10f)

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 18.dp.toPx()
            val inset = strokePx / 2f + 12.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = arcSize.width / 2f

            // Subtle glow behind center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.15f
                ),
                radius = radius * 1.15f,
                center = center
            )

            // Base track
            drawArc(
                color = palette.ringTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Subtle phase guide arcs
            var cursorAngle = -90f
            val segments = listOf(
                CareSyncColors.MenstrualAccent to menstrualSweep,
                CareSyncColors.FollicularAccent to follicularSweep,
                CareSyncColors.OvulationAccent to ovulationSweep,
                CareSyncColors.LutealAccent to lutealSweep
            )
            segments.forEach { (color, sweep) ->
                drawArc(
                    color = color.copy(alpha = 0.22f),
                    startAngle = cursorAngle + 2f,
                    sweepAngle = (sweep - 4f).coerceAtLeast(2f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                cursorAngle += sweep
            }

            // Active progress sweep
            val sweepAngle = animatedProgress * 360f
            drawArc(
                color = palette.accent,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Moving indicator knob at current cycle day
            val angleRad = ((-90f + sweepAngle) * PI / 180.0)
            val knobCenter = Offset(
                x = center.x + (radius * cos(angleRad)).toFloat(),
                y = center.y + (radius * sin(angleRad)).toFloat()
            )
            drawCircle(
                color = surfaceColor,
                radius = 11.dp.toPx(),
                center = knobCenter
            )
            drawCircle(
                color = palette.accent,
                radius = 6.dp.toPx(),
                center = knobCenter
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = snapshot.phase.title(discreetMode).uppercase(),
                style = CareSyncType.CaptionBold,
                color = palette.accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Day ${snapshot.cycleDay}",
                style = CareSyncType.HeroMetric,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (snapshot.phase == CyclePhase.MENSTRUAL && !discreetMode) {
                    "of ${snapshot.periodDuration}-day period"
                } else {
                    "of ${snapshot.effectiveCycleLength}-day cycle"
                },
                style = CareSyncType.Caption,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
            )
        }
    }
}
