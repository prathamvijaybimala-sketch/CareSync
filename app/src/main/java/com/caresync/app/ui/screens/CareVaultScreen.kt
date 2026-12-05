package com.caresync.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.caresync.app.domain.CycleCalculator
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.ui.components.SectionHeader
import com.caresync.app.ui.components.SoftCareCard
import com.caresync.app.ui.theme.CareColors
import com.caresync.app.ui.theme.CareSpacing
import java.time.LocalDate

@Composable
fun CareVaultScreen(
    profile: PartnerProfile,
    onAddComfortItem: (category: String, label: String, note: String) -> Unit,
    onRemoveComfortItem: (String) -> Unit,
    onAddImportantDate: (title: String, month: Int, day: Int, category: String, notes: String) -> Unit,
    onRemoveImportantDate: (String) -> Unit,
    onUpdateSettings: (
        partnerName: String,
        cycleLength: Int,
        periodDuration: Int,
        showFertileWindow: Boolean,
        discreetMode: Boolean,
        remindersEnabled: Boolean
    ) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onCopiedBackup: (String) -> Unit
) {
    val today = LocalDate.now()
    val clipboard = LocalClipboardManager.current

    var showAddComfortDialog by remember { mutableStateOf(false) }
    var showAddDateDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importError by remember { mutableStateOf(false) }

    var editName by remember(profile.partnerName) { mutableStateOf(profile.partnerName) }
    var editCycleLen by remember(profile.configuredCycleLength) { mutableIntStateOf(profile.configuredCycleLength) }
    var editPeriodLen by remember(profile.periodDurationDays) { mutableIntStateOf(profile.periodDurationDays) }
    var editShowFertile by remember(profile.showFertileWindow) { mutableStateOf(profile.showFertileWindow) }
    var editDiscreet by remember(profile.discreetMode) { mutableStateOf(profile.discreetMode) }
    var editReminders by remember(profile.remindersEnabled) { mutableStateOf(profile.remindersEnabled) }

    val sortedDates = remember(profile.importantDates) {
        profile.importantDates.sortedBy { CycleCalculator.daysUntilImportantDate(it, today) }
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
            Column {
                Text(
                    text = "${profile.partnerName}'s Care Kit",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                Text(
                    text = "Her comfort favorites, key dates, and private local settings.",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Section 1: Her Comfort Kit
        item {
            SectionHeader(
                title = "Comfort Favorites",
                subtitle = "Snacks, drinks, relief & gestures she loves",
                actionLabel = "+ Add",
                onActionClick = { showAddComfortDialog = true }
            )
            Spacer(modifier = Modifier.height(CareSpacing.dp12))

            if (profile.comfortKit.isEmpty()) {
                SoftCareCard(padding = CareSpacing.dp24) {
                    Text(
                        text = "No comfort items yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(CareSpacing.dp4))
                    Text(
                        text = "Save her go-to chocolate, tea, or comfort meal so you never have to guess during tough days.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)) {
                    profile.comfortKit.forEach { item ->
                        SoftCareCard(
                            accentColor = CareColors.BrandRose,
                            padding = CareSpacing.dp16
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = CareColors.BrandRoseSoft
                                    ) {
                                        Text(
                                            text = item.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CareColors.BrandRose,
                                            modifier = Modifier.padding(
                                                horizontal = CareSpacing.dp8,
                                                vertical = 2.dp
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(CareSpacing.dp4))
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (item.note.isNotBlank()) {
                                        Text(
                                            text = item.note,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                IconButton(onClick = { onRemoveComfortItem(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove",
                                        tint = CareColors.InkSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Important Dates Tracker
        item {
            SectionHeader(
                title = "Important Dates",
                subtitle = "Anniversaries, birthdays & milestones",
                actionLabel = "+ Add Date",
                onActionClick = { showAddDateDialog = true }
            )
            Spacer(modifier = Modifier.height(CareSpacing.dp12))

            if (sortedDates.isEmpty()) {
                SoftCareCard(padding = CareSpacing.dp24) {
                    Text(
                        text = "Add your key relationship dates",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(CareSpacing.dp4))
                    Text(
                        text = "CareSync reminds you 3 days ahead so you always have time to plan.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)) {
                    sortedDates.forEach { date ->
                        val daysAway = CycleCalculator.daysUntilImportantDate(date, today)
                        SoftCareCard(
                            accentColor = CareColors.LutealLavender,
                            padding = CareSpacing.dp16
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = date.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${date.category} · Month ${date.month}, Day ${date.day}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    if (date.notes.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = date.notes,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CareColors.InkBody
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CareColors.LutealLavenderSoft
                                ) {
                                    Text(
                                        text = if (daysAway == 0) "Today" else "${daysAway}d",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CareColors.LutealLavender,
                                        modifier = Modifier.padding(
                                            horizontal = CareSpacing.dp8,
                                            vertical = CareSpacing.dp4
                                        )
                                    )
                                }
                                IconButton(onClick = { onRemoveImportantDate(date.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete Date",
                                        tint = CareColors.InkSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Cycle, Privacy & Discreet Settings
        item {
            SectionHeader(
                title = "Cycle & Privacy",
                subtitle = "100% stored on your device · Learned avg: ${CycleCalculator.computeEffectiveCycleLength(profile)}d"
            )
            Spacer(modifier = Modifier.height(CareSpacing.dp12))

            SoftCareCard(padding = CareSpacing.dp24) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Partner's Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp12)
                ) {
                    CompactStepper(
                        title = "Cycle Days",
                        value = editCycleLen,
                        onMinus = { editCycleLen = (editCycleLen - 1).coerceAtLeast(21) },
                        onPlus = { editCycleLen = (editCycleLen + 1).coerceAtMost(45) },
                        modifier = Modifier.weight(1f)
                    )
                    CompactStepper(
                        title = "Period Days",
                        value = editPeriodLen,
                        onMinus = { editPeriodLen = (editPeriodLen - 1).coerceAtLeast(2) },
                        onPlus = { editPeriodLen = (editPeriodLen + 1).coerceAtMost(10) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                SettingSwitchRow(
                    title = "Discreet Mode",
                    subtitle = "Use neutral wording on screen & lock-screen alerts",
                    checked = editDiscreet,
                    onCheckedChange = { editDiscreet = it }
                )
                SettingSwitchRow(
                    title = "Show Fertile Window",
                    subtitle = "Highlight ovulation & fertile days on calendar",
                    checked = editShowFertile,
                    onCheckedChange = { editShowFertile = it }
                )
                SettingSwitchRow(
                    title = "Daily Gentle Reminders",
                    subtitle = "Heads-up 2 days before period & before key dates",
                    checked = editReminders,
                    onCheckedChange = { editReminders = it }
                )

                Spacer(modifier = Modifier.height(CareSpacing.dp16))

                Button(
                    onClick = {
                        onUpdateSettings(
                            editName,
                            editCycleLen,
                            editPeriodLen,
                            editShowFertile,
                            editDiscreet,
                            editReminders
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CareColors.BrandRose)
                ) {
                    Text("Save Preferences", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Section 4: Local JSON Backup / Restore
        item {
            SoftCareCard(padding = CareSpacing.dp24) {
                Text(
                    text = "Local JSON Backup",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(CareSpacing.dp4))
                Text(
                    text = "Export or restore your full cycle history, Comfort Kit, and dates as portable JSON.",
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.height(CareSpacing.dp12))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(onExportJson()))
                            onCopiedBackup("Full JSON backup copied — save it in your Notes app.")
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CareColors.OutlineSoft)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(CareSpacing.dp8))
                        Text("Copy JSON", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            importError = false
                            showImportDialog = true
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CareColors.OutlineSoft)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(CareSpacing.dp8))
                        Text("Import JSON", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showAddComfortDialog) {
        AddComfortItemDialog(
            onDismiss = { showAddComfortDialog = false },
            onSave = { category, label, note ->
                onAddComfortItem(category, label, note)
                showAddComfortDialog = false
            }
        )
    }

    if (showAddDateDialog) {
        AddImportantDateDialog(
            onDismiss = { showAddDateDialog = false },
            onSave = { title, month, day, category, notes ->
                onAddImportantDate(title, month, day, category, notes)
                showAddDateDialog = false
            }
        )
    }

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Restore Backup JSON", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)) {
                    OutlinedTextField(
                        value = jsonInput,
                        onValueChange = {
                            jsonInput = it
                            importError = false
                        },
                        placeholder = { Text("Paste exported CareSync JSON here...") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (importError) {
                        Text(
                            text = "Couldn't read that JSON — double-check that the whole backup was pasted.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CareColors.WarningCoral
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onImportJson(jsonInput)) {
                            showImportDialog = false
                        } else {
                            importError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CareColors.BrandRose)
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CompactStepper(
    title: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CareColors.Canvas
    ) {
        Column(
            modifier = Modifier.padding(CareSpacing.dp12),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(CareSpacing.dp4))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onMinus) { Text("-") }
                Text(text = "$value", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onPlus) { Text("+") }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = CareSpacing.dp8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(modifier = Modifier.width(CareSpacing.dp12))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CareColors.BrandRose
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddComfortItemDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val categories = listOf("Snack", "Drink", "Relief", "Care")
    var category by remember { mutableStateOf("Snack") }
    var label by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Comfort Kit", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp12)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8),
                    verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                ) {
                    categories.forEach { cat ->
                        val active = cat == category
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) CareColors.BrandRose else CareColors.SurfaceMuted,
                            modifier = Modifier.clickable { category = cat }
                        ) {
                            Text(
                                text = cat,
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
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Item (e.g. Lindt 70% Dark)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Detail or store note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(category, label, note) },
                enabled = label.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CareColors.BrandRose)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(CareSpacing.dp4))
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddImportantDateDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, String, String) -> Unit
) {
    val categories = listOf("Anniversary", "Birthday", "Milestone")
    var category by remember { mutableStateOf("Anniversary") }
    var title by remember { mutableStateOf("") }
    var monthText by remember { mutableStateOf("${LocalDate.now().monthValue}") }
    var dayText by remember { mutableStateOf("${LocalDate.now().dayOfMonth}") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Important Date", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(CareSpacing.dp12)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8),
                    verticalArrangement = Arrangement.spacedBy(CareSpacing.dp8)
                ) {
                    categories.forEach { cat ->
                        val active = cat == category
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) CareColors.LutealLavender else CareColors.SurfaceMuted,
                            modifier = Modifier.clickable { category = cat }
                        ) {
                            Text(
                                text = cat,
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
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. Her Birthday)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(CareSpacing.dp8)) {
                    OutlinedTextField(
                        value = monthText,
                        onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Month (1-12)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Day (1-31)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Gift idea or reminder note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = monthText.toIntOrNull()?.coerceIn(1, 12) ?: 1
                    val d = dayText.toIntOrNull()?.coerceIn(1, 31) ?: 1
                    onSave(title, m, d, category, notes)
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CareColors.LutealLavender)
            ) {
                Text("Save Date")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
