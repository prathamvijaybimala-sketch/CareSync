package com.caresync.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.caresync.app.domain.ComfortItem
import com.caresync.app.domain.PartnerContentLibrary
import com.caresync.app.ui.components.SoftCareCard
import com.caresync.app.ui.components.ThumbZonePrimaryButton
import com.caresync.app.ui.theme.CareColors
import com.caresync.app.ui.theme.CareSpacing
import com.caresync.app.ui.theme.MetricCompactStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (
        partnerName: String,
        lastPeriodStart: LocalDate,
        cycleLength: Int,
        periodDuration: Int,
        comfortItems: List<ComfortItem>
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var partnerName by remember { mutableStateOf("") }
    var daysAgo by remember { mutableIntStateOf(10) }
    var cycleLength by remember { mutableIntStateOf(28) }
    var periodDuration by remember { mutableIntStateOf(5) }
    val selectedPresetIds = remember {
        mutableStateListOf("preset_choc", "preset_heat", "preset_drink")
    }

    val lastPeriodStart = LocalDate.now().minusDays(daysAgo.toLong())
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CareColors.Canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = CareSpacing.dp24)
    ) {
        Spacer(modifier = Modifier.height(CareSpacing.dp16))

        // Progress indicator pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (index <= step) CareColors.BrandRose
                            else CareColors.OutlineSoft
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CareSpacing.dp24)
        ) {
            Spacer(modifier = Modifier.height(CareSpacing.dp16))

            when (step) {
                0 -> {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(CareColors.BrandRoseSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = CareColors.BrandRose,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)) {
                        Text(
                            text = "Show up for her, effortlessly.",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "CareSync helps you stay ahead of her cycle with gentle reminders, thoughtful daily plays, and her personal Comfort Kit.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    SoftCareCard(padding = CareSpacing.dp24) {
                        Text(
                            text = "Who are we caring for?",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp8))
                        OutlinedTextField(
                            value = partnerName,
                            onValueChange = { partnerName = it },
                            placeholder = { Text("Her name or nickname (e.g. Maya)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CareColors.BrandRose,
                                unfocusedBorderColor = CareColors.OutlineSoft
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp16))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = CareColors.FollicularSage,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(CareSpacing.dp8))
                            Text(
                                text = "100% local on your phone. No accounts, no cloud tracking.",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                1 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)) {
                        Text(
                            text = "Sync her cycle rhythm",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "An estimate is totally fine — you can realign with one tap whenever her next period starts.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    SoftCareCard(padding = CareSpacing.dp24) {
                        Text(
                            text = "Last period started",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp4))
                        Text(
                            text = "${lastPeriodStart.format(dateFormatter)} ($daysAgo days ago)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CareColors.BrandRose
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp12))

                        val quickOptions = listOf(
                            0 to "Today",
                            2 to "2d ago",
                            7 to "1 wk ago",
                            14 to "2 wks ago",
                            21 to "3 wks ago"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8),
                            verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                        ) {
                            quickOptions.forEach { (days, label) ->
                                val selected = daysAgo == days
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) CareColors.BrandRose else CareColors.SurfaceMuted,
                                    modifier = Modifier.clickable { daysAgo = days }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else CareColors.InkPrimary,
                                        modifier = Modifier.padding(
                                            horizontal = CareSpacing.dp12,
                                            vertical = CareSpacing.dp8
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(CareSpacing.dp16))
                        StepperRow(
                            label = "Fine-tune days ago",
                            valueText = "$daysAgo d",
                            onDecrement = { daysAgo = (daysAgo - 1).coerceAtLeast(0) },
                            onIncrement = { daysAgo = (daysAgo + 1).coerceAtMost(45) }
                        )
                    }

                    SoftCareCard(padding = CareSpacing.dp24) {
                        StepperRow(
                            label = "Typical cycle length",
                            valueText = "$cycleLength days",
                            onDecrement = { cycleLength = (cycleLength - 1).coerceAtLeast(21) },
                            onIncrement = { cycleLength = (cycleLength + 1).coerceAtMost(45) }
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp16))
                        StepperRow(
                            label = "Typical period duration",
                            valueText = "$periodDuration days",
                            onDecrement = { periodDuration = (periodDuration - 1).coerceAtLeast(2) },
                            onIncrement = { periodDuration = (periodDuration + 1).coerceAtMost(10) }
                        )
                    }
                }

                2 -> {
                    val displayName = partnerName.trim().ifBlank { "her" }
                    Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)) {
                        Text(
                            text = "Build $displayName's Comfort Kit",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Tap the things that instantly make tough days easier. You can edit or add exact brands anytime.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp12)) {
                        PartnerContentLibrary.comfortPresets.forEach { preset ->
                            val selected = preset.id in selectedPresetIds
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) CareColors.BrandRoseSoft else CareColors.Surface,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) CareColors.BrandRose else CareColors.OutlineSoft
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (selected) selectedPresetIds.remove(preset.id)
                                        else selectedPresetIds.add(preset.id)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(CareSpacing.dp16),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "${preset.category} · ${preset.note}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) CareColors.BrandRose
                                                else CareColors.SurfaceMuted
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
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
        }

        // Thumb-zone pinned footer navigation
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = CareSpacing.dp16),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ThumbZonePrimaryButton(
                text = when (step) {
                    0 -> "Continue"
                    1 -> "Next: Comfort Kit"
                    else -> "Start CareSync"
                },
                onClick = {
                    if (step < 2) {
                        step++
                    } else {
                        val chosen = PartnerContentLibrary.comfortPresets.filter {
                            it.id in selectedPresetIds
                        }
                        onComplete(
                            partnerName,
                            lastPeriodStart,
                            cycleLength,
                            periodDuration,
                            chosen
                        )
                    }
                }
            )
            if (step > 0) {
                TextButton(onClick = { step-- }) {
                    Text(
                        text = "Back",
                        style = MaterialTheme.typography.labelMedium,
                        color = CareColors.InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
        ) {
            Surface(
                shape = CircleShape,
                color = CareColors.SurfaceMuted
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease",
                        tint = CareColors.InkPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = valueText,
                style = MetricCompactStyle
            )
            Surface(
                shape = CircleShape,
                color = CareColors.SurfaceMuted
            ) {
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase",
                        tint = CareColors.InkPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
