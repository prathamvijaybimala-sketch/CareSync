package com.caresync.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.caresync.app.domain.CycleCalculator
import com.caresync.app.domain.CyclePhase
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.ui.components.PhaseBadgePill
import com.caresync.app.ui.components.SoftCareCard
import com.caresync.app.ui.theme.CareColors
import com.caresync.app.ui.theme.CareSpacing
import com.caresync.app.ui.theme.accentColor
import com.caresync.app.ui.theme.softTintColor
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    profile: PartnerProfile,
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onChangeMonth: (Long) -> Unit,
    onJumpToToday: () -> Unit,
    onLogPeriodStartOnDate: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy") }
    val selectedDateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy") }
    val selectedSnapshot = remember(profile, selectedDate) {
        CycleCalculator.snapshotForDate(profile, selectedDate)
    }

    val firstOfMonth = displayedMonth.atDay(1)
    val leadingBlanks = (firstOfMonth.dayOfWeek.value % 7) // Sunday = 0
    val daysInMonth = displayedMonth.lengthOfMonth()
    val totalCells = ((leadingBlanks + daysInMonth + 6) / 7) * 7

    val importantDatesInMonth = remember(profile.importantDates, displayedMonth) {
        profile.importantDates.filter { it.month == displayedMonth.monthValue }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CareColors.Canvas),
        contentPadding = PaddingValues(
            start = CareSpacing.dp16,
            end = CareSpacing.dp16,
            top = CareSpacing.dp16,
            bottom = CareSpacing.dp32
        ),
        verticalArrangement = Arrangement.spacedBy(CareSpacing.dp16)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Planning Forecast",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Tap any day to plan trips, dates, or comfort ahead.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                TextButton(onClick = onJumpToToday) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelMedium,
                        color = CareColors.BrandRose
                    )
                }
            }
        }

        item {
            SoftCareCard(padding = CareSpacing.dp16) {
                // Month navigation header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onChangeMonth(-1) }) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Previous Month",
                            tint = CareColors.InkPrimary
                        )
                    }
                    Text(
                        text = displayedMonth.format(monthFormatter),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = { onChangeMonth(1) }) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Next Month",
                            tint = CareColors.InkPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp8))

                // Weekday headers
                val weekdays = listOf("S", "M", "T", "W", "T", "F", "S")
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdays.forEach { day ->
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp8))

                // Calendar Grid
                val rows = totalCells / 7
                Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp4)) {
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp4)
                        ) {
                            for (col in 0 until 7) {
                                val index = row * 7 + col
                                val dayNum = index - leadingBlanks + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val cellDate = displayedMonth.atDay(dayNum)
                                    val snap = CycleCalculator.snapshotForDate(profile, cellDate)
                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == today
                                    val isLoggedStart = CycleCalculator.isLoggedPeriodStart(profile, cellDate)
                                    val hasImportantDate = importantDatesInMonth.any { it.day == dayNum }

                                    val cellTint = when {
                                        snap.phase == CyclePhase.MENSTRUAL -> CareColors.BrandRoseSoft
                                        profile.showFertileWindow && snap.phase == CyclePhase.OVULATION -> CareColors.OvulationAmberSoft
                                        snap.isPmsWindow -> CareColors.LutealLavenderSoft
                                        else -> Color.Transparent
                                    }

                                    val dotColor = when {
                                        hasImportantDate -> CareColors.InkPrimary
                                        snap.phase == CyclePhase.MENSTRUAL -> CareColors.BrandRose
                                        profile.showFertileWindow && snap.isFertileWindow -> CareColors.OvulationAmber
                                        snap.isPmsWindow -> CareColors.LutealLavender
                                        snap.phase == CyclePhase.FOLLICULAR -> CareColors.FollicularSage.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) snap.phase.accentColor() else cellTint
                                            )
                                            .border(
                                                width = when {
                                                    isSelected -> 0.dp
                                                    isLoggedStart -> 1.5.dp
                                                    isToday -> 1.5.dp
                                                    else -> 0.dp
                                                },
                                                color = when {
                                                    isLoggedStart -> CareColors.BrandRose
                                                    isToday -> CareColors.InkPrimary
                                                    else -> Color.Transparent
                                                },
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { onSelectDate(cellDate) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) Color.White else CareColors.InkPrimary
                                            )
                                            if (dotColor != Color.Transparent) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) Color.White else dotColor
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                // Compact Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendDot(
                        color = CareColors.BrandRose,
                        label = if (profile.discreetMode) "Rest" else "Period"
                    )
                    LegendDot(
                        color = CareColors.FollicularSage,
                        label = "Rising"
                    )
                    if (profile.showFertileWindow) {
                        LegendDot(
                            color = CareColors.OvulationAmber,
                            label = if (profile.discreetMode) "Peak" else "Fertile"
                        )
                    }
                    LegendDot(
                        color = CareColors.LutealLavender,
                        label = if (profile.discreetMode) "Care" else "PMS"
                    )
                }
            }
        }

        // Selected Date Detailed Forecast Card
        item {
            val accent = selectedSnapshot.phase.accentColor()
            SoftCareCard(
                accentColor = accent,
                padding = CareSpacing.dp24
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedDate.format(selectedDateFormatter),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp4))
                        Text(
                            text = "Cycle Day ${selectedSnapshot.cycleDay} of ${selectedSnapshot.effectiveCycleLength}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    PhaseBadgePill(
                        phase = selectedSnapshot.phase,
                        discreetMode = profile.discreetMode
                    )
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                Text(
                    text = "Date Night Rating: ${selectedSnapshot.dateNightScore}/5",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                Text(
                    text = selectedSnapshot.dateNightVerdict,
                    style = MaterialTheme.typography.bodyLarge
                )

                val dayMilestones = profile.importantDates.filter {
                    it.month == selectedDate.monthValue && it.day == selectedDate.dayOfMonth
                }
                if (dayMilestones.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(CareSpacing.dp12))
                    dayMilestones.forEach { milestone ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CareColors.LutealLavenderSoft,
                            border = BorderStroke(1.dp, CareColors.LutealLavender.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Special Day: ${milestone.title} (${milestone.category})",
                                style = MaterialTheme.typography.labelMedium,
                                color = CareColors.LutealLavender,
                                modifier = Modifier.padding(CareSpacing.dp12)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                Button(
                    onClick = { onLogPeriodStartOnDate(selectedDate) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CareColors.BrandRoseSoft,
                        contentColor = CareColors.BrandRose
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(CareSpacing.dp8))
                    Text(
                        text = if (profile.discreetMode) {
                            "Set ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))} as Day 1"
                        } else {
                            "Log Period Started on ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))}"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(CareSpacing.dp4))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
