package com.caresync.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.caresync.app.data.CareSyncRepository
import com.caresync.app.domain.ComfortItem
import com.caresync.app.domain.CycleCalculator
import com.caresync.app.domain.CycleCheckIn
import com.caresync.app.domain.CycleSnapshot
import com.caresync.app.domain.DailyPlay
import com.caresync.app.domain.ImportantDate
import com.caresync.app.domain.PartnerContentLibrary
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.domain.PlayRating
import com.caresync.app.notifications.ReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.viewModelScope
import java.time.LocalDate
import java.util.UUID

data class CelebrationState(
    val title: String,
    val subtitle: String
)

data class CareSyncUiState(
    val profile: PartnerProfile,
    val today: LocalDate,
    val todaySnapshot: CycleSnapshot,
    val featuredPlay: DailyPlay,
    val phasePlays: List<DailyPlay>,
    val supportStreak: Int,
    val celebration: CelebrationState?
)

class CareSyncViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CareSyncRepository(application)
    private val _celebration = MutableStateFlow<CelebrationState?>(null)
    val celebration: StateFlow<CelebrationState?> = _celebration.asStateFlow()

    val uiState: StateFlow<CareSyncUiState> = combine(
        repository.profile,
        _celebration
    ) { profile, celebrationState ->
        val today = LocalDate.now()
        val syncedProfile = if (profile.lastActiveDateIso != today.toString()) {
            profile.copy(completedPlayIdsToday = emptyList(), lastActiveDateIso = today.toString())
        } else {
            profile
        }
        val snapshot = CycleCalculator.snapshotForDate(syncedProfile, today)
        val featured = PartnerContentLibrary.featuredPlayForDate(
            phase = snapshot.phase,
            date = today,
            ratings = syncedProfile.playRatings
        )
        val phasePlays = PartnerContentLibrary.playsForPhase(snapshot.phase, syncedProfile.playRatings)
        val streak = CycleCalculator.computeSupportStreak(syncedProfile.completedPlayDates, today)

        CareSyncUiState(
            profile = syncedProfile,
            today = today,
            todaySnapshot = snapshot,
            featuredPlay = featured,
            phasePlays = phasePlays,
            supportStreak = streak,
            celebration = celebrationState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildInitialState(repository.profile.value)
    )

    private fun buildInitialState(profile: PartnerProfile): CareSyncUiState {
        val today = LocalDate.now()
        val snapshot = CycleCalculator.snapshotForDate(profile, today)
        return CareSyncUiState(
            profile = profile,
            today = today,
            todaySnapshot = snapshot,
            featuredPlay = PartnerContentLibrary.featuredPlayForDate(snapshot.phase, today, profile.playRatings),
            phasePlays = PartnerContentLibrary.playsForPhase(snapshot.phase, profile.playRatings),
            supportStreak = CycleCalculator.computeSupportStreak(profile.completedPlayDates, today),
            celebration = null
        )
    }

    fun completeOnboarding(
        partnerName: String,
        lastPeriodStart: LocalDate,
        cycleLength: Int,
        periodDuration: Int,
        selectedComfortItems: List<ComfortItem>
    ) {
        val cleanName = partnerName.trim().ifBlank { "Her" }
        val iso = lastPeriodStart.toString()
        repository.updateProfile { current ->
            current.copy(
                partnerName = cleanName,
                lastPeriodStartIso = iso,
                configuredCycleLength = cycleLength.coerceIn(21, 45),
                periodDurationDays = periodDuration.coerceIn(2, 10),
                periodStartHistory = (current.periodStartHistory + iso).distinct().sorted(),
                comfortKit = selectedComfortItems.ifEmpty { PartnerContentLibrary.comfortPresets.take(3) },
                onboardingCompleted = true,
                lastActiveDateIso = LocalDate.now().toString()
            )
        }
        ReminderWorker.scheduleDaily(getApplication(), enabled = true)
        _celebration.value = CelebrationState(
            title = "You're already showing up for $cleanName",
            subtitle = "Everything stays 100% private on your phone. We'll keep the timing effortless."
        )
    }

    fun logPeriodStart(date: LocalDate = LocalDate.now()) {
        val iso = date.toString()
        repository.updateProfile { current ->
            val updatedHistory = (current.periodStartHistory + iso).distinct().sorted()
            val newest = updatedHistory.maxOrNull() ?: iso
            current.copy(
                lastPeriodStartIso = newest,
                periodStartHistory = updatedHistory
            )
        }
        _celebration.value = CelebrationState(
            title = "Cycle realigned cleanly",
            subtitle = "Predictions and upcoming support plays are refreshed around $iso."
        )
    }

    fun togglePlayCompleted(play: DailyPlay) {
        val todayIso = LocalDate.now().toString()
        var markedDone = false
        repository.updateProfile { current ->
            val todayDone = if (current.lastActiveDateIso == todayIso) {
                current.completedPlayIdsToday.toMutableList()
            } else {
                mutableListOf()
            }

            if (todayDone.contains(play.id)) {
                todayDone.remove(play.id)
            } else {
                todayDone.add(play.id)
                markedDone = true
            }

            val updatedDates = if (todayDone.isNotEmpty()) {
                (current.completedPlayDates + todayIso).distinct().sorted()
            } else {
                current.completedPlayDates.filterNot { it == todayIso }
            }

            current.copy(
                completedPlayIdsToday = todayDone,
                completedPlayDates = updatedDates,
                lastActiveDateIso = todayIso
            )
        }

        if (markedDone) {
            _celebration.value = CelebrationState(
                title = "Small moves build huge trust",
                subtitle = "Completed \"${play.title}\". You're the partner who notices before being asked."
            )
        }
    }

    fun ratePlay(playId: String, rating: PlayRating) {
        repository.updateProfile { current ->
            val next = current.playRatings.toMutableMap()
            next[playId] = if (next[playId] == rating) PlayRating.NONE else rating
            current.copy(playRatings = next)
        }
    }

    fun addCheckIn(moodTag: String, note: String) {
        val cleanNote = note.trim()
        val entry = CycleCheckIn(
            dateIso = LocalDate.now().toString(),
            moodTag = moodTag,
            note = cleanNote
        )
        repository.updateProfile { current ->
            current.copy(checkIns = (listOf(entry) + current.checkIns).take(60))
        }
        _celebration.value = CelebrationState(
            title = "Check-in saved",
            subtitle = "Noting what works for ${repository.profile.value.partnerName} makes every cycle smoother."
        )
    }

    fun addComfortItem(category: String, label: String, note: String) {
        val cleanLabel = label.trim()
        if (cleanLabel.isBlank()) return
        repository.updateProfile { current ->
            val exists = current.comfortKit.any { it.label.equals(cleanLabel, ignoreCase = true) }
            if (exists) return@updateProfile current
            val newItem = ComfortItem(
                id = UUID.randomUUID().toString(),
                category = category.trim().ifBlank { "Care" },
                label = cleanLabel,
                note = note.trim()
            )
            current.copy(comfortKit = current.comfortKit + newItem)
        }
    }

    fun removeComfortItem(id: String) {
        repository.updateProfile { current ->
            current.copy(comfortKit = current.comfortKit.filterNot { it.id == id })
        }
    }

    fun addImportantDate(title: String, month: Int, day: Int, category: String, notes: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        repository.updateProfile { current ->
            val item = ImportantDate(
                id = UUID.randomUUID().toString(),
                title = cleanTitle,
                month = month.coerceIn(1, 12),
                day = day.coerceIn(1, 31),
                category = category.ifBlank { "Milestone" },
                notes = notes.trim()
            )
            current.copy(importantDates = current.importantDates + item)
        }
    }

    fun removeImportantDate(id: String) {
        repository.updateProfile { current ->
            current.copy(importantDates = current.importantDates.filterNot { it.id == id })
        }
    }

    fun updatePartnerName(name: String) {
        val clean = name.trim().ifBlank { "Her" }
        repository.updateProfile { it.copy(partnerName = clean) }
    }

    fun updateCycleSettings(cycleLength: Int, periodDuration: Int) {
        repository.updateProfile {
            it.copy(
                configuredCycleLength = cycleLength.coerceIn(21, 45),
                periodDurationDays = periodDuration.coerceIn(2, 10)
            )
        }
    }

    fun setDiscreetMode(enabled: Boolean) {
        repository.updateProfile { it.copy(discreetMode = enabled) }
    }

    fun setShowFertileWindow(enabled: Boolean) {
        repository.updateProfile { it.copy(showFertileWindow = enabled) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        repository.updateProfile { it.copy(remindersEnabled = enabled) }
        ReminderWorker.scheduleDaily(getApplication(), enabled)
    }

    fun exportBackupJson(): String = repository.exportJson()

    fun importBackupJson(rawJson: String): Result<PartnerProfile> {
        val result = repository.importJson(rawJson)
        if (result.isSuccess) {
            _celebration.value = CelebrationState(
                title = "Backup restored",
                subtitle = "All cycle logs, Comfort Kit favorites, and important dates are back."
            )
        }
        return result
    }

    fun dismissCelebration() {
        _celebration.value = null
    }
}
