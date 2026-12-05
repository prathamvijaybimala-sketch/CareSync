package com.caresync.app.domain

import java.time.LocalDate

enum class CyclePhase(
    val displayName: String,
    val discreetName: String,
    val shortLabel: String,
    val energyLabel: String,
    val moodForecast: String,
    val supportHeadline: String
) {
    MENSTRUAL(
        displayName = "Menstrual Phase",
        discreetName = "Rest & Recharge",
        shortLabel = "Rest",
        energyLabel = "Low & Restorative",
        moodForecast = "Craving warmth, comfort, and low-pressure quiet time",
        supportHeadline = "Take chores off her plate and keep comfort close."
    ),
    FOLLICULAR(
        displayName = "Follicular Phase",
        discreetName = "Fresh Momentum",
        shortLabel = "Rising",
        energyLabel = "Rising & Curious",
        moodForecast = "Upbeat, playful, and open to trying something new",
        supportHeadline = "Great window to plan fun outings or start a shared project."
    ),
    OVULATION(
        displayName = "Ovulation Window",
        discreetName = "Peak Glow",
        shortLabel = "Peak",
        energyLabel = "Peak Social & Warm",
        moodForecast = "Confident, affectionate, and socially energized",
        supportHeadline = "Lean into quality time, compliments, and date night."
    ),
    LUTEAL(
        displayName = "Luteal Phase",
        discreetName = "Gentle Care",
        shortLabel = "Unwind",
        energyLabel = "Winding Down",
        moodForecast = "More sensitive to stress; appreciates patience and reassurance",
        supportHeadline = "Lead with warmth, validate feelings, and lower friction."
    );

    fun title(discreetMode: Boolean): String = if (discreetMode) discreetName else displayName
}

enum class PlayCategory(val label: String) {
    GESTURE("Thoughtful Move"),
    COMMUNICATION("Check-In"),
    COMFORT("Comfort Kit"),
    DATE_NIGHT("Date Idea"),
    PLANNING("Heads Up")
}

enum class PlayRating {
    NONE,
    LOVED,
    SKIPPED
}

data class DailyPlay(
    val id: String,
    val phase: CyclePhase,
    val title: String,
    val subtitle: String,
    val detail: String,
    val category: PlayCategory,
    val estimatedMinutes: Int,
    val sampleScript: String? = null
)

data class CareScript(
    val id: String,
    val phase: CyclePhase,
    val situation: String,
    val message: String,
    val whyItWorks: String
)

data class DateIdea(
    val id: String,
    val phase: CyclePhase,
    val title: String,
    val description: String,
    val budgetTag: String,
    val energyTag: String
)

data class PhasePlaybook(
    val phase: CyclePhase,
    val overview: String,
    val whatSheMayFeel: List<String>,
    val bestMoves: List<String>,
    val avoidList: List<String>,
    val stockUpChecklist: List<String>
)

data class ComfortItem(
    val id: String,
    val category: String,
    val label: String,
    val note: String = ""
)

data class ImportantDate(
    val id: String,
    val title: String,
    val month: Int,
    val day: Int,
    val category: String,
    val notes: String = ""
)

data class CycleCheckIn(
    val dateIso: String,
    val moodTag: String,
    val note: String
)

data class PartnerProfile(
    val partnerName: String = "Her",
    val lastPeriodStartIso: String = LocalDate.now().minusDays(10).toString(),
    val configuredCycleLength: Int = 28,
    val periodDurationDays: Int = 5,
    val periodStartHistory: List<String> = emptyList(),
    val showFertileWindow: Boolean = true,
    val discreetMode: Boolean = false,
    val remindersEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val completedPlayDates: List<String> = emptyList(),
    val completedPlayIdsToday: List<String> = emptyList(),
    val lastActiveDateIso: String = "",
    val playRatings: Map<String, PlayRating> = emptyMap(),
    val comfortKit: List<ComfortItem> = emptyList(),
    val importantDates: List<ImportantDate> = emptyList(),
    val checkIns: List<CycleCheckIn> = emptyList()
)

data class CycleSnapshot(
    val date: LocalDate,
    val cycleDay: Int,
    val effectiveCycleLength: Int,
    val periodDuration: Int,
    val phase: CyclePhase,
    val isPmsWindow: Boolean,
    val isFertileWindow: Boolean,
    val isOvulationDay: Boolean,
    val daysUntilNextPeriod: Int,
    val daysUntilPms: Int,
    val nextPeriodStart: LocalDate,
    val ovulationDate: LocalDate,
    val phaseProgress: Float,
    val cycleProgress: Float,
    val dateNightScore: Int,
    val dateNightVerdict: String
)
