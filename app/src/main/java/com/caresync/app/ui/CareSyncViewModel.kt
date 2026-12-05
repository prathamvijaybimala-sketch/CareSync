package com.caresync.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.caresync.app.data.CareSyncRepository
import com.caresync.app.domain.ComfortItem
import com.caresync.app.domain.CycleCalculator
import com.caresync.app.domain.CycleCheckIn
import com.caresync.app.domain.CyclePhase
import com.caresync.app.domain.CycleSnapshot
import com.caresync.app.domain.ImportantDate
import com.caresync.app.domain.PartnerContentLibrary
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.domain.PlayRating
import com.caresync.app.notifications.ReminderWorker
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

enum class AppTab(val label: String) {
    TODAY("Today"),
    CALENDAR("Calendar"),
    PLAYBOOK("Playbook"),
    VAULT("Care Kit")
}

data class CelebrationMessage(
    val title: String,
    val subtitle: String
)

class CareSyncViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CareSyncRepository(application)

    val profile: StateFlow<PartnerProfile> = repository.profile

    val todaySnapshot: StateFlow<CycleSnapshot> = profile
        .map { CycleCalculator.snapshotForDate(it, LocalDate.now()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CycleCalculator.snapshotForDate(profile.value, LocalDate.now())
        )

    private val _selectedTab = MutableStateFlow(AppTab.TODAY)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _displayedMonth = MutableStateFlow(YearMonth.now())
    val displayedMonth: StateFlow<YearMonth> = _displayedMonth.asStateFlow()

    private val _selectedCalendarDate = MutableStateFlow(LocalDate.now())
    val selectedCalendarDate: StateFlow<LocalDate> = _selectedCalendarDate.asStateFlow()

    private val _selectedPlaybookPhase = MutableStateFlow(todaySnapshot.value.phase)
    val selectedPlaybookPhase: StateFlow<CyclePhase> = _selectedPlaybookPhase.asStateFlow()

    private val _celebration = MutableStateFlow<CelebrationMessage?>(null)
    val celebration: StateFlow<CelebrationMessage?> = _celebration.asStateFlow()

    init {
        resetDailyCompletionsIfNewDay()
        ReminderWorker.scheduleDaily(application, profile.value.remindersEnabled)
    }

    private fun resetDailyCompletionsIfNewDay() {
        val todayIso = LocalDate.now().toString()
        val current = profile.value
        if (current.lastActiveDateIso != todayIso) {
            repository.updateProfile {
                it.copy(
                    lastActiveDateIso = todayIso,
                    completedPlayIdsToday = emptyList()
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
        if (tab == AppTab.PLAYBOOK) {
            _selectedPlaybookPhase.value = todaySnapshot.value.phase
        }
    }

    fun selectCalendarDate(date: LocalDate) {
        _selectedCalendarDate.value = date
        _displayedMonth.value = YearMonth.from(date)
    }

    fun changeMonth(delta: Long) {
        _displayedMonth.value = _displayedMonth.value.plusMonths(delta)
    }

    fun jumpToTodayOnCalendar() {
        val today = LocalDate.now()
        _displayedMonth.value = YearMonth.from(today)
        _selectedCalendarDate.value = today
    }

    fun selectPlaybookPhase(phase: CyclePhase) {
        _selectedPlaybookPhase.value = phase
    }

    fun completeOnboarding(
        partnerName: String,
        lastPeriodStart: LocalDate,
        cycleLength: Int,
        periodDuration: Int,
        selectedComfortItems: List<ComfortItem>
    ) {
        val cleanName = partnerName.trim().ifBlank { "Her" }
        val startIso = lastPeriodStart.toString()
        val defaultDates = listOf(
            ImportantDate(
                id = "date_anniv_sample",
                title = "Next Special Date",
                month = LocalDate.now().plusMonths(1).monthValue,
                day = LocalDate.now().dayOfMonth.coerceAtMost(28),
                category = "Milestone",
                notes = "Tap to customize or add your anniversary & birthday"
            )
        )
        repository.updateProfile { current ->
            current.copy(
                partnerName = cleanName,
                lastPeriodStartIso = startIso,
                configuredCycleLength = cycleLength.coerceIn(21, 45),
                periodDurationDays = periodDuration.coerceIn(2, 10),
                periodStartHistory = listOf(startIso),
                comfortKit = selectedComfortItems.ifEmpty {
                    PartnerContentLibrary.comfortPresets.take(3)
                },
                importantDates = current.importantDates.ifEmpty { defaultDates },
                onboardingCompleted = true,
                lastActiveDateIso = LocalDate.now().toString()
            )
        }
        ReminderWorker.scheduleDaily(getApplication(), true)
        triggerCelebration(
            title = "You're all set for $cleanName",
            subtitle = "Everything stays 100% private on your phone."
        )
    }

    fun logPeriodStartedOn(date: LocalDate) {
        val iso = date.toString()
        repository.updateProfile { current ->
            val updatedHistory = (current.periodStartHistory + iso)
                .distinct()
                .sorted()
                .takeLast(12)
            val latestStart = updatedHistory.lastOrNull() ?: iso
            current.copy(
                lastPeriodStartIso = latestStart,
                periodStartHistory = updatedHistory
            )
        }
        triggerCelebration(
            title = "Cycle synced to $iso",
            subtitle = "Predictions and daily plays updated automatically."
        )
    }

    fun togglePlayCompleted(playId: String) {
        val todayIso = LocalDate.now().toString()
        var newlyCompleted = false
        repository.updateProfile { current ->
            val baseToday = if (current.lastActiveDateIso == todayIso) {
                current.completedPlayIdsToday
            } else {
                emptyList()
            }
            val updatedToday = if (playId in baseToday) {
                baseToday - playId
            } else {
                newlyCompleted = true
                baseToday + playId
            }
            val updatedDates = if (updatedToday.isNotEmpty()) {
                (current.completedPlayDates + todayIso).distinct().sorted().takeLast(120)
            } else {
                current.completedPlayDates - todayIso
            }
            current.copy(
                lastActiveDateIso = todayIso,
                completedPlayIdsToday = updatedToday,
                completedPlayDates = updatedDates
            )
        }
        if (newlyCompleted) {
            val streak = CycleCalculator.computeSupportStreak(
                profile.value.completedPlayDates,
                LocalDate.now()
            )
            triggerCelebration(
                title = "Small move, big difference",
                subtitle = if (streak > 1) {
                    "You showed up $streak days in a row. She feels that."
                } else {
                    "You showed up thoughtfully today. That counts."
                }
            )
        }
    }

    fun ratePlay(playId: String, rating: PlayRating) {
        repository.updateProfile { current ->
            val existing = current.playRatings[playId] ?: PlayRating.NONE
            val next = if (existing == rating) PlayRating.NONE else rating
            current.copy(playRatings = current.playRatings + (playId to next))
        }
        if (rating == PlayRating.LOVED) {
            triggerCelebration(
                title = "Saved to what works for ${profile.value.partnerName}",
                subtitle = "We'll prioritize plays like this next cycle."
            )
        }
    }

    fun toggleDiscreetMode() {
        val next = !profile.value.discreetMode
        repository.updateProfile { it.copy(discreetMode = next) }
        triggerCelebration(
            title = if (next) "Discreet mode on" else "Standard labels restored",
            subtitle = if (next) "Phase titles & alerts now use neutral wording." else "Full cycle phase labels are visible again."
        )
    }

    fun addComfortItem(category: String, label: String, note: String) {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return
        val newItem = ComfortItem(
            id = "comfort_${UUID.randomUUID().toString().take(8)}",
            category = category.trim().ifBlank { "Care" },
            label = trimmed,
            note = note.trim()
        )
        repository.updateProfile { current ->
            current.copy(comfortKit = listOf(newItem) + current.comfortKit)
        }
        triggerCelebration(
            title = "Added to ${profile.value.partnerName}'s Comfort Kit",
            subtitle = "$trimmed is saved for quick access."
        )
    }

    fun removeComfortItem(id: String) {
        repository.updateProfile { current ->
            current.copy(comfortKit = current.comfortKit.filterNot { it.id == id })
        }
    }

    fun addImportantDate(
        title: String,
        month: Int,
        day: Int,
        category: String,
        notes: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val newDate = ImportantDate(
            id = "date_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            month = month.coerceIn(1, 12),
            day = day.coerceIn(1, 31),
            category = category.trim().ifBlank { "Milestone" },
            notes = notes.trim()
        )
        repository.updateProfile { current ->
            current.copy(importantDates = current.importantDates + newDate)
        }
        triggerCelebration(
            title = "Saved $cleanTitle",
            subtitle = "You'll get a heads-up before the day arrives."
        )
    }

    fun removeImportantDate(id: String) {
        repository.updateProfile { current ->
            current.copy(importantDates = current.importantDates.filterNot { it.id == id })
        }
    }

    fun addCheckIn(moodTag: String, note: String) {
        val entry = CycleCheckIn(
            dateIso = LocalDate.now().toString(),
            moodTag = moodTag,
            note = note.trim()
        )
        repository.updateProfile { current ->
            current.copy(
                checkIns = (listOf(entry) + current.checkIns).take(60)
            )
        }
        triggerCelebration(
            title = "Check-in saved",
            subtitle = "Noting patterns helps you anticipate what she loves."
        )
    }

    fun updateSettings(
        partnerName: String,
        cycleLength: Int,
        periodDuration: Int,
        showFertileWindow: Boolean,
        discreetMode: Boolean,
        remindersEnabled: Boolean
    ) {
        repository.updateProfile { current ->
            current.copy(
                partnerName = partnerName.trim().ifBlank { current.partnerName },
                configuredCycleLength = cycleLength.coerceIn(21, 45),
                periodDurationDays = periodDuration.coerceIn(2, 10),
                showFertileWindow = showFertileWindow,
                discreetMode = discreetMode,
                remindersEnabled = remindersEnabled
            )
        }
        ReminderWorker.scheduleDaily(getApplication(), remindersEnabled)
        triggerCelebration(
            title = "Preferences saved",
            subtitle = "Your local profile is up to date."
        )
    }

    fun exportBackupJson(): String = repository.exportJson()

    fun importBackupJson(rawJson: String): Boolean {
        val result = repository.importJson(rawJson)
        if (result.isSuccess) {
            triggerCelebration(
                title = "Backup restored",
                subtitle = "Your cycle history and Comfort Kit are loaded."
            )
        }
        return result.isSuccess
    }

    fun notifyCopied(label: String) {
        triggerCelebration(
            title = "Copied to clipboard",
            subtitle = label
        )
    }

    fun dismissCelebration() {
        _celebration.value = null
    }

    private fun triggerCelebration(title: String, subtitle: String) {
        _celebration.value = CelebrationMessage(title, subtitle)
        viewModelScope.launch {
            delay(3400)
            if (_celebration.value?.title == title) {
                _celebration.value = null
            }
        }
    }
}
