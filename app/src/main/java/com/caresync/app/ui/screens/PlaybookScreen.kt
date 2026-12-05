package com.caresync.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.caresync.app.domain.CyclePhase
import com.caresync.app.domain.PartnerContentLibrary
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.domain.PlayRating
import com.caresync.app.ui.components.SoftCareCard
import com.caresync.app.ui.theme.CareColors
import com.caresync.app.ui.theme.CareSpacing
import com.caresync.app.ui.theme.accentColor
import com.caresync.app.ui.theme.softTintColor

@Composable
fun PlaybookScreen(
    profile: PartnerProfile,
    currentPhase: CyclePhase,
    selectedPhase: CyclePhase,
    onSelectPhase: (CyclePhase) -> Unit,
    onTogglePlayCompleted: (String) -> Unit,
    onRatePlay: (String, PlayRating) -> Unit,
    onCopiedScript: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = Guide, 1 = Plays, 2 = Scripts, 3 = Dates
    val checkedStockItems = remember { mutableStateListOf<String>() }

    val accent = selectedPhase.accentColor()
    val playbook = remember(selectedPhase) { PartnerContentLibrary.playbookFor(selectedPhase) }
    val plays = remember(selectedPhase, profile.playRatings) {
        PartnerContentLibrary.playsForPhase(selectedPhase, profile.playRatings)
    }
    val scripts = remember(selectedPhase) { PartnerContentLibrary.scriptsFor(selectedPhase) }
    val dateIdeas = remember(selectedPhase) { PartnerContentLibrary.dateIdeasFor(selectedPhase) }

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
            Column {
                Text(
                    text = "Partner Playbook",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                Text(
                    text = "Thoughtful moves, copyable texts, and phase-matched date ideas.",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Phase selector chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
            ) {
                CyclePhase.entries.forEach { phase ->
                    val isSelected = phase == selectedPhase
                    val isNow = phase == currentPhase
                    val phaseAccent = phase.accentColor()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) phaseAccent else CareColors.Surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) phaseAccent else CareColors.OutlineSoft
                        ),
                        modifier = Modifier.clickable { onSelectPhase(phase) }
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = CareSpacing.dp12,
                                vertical = CareSpacing.dp8
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = phase.title(profile.discreetMode),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.White else CareColors.InkPrimary
                            )
                            if (isNow) {
                                Spacer(modifier = Modifier.width(CareSpacing.dp4))
                                Text(
                                    text = "· Now",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else phaseAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sub-tab segmented switcher
        item {
            val sections = listOf("Guide", "Plays", "Texts", "Dates")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CareColors.SurfaceMuted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(CareSpacing.dp4),
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp4)
                ) {
                    sections.forEachIndexed { index, title ->
                        val active = subTab == index
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) CareColors.Surface else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { subTab = index }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = CareSpacing.dp8),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) CareColors.InkPrimary else CareColors.InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        when (subTab) {
            // 0: Phase Playbook Guide
            0 -> {
                item {
                    SoftCareCard(accentColor = accent, padding = CareSpacing.dp24) {
                        Text(
                            text = "What's Happening",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp8))
                        Text(
                            text = playbook.overview,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                item {
                    SoftCareCard(accentColor = CareColors.FollicularSage, padding = CareSpacing.dp24) {
                        Text(
                            text = "Best Supportive Moves",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp12))
                        playbook.bestMoves.forEach { move ->
                            BulletRow(
                                text = move,
                                iconColor = CareColors.FollicularSage,
                                isAvoid = false
                            )
                            Spacer(modifier = Modifier.height(CareSpacing.dp8))
                        }
                    }
                }

                item {
                    SoftCareCard(accentColor = CareColors.WarningCoral, padding = CareSpacing.dp24) {
                        Text(
                            text = "What to Skip",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp12))
                        playbook.avoidList.forEach { avoid ->
                            BulletRow(
                                text = avoid,
                                iconColor = CareColors.WarningCoral,
                                isAvoid = true
                            )
                            Spacer(modifier = Modifier.height(CareSpacing.dp8))
                        }
                    }
                }

                item {
                    SoftCareCard(accentColor = accent, padding = CareSpacing.dp24) {
                        Text(
                            text = "Pre-Phase Prep Checklist",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp4))
                        Text(
                            text = "Tap items as you grab or prep them.",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp12))
                        playbook.stockUpChecklist.forEach { itemText ->
                            val key = "${selectedPhase.name}:$itemText"
                            val checked = key in checkedStockItems
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (checked) checkedStockItems.remove(key)
                                        else checkedStockItems.add(key)
                                    }
                                    .padding(vertical = CareSpacing.dp8),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (checked) CareColors.SuccessGreen
                                            else CareColors.SurfaceMuted
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (checked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(CareSpacing.dp12))
                                Text(
                                    text = itemText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (checked) CareColors.InkSecondary else CareColors.InkPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 1: All Daily Plays for Phase
            1 -> {
                items(plays, key = { it.id }) { play ->
                    val isDone = play.id in profile.completedPlayIdsToday
                    val rating = profile.playRatings[play.id] ?: PlayRating.NONE
                    SoftCareCard(accentColor = accent, padding = CareSpacing.dp24) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = selectedPhase.softTintColor()
                            ) {
                                Text(
                                    text = "${play.category.label} · ${play.estimatedMinutes}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    modifier = Modifier.padding(
                                        horizontal = CareSpacing.dp12,
                                        vertical = CareSpacing.dp4
                                    )
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onRatePlay(play.id, PlayRating.LOVED) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ThumbUp,
                                        contentDescription = "Worked well",
                                        tint = if (rating == PlayRating.LOVED) CareColors.SuccessGreen else CareColors.InkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onRatePlay(play.id, PlayRating.SKIPPED) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ThumbDown,
                                        contentDescription = "Skip",
                                        tint = if (rating == PlayRating.SKIPPED) CareColors.WarningCoral else CareColors.InkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(CareSpacing.dp8))
                        Text(text = play.title, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(CareSpacing.dp4))
                        Text(text = play.detail, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(CareSpacing.dp12))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDone) CareColors.SuccessGreenSoft else selectedPhase.softTintColor(),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onTogglePlayCompleted(play.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = CareSpacing.dp12),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isDone) CareColors.SuccessGreen else accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(CareSpacing.dp8))
                                    Text(
                                        text = if (isDone) "Completed Today" else "Mark Done",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isDone) CareColors.SuccessGreen else accent
                                    )
                                }
                            }
                            if (play.sampleScript != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CareColors.SurfaceMuted,
                                    modifier = Modifier.clickable {
                                        clipboard.setText(AnnotatedString(play.sampleScript))
                                        onCopiedScript("Copied script for ${play.title}.")
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(
                                            horizontal = CareSpacing.dp16,
                                            vertical = CareSpacing.dp12
                                        ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = "Copy text",
                                            tint = CareColors.InkPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2: Copyable Check-in Scripts
            2 -> {
                items(scripts, key = { it.id }) { script ->
                    SoftCareCard(
                        accentColor = accent,
                        padding = CareSpacing.dp24,
                        onClick = {
                            clipboard.setText(AnnotatedString(script.message))
                            onCopiedScript("Paste into your chat with ${profile.partnerName}.")
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = script.situation.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(CareSpacing.dp8))
                        Text(
                            text = "\"${script.message}\"",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(CareSpacing.dp8))
                        Text(
                            text = "Why it lands: ${script.whyItWorks}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // 3: Phase-Matched Date Ideas
            else -> {
                items(dateIdeas, key = { it.id }) { idea ->
                    SoftCareCard(accentColor = accent, padding = CareSpacing.dp24) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = selectedPhase.softTintColor()
                            ) {
                                Text(
                                    text = idea.energyTag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    modifier = Modifier.padding(
                                        horizontal = CareSpacing.dp12,
                                        vertical = CareSpacing.dp4
                                    )
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CareColors.SurfaceMuted
                            ) {
                                Text(
                                    text = "Budget: ${idea.budgetTag}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CareColors.InkPrimary,
                                    modifier = Modifier.padding(
                                        horizontal = CareSpacing.dp12,
                                        vertical = CareSpacing.dp4
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(CareSpacing.dp12))
                        Text(text = idea.title, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(CareSpacing.dp4))
                        Text(text = idea.description, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletRow(
    text: String,
    iconColor: Color,
    isAvoid: Boolean
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = if (isAvoid) Icons.Rounded.Block else Icons.Rounded.Favorite,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier
                .padding(top = 3.dp)
                .size(16.dp)
        )
        Spacer(modifier = Modifier.width(CareSpacing.dp12))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}
