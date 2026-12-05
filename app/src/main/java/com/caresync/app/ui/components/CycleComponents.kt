package com.caresync.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.caresync.app.domain.CyclePhase
import com.caresync.app.domain.CycleSnapshot
import com.caresync.app.ui.CelebrationMessage
import com.caresync.app.ui.theme.CareColors
import com.caresync.app.ui.theme.CareSpacing
import com.caresync.app.ui.theme.MetricNumberStyle
import com.caresync.app.ui.theme.accentColor
import com.caresync.app.ui.theme.softTintColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Elevated rounded card with soft background-tinted shadow and subtle 5% accent border.
 */
@Composable
fun SoftCareCard(
    modifier: Modifier = Modifier,
    accentColor: Color = CareColors.BrandRose,
    containerColor: Color = CareColors.Surface,
    padding: Dp = CareSpacing.dp24,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val baseModifier = modifier
        .fillMaxWidth()
        .shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = accentColor.copy(alpha = 0.14f),
            spotColor = accentColor.copy(alpha = 0.18f)
        )
        .clip(shape)
        .background(containerColor)
        .border(
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.08f)),
            shape = shape
        )
        .let { mod ->
            if (onClick != null) mod.clickable(onClick = onClick) else mod
        }

    Column(
        modifier = baseModifier.padding(padding),
        content = content
    )
}

/**
 * Hero Cycle Halo Ring visualizing all 4 phases around a 360-degree cycle,
 * with a soft ambient glow and animated active position marker.
 */
@Composable
fun CycleHaloRing(
    snapshot: CycleSnapshot,
    discreetMode: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = snapshot.phase.accentColor()
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.cycleProgress,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "cycle_ring_progress"
    )

    val cycleLen = snapshot.effectiveCycleLength.toFloat().coerceAtLeast(21f)
    val periodSweep = (snapshot.periodDuration / cycleLen) * 360f
    val ovulCenterDay = (snapshot.effectiveCycleLength - 14).coerceIn(snapshot.periodDuration + 2, snapshot.effectiveCycleLength - 6)
    val follicularSweep = (((ovulCenterDay - 2) - snapshot.periodDuration).coerceAtLeast(1) / cycleLen) * 360f
    val ovulationSweep = (3f / cycleLen) * 360f
    val lutealSweep = (360f - periodSweep - follicularSweep - ovulationSweep).coerceAtLeast(20f)

    Box(
        modifier = modifier.size(216.dp),
        contentAlignment = Alignment.Center
    ) {
        // Soft radial ambient glow matched to the current phase color
        Box(
            modifier = Modifier
                .size(196.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.16f),
                            accent.copy(alpha = 0.04f),
                            Color.Transparent
                        )
                    )
                )
        )

        Canvas(modifier = Modifier.size(196.dp)) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val gapDeg = 5f

            fun drawPhaseSegment(startDeg: Float, sweepDeg: Float, color: Color) {
                val cleanSweep = (sweepDeg - gapDeg).coerceAtLeast(4f)
                drawArc(
                    color = color.copy(alpha = 0.22f),
                    startAngle = startDeg,
                    sweepAngle = cleanSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            var cursor = -90f
            drawPhaseSegment(cursor, periodSweep, CareColors.BrandRose)
            cursor += periodSweep
            drawPhaseSegment(cursor, follicularSweep, CareColors.FollicularSage)
            cursor += follicularSweep
            drawPhaseSegment(cursor, ovulationSweep, CareColors.OvulationAmber)
            cursor += ovulationSweep
            drawPhaseSegment(cursor, lutealSweep, CareColors.LutealLavender)

            // Active progress sweep
            val progressSweep = (animatedProgress * 360f).coerceIn(6f, 358f)
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = progressSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Glowing indicator dot at current day angle
            val angleRad = (-90f + progressSweep) * (PI / 180.0)
            val radius = arcSize.width / 2f
            val cx = center.x + (radius * cos(angleRad)).toFloat()
            val cy = center.y + (radius * sin(angleRad)).toFloat()

            drawCircle(
                color = Color.White,
                radius = 9.dp.toPx(),
                center = Offset(cx, cy)
            )
            drawCircle(
                color = accent,
                radius = 5.5.dp.toPx(),
                center = Offset(cx, cy)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = CareSpacing.dp16)
        ) {
            Text(
                text = "DAY ${snapshot.cycleDay}",
                style = MetricNumberStyle,
                color = CareColors.InkPrimary
            )
            Spacer(modifier = Modifier.height(CareSpacing.dp4))
            PhaseBadgePill(phase = snapshot.phase, discreetMode = discreetMode)
            Spacer(modifier = Modifier.height(CareSpacing.dp8))
            Text(
                text = "of ${snapshot.effectiveCycleLength}-day cycle",
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PhaseBadgePill(
    phase: CyclePhase,
    discreetMode: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = phase.accentColor()
    Surface(
        modifier = modifier,
        color = phase.softTintColor(),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CareSpacing.dp12, vertical = CareSpacing.dp4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(CareSpacing.dp8))
            Text(
                text = phase.title(discreetMode),
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
    }
}

/**
 * Primary CTA sized generously (>= 52dp height) for thumb-zone ergonomics.
 */
@Composable
fun ThumbZonePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CareColors.BrandRose,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = containerColor.copy(alpha = 0.25f),
                spotColor = containerColor.copy(alpha = 0.3f)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
            disabledContainerColor = CareColors.OutlineSoft,
            disabledContentColor = CareColors.InkSecondary
        ),
        contentPadding = PaddingValues(horizontal = CareSpacing.dp24)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) Color.White else CareColors.InkSecondary
        )
    }
}

@Composable
fun CelebrationToastBanner(
    message: CelebrationMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CareSpacing.dp16, vertical = CareSpacing.dp8)
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = CareColors.InkPrimary.copy(alpha = 0.14f),
                        spotColor = CareColors.InkPrimary.copy(alpha = 0.2f)
                    ),
                shape = RoundedCornerShape(20.dp),
                color = CareColors.InkPrimary
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = CareSpacing.dp16,
                        vertical = CareSpacing.dp12
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CareColors.BrandRose.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = CareColors.OvulationAmberSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(CareSpacing.dp12))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = message.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = message.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = CareColors.BrandRose,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = CareSpacing.dp12, vertical = CareSpacing.dp8)
            )
        }
    }
}
