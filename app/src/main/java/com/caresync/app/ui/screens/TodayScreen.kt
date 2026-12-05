package com.caresync.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.caresync.app.domain.CycleCalculator
import com.caresync.app.domain.CycleSnapshot
import com.caresync.app.domain.PartnerContentLibrary
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.domain.PlayRating
import com.caresync.app.ui.components.CycleHaloRing
import com.caresync.app.ui.components.SectionHeader
import com.caresync.app.ui.components.SoftCareCard
import com.caresync.app.ui.theme.CareColors
import com.caresync.app.ui.theme.CareSpacing
import com.caresync.app.ui.theme.MetricCompactStyle
import com.caresync.app.ui.theme.accentColor
import com.caresync.app.ui.theme.softTintColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    profile: PartnerProfile,
    snapshot: CycleSnapshot,
    onLogPeriodToday: () -> Unit,
    onTogglePlayCompleted: (String) -> Unit,
    onRatePlay: (String, PlayRating) -> Unit,
    onToggleDiscreet: () -> Unit,
    onAddCheckIn: (String, String) -> Unit,
    onOpenPlaybook: () -> Unit,
    onOpenVault: () -> Unit,
    onCopiedScript: (String) -> Unit
) {
    val today = LocalDate.now()
    val clipboard = LocalClipboardManager.current
    val accent = snapshot.phase.accentColor()
    val streak = remember(profile.completedPlayDates) {
        CycleCalculator.computeSupportStreak(profile.completedPlayDates, today)
    }
    val featuredPlay = remember(snapshot.phase, profile.playRatings) {
        PartnerContentLibrary.featuredPlayForDate(snapshot.phase, today, profile.playRatings)
    }
    val isFeaturedDone = featuredPlay.id in profile.completedPlayIdsToday
    val currentRating = profile.playRatings[featuredPlay.id] ?: PlayRating.NONE

    val nextImportantDate = remember(profile.importantDates) {
        profile.importantDates
            .map { it to CycleCalculator.daysUntilImportantDate(it, today) }
            .minByOrNull { it.second }
    }

    var showPeriodConfirm by remember { mutableStateOf(false) }
    var showCheckInDialog by remember { mutableStateOf(false) }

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
        // Top Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = today.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "For ${profile.partnerName}",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                ) {
                    // Support streak pill
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (streak > 0) CareColors.OvulationAmberSoft else CareColors.SurfaceMuted
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = CareSpacing.dp12, vertical = CareSpacing.dp8),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Support Streak",
                                tint = if (streak > 0) CareColors.OvulationAmber else CareColors.InkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(CareSpacing.dp4))
                            Text(
                                text = "${streak}d",
                                style = MaterialTheme.typography.labelMedium,
                                color = CareColors.InkPrimary
                            )
                        }
                    }

                    // Discreet mode quick toggle
                    Surface(
                        shape = CircleShape,
                        color = if (profile.discreetMode) CareColors.InkPrimary else CareColors.Surface,
                        border = BorderStroke(1.dp, CareColors.OutlineSoft)
                    ) {
                        IconButton(
                            onClick = onToggleDiscreet,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (profile.discreetMode) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = "Toggle Discreet Mode",
                                tint = if (profile.discreetMode) Color.White else CareColors.InkPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Cycle Ring Card
        item {
            SoftCareCard(
                accentColor = accent,
                padding = CareSpacing.dp24
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CycleHaloRing(
                        snapshot = snapshot,
                        discreetMode = profile.discreetMode
                    )
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                // Heads-up callout if PMS window is active
                if (snapshot.isPmsWindow) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CareColors.LutealLavenderSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (profile.discreetMode) {
                                "Heads up: Low-battery week is active — lead with extra warmth & patience."
                            } else {
                                "PMS window active — lead with reassurance, warmth, and her Comfort Kit."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = CareColors.LutealLavender,
                            modifier = Modifier.padding(CareSpacing.dp12)
                        )
                    }
                    Spacer(modifier = Modifier.height(CareSpacing.dp16))
                }

                // 3-metric quick readout (values emphasized over labels)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                ) {
                    MetricTile(
                        value = "${snapshot.daysUntilNextPeriod}d",
                        label = if (profile.discreetMode) "Next Rest" else "Next Period",
                        tint = CareColors.BrandRoseSoft,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = if (snapshot.daysUntilPms == 0) "Now" else "${snapshot.daysUntilPms}d",
                        label = if (profile.discreetMode) "Extra Care" else "Until PMS",
                        tint = CareColors.LutealLavenderSoft,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        value = "${snapshot.dateNightScore}/5",
                        label = "Date Vibe",
                        tint = CareColors.OvulationAmberSoft,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                Text(
                    text = snapshot.phase.supportHeadline,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                Text(
                    text = "${snapshot.phase.energyLabel} · ${snapshot.phase.moodForecast}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                // Quick Sync & Check-in actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                ) {
                    OutlinedButton(
                        onClick = { showPeriodConfirm = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(CareSpacing.dp8))
                        Text(
                            text = if (profile.discreetMode) "Log Day 1" else "Period Today",
                            style = MaterialTheme.typography.labelMedium,
                            color = CareColors.InkPrimary
                        )
                    }

                    OutlinedButton(
                        onClick = { showCheckInDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CareColors.OutlineSoft)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = CareColors.InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(CareSpacing.dp8))
                        Text(
                            text = "Mood Note",
                            style = MaterialTheme.typography.labelMedium,
                            color = CareColors.InkPrimary
                        )
                    }
                }
            }
        }

        // Featured Daily Play Card (Actionable Partner Guidance)
        item {
            SectionHeader(
                title = "Today's Top Play",
                subtitle = "Tailored to her current phase · ${featuredPlay.estimatedMinutes} min",
                actionLabel = "All Plays",
                onActionClick = onOpenPlaybook
            )
            Spacer(modifier = Modifier.height(CareSpacing.dp12))
            SoftCareCard(
                accentColor = accent,
                padding = CareSpacing.dp24
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = snapshot.phase.softTintColor()
                    ) {
                        Text(
                            text = featuredPlay.category.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = CareSpacing.dp12, vertical = CareSpacing.dp4)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp4)) {
                        IconButton(
                            onClick = { onRatePlay(featuredPlay.id, PlayRating.LOVED) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ThumbUp,
                                contentDescription = "Worked well",
                                tint = if (currentRating == PlayRating.LOVED) CareColors.SuccessGreen else CareColors.InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onRatePlay(featuredPlay.id, PlayRating.SKIPPED) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ThumbDown,
                                contentDescription = "Not her vibe",
                                tint = if (currentRating == PlayRating.SKIPPED) CareColors.WarningCoral else CareColors.InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp12))

                Text(
                    text = featuredPlay.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                Text(
                    text = featuredPlay.detail,
                    style = MaterialTheme.typography.bodyLarge
                )

                if (featuredPlay.sampleScript != null) {
                    Spacer(modifier = Modifier.height(CareSpacing.dp16))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CareColors.Canvas,
                        border = BorderStroke(1.dp, CareColors.OutlineSoft),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                clipboard.setText(AnnotatedString(featuredPlay.sampleScript))
                                onCopiedScript("Ready to paste into your chat with ${profile.partnerName}.")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(CareSpacing.dp12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SEND THIS TEXT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                                Text(
                                    text = "\"${featuredPlay.sampleScript}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CareColors.InkPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(CareSpacing.dp8))
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy text",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                Button(
                    onClick = { onTogglePlayCompleted(featuredPlay.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFeaturedDone) CareColors.SuccessGreen else accent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(CareSpacing.dp8))
                    Text(
                        text = if (isFeaturedDone) "Done for Today" else "Mark Play Done",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Date Night Verdict & Comfort Kit Quick Glance
        item {
            SoftCareCard(
                accentColor = CareColors.OvulationAmber,
                padding = CareSpacing.dp24
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CareColors.OvulationAmberSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = CareColors.OvulationAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(CareSpacing.dp12))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Date & Vibe Forecast",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = snapshot.dateNightVerdict,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (profile.comfortKit.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(CareSpacing.dp16))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${profile.partnerName}'s Comfort Kit",
                            style = MaterialTheme.typography.labelMedium,
                            color = CareColors.InkSecondary
                        )
                        Text(
                            text = "Manage",
                            style = MaterialTheme.typography.labelMedium,
                            color = CareColors.BrandRose,
                            modifier = Modifier.clickable(onClick = onOpenVault)
                        )
                    }
                    Spacer(modifier = Modifier.height(CareSpacing.dp8))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8),
                        verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                    ) {
                        profile.comfortKit.take(5).forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CareColors.SurfaceMuted
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CareColors.InkPrimary,
                                    modifier = Modifier.padding(
                                        horizontal = CareSpacing.dp12,
                                        vertical = CareSpacing.dp8
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Next Important Date Reminder Card
        if (nextImportantDate != null) {
            item {
                val (date, daysAway) = nextImportantDate
                SoftCareCard(
                    accentColor = CareColors.LutealLavender,
                    padding = CareSpacing.dp16,
                    onClick = onOpenVault
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CareColors.LutealLavenderSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = CareColors.LutealLavender,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(CareSpacing.dp12))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = date.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${date.category} · ${date.month}/${date.day}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CareColors.LutealLavenderSoft
                        ) {
                            Text(
                                text = when (daysAway) {
                                    0 -> "Today!"
                                    1 -> "Tomorrow"
                                    else -> "in ${daysAway}d"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = CareColors.LutealLavender,
                                modifier = Modifier.padding(
                                    horizontal = CareSpacing.dp12,
                                    vertical = CareSpacing.dp8
                                )
                            )
                        }
                    }
                }
            }
        }

        // Recent Personal Check-In Note
        if (profile.checkIns.isNotEmpty()) {
            item {
                val latest = profile.checkIns.first()
                SoftCareCard(
                    accentColor = CareColors.FollicularSage,
                    padding = CareSpacing.dp16
                ) {
                    Text(
                        text = "Latest Note · ${latest.dateIso}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(modifier = Modifier.height(CareSpacing.dp4))
                    Text(
                        text = "${latest.moodTag}${if (latest.note.isNotBlank()) " — ${latest.note}" else ""}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }

    if (showPeriodConfirm) {
        AlertDialog(
            onDismissRequest = { showPeriodConfirm = false },
            title = {
                Text(
                    text = if (profile.discreetMode) "Log Day 1 Today?" else "Log Period Started Today?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "CareSync will immediately realign ${profile.partnerName}'s cycle timeline and refine future cycle-length averages.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLogPeriodToday()
                        showPeriodConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CareColors.BrandRose)
                ) {
                    Text("Yes, Sync Today")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPeriodConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCheckInDialog) {
        MoodCheckInDialog(
            partnerName = profile.partnerName,
            onDismiss = { showCheckInDialog = false },
            onSave = { mood, note ->
                onAddCheckIn(mood, note)
                showCheckInDialog = false
            }
        )
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(tint)
            .padding(vertical = CareSpacing.dp12, horizontal = CareSpacing.dp8),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MetricCompactStyle
        )
        Spacer(modifier = Modifier.height(CareSpacing.dp4))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoodCheckInDialog(
    partnerName: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val moods = listOf("Upbeat", "Cozy", "Tired", "Crampy", "Sensitive", "Affectionate")
    var selectedMood by remember { mutableStateOf("Cozy") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Quick note for $partnerName",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp12)) {
                Text(
                    text = "How's her vibe today?",
                    style = MaterialTheme.typography.labelMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8),
                    verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                ) {
                    moods.forEach { mood ->
                        val active = mood == selectedMood
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) CareColors.BrandRose else CareColors.SurfaceMuted,
                            modifier = Modifier.clickable { selectedMood = mood }
                        ) {
                            Text(
                                text = mood,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else CareColors.InkPrimary,
                                modifier = Modifier.padding(
                                    horizontal = CareSpacing.dp12,
                                    vertical = CareSpacing.dp8
                                )
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("What helped or made her smile? (optional)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedMood, note) },
                colors = ButtonDefaults.buttonColors(containerColor = CareColors.BrandRose)
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
