package com.caresync.app

import com.caresync.app.domain.CycleCalculator
import com.caresync.app.domain.CyclePhase
import com.caresync.app.domain.ImportantDate
import com.caresync.app.domain.PartnerProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CycleCalculatorTest {

    @Test
    fun calculatesAllFourPhasesAcrossStandard28DayCycle() {
        val start = LocalDate.of(2026, 5, 1)
        val profile = PartnerProfile(
            lastPeriodStartIso = start.toString(),
            configuredCycleLength = 28,
            periodDurationDays = 5
        )

        // Day 1 -> Menstrual
        val day1 = CycleCalculator.snapshotForDate(profile, start)
        assertEquals(1, day1.cycleDay)
        assertEquals(CyclePhase.MENSTRUAL, day1.phase)
        assertEquals(28, day1.daysUntilNextPeriod)
        assertFalse(day1.isPmsWindow)

        // Day 5 -> still Menstrual
        val day5 = CycleCalculator.snapshotForDate(profile, start.plusDays(4))
        assertEquals(5, day5.cycleDay)
        assertEquals(CyclePhase.MENSTRUAL, day5.phase)

        // Day 8 -> Follicular
        val day8 = CycleCalculator.snapshotForDate(profile, start.plusDays(7))
        assertEquals(8, day8.cycleDay)
        assertEquals(CyclePhase.FOLLICULAR, day8.phase)
        assertEquals(5, day8.dateNightScore)

        // Day 14 -> Ovulation (28 - 14 = 14)
        val day14 = CycleCalculator.snapshotForDate(profile, start.plusDays(13))
        assertEquals(14, day14.cycleDay)
        assertEquals(CyclePhase.OVULATION, day14.phase)
        assertTrue(day14.isOvulationDay)
        assertTrue(day14.isFertileWindow)

        // Day 25 -> Luteal + PMS window (28 - 5 = 23)
        val day25 = CycleCalculator.snapshotForDate(profile, start.plusDays(24))
        assertEquals(25, day25.cycleDay)
        assertEquals(CyclePhase.LUTEAL, day25.phase)
        assertTrue(day25.isPmsWindow)
        assertEquals(0, day25.daysUntilPms)
        assertEquals(4, day25.daysUntilNextPeriod)
    }

    @Test
    fun wrapsCleanlyIntoFutureAndPastCycles() {
        val start = LocalDate.of(2026, 6, 1)
        val profile = PartnerProfile(
            lastPeriodStartIso = start.toString(),
            configuredCycleLength = 30,
            periodDurationDays = 5
        )

        val nextCycleDay1 = CycleCalculator.snapshotForDate(profile, start.plusDays(30))
        assertEquals(1, nextCycleDay1.cycleDay)
        assertEquals(CyclePhase.MENSTRUAL, nextCycleDay1.phase)

        val previousCycleLastDay = CycleCalculator.snapshotForDate(profile, start.minusDays(1))
        assertEquals(30, previousCycleLastDay.cycleDay)
        assertEquals(CyclePhase.LUTEAL, previousCycleLastDay.phase)
        assertEquals(1, previousCycleLastDay.daysUntilNextPeriod)
    }

    @Test
    fun adaptsEffectiveCycleLengthFromPeriodHistory() {
        val profile = PartnerProfile(
            lastPeriodStartIso = "2026-04-01",
            configuredCycleLength = 28,
            periodStartHistory = listOf(
                "2026-01-01",
                "2026-01-31", // 30 days
                "2026-03-04", // 32 days
                "2026-04-03"  // 30 days -> average 30.67 -> 31
            )
        )

        val effective = CycleCalculator.computeEffectiveCycleLength(profile)
        assertEquals(31, effective)
    }

    @Test
    fun ignoresHugeMissedLogGapsInHistory() {
        val profile = PartnerProfile(
            lastPeriodStartIso = "2026-08-01",
            configuredCycleLength = 29,
            periodStartHistory = listOf(
                "2026-01-01",
                "2026-08-01" // 212 day gap -> missed logs
            )
        )

        assertEquals(29, CycleCalculator.computeEffectiveCycleLength(profile))
    }

    @Test
    fun computesDaysUntilImportantDateAcrossYearBoundary() {
        val today = LocalDate.of(2026, 12, 20)
        val anniversary = ImportantDate(
            id = "anniv",
            title = "Anniversary",
            month = 1,
            day = 5,
            category = "Anniversary"
        )
        assertEquals(16, CycleCalculator.daysUntilImportantDate(anniversary, today))

        val sameDay = ImportantDate(
            id = "today",
            title = "Birthday",
            month = 12,
            day = 20,
            category = "Birthday"
        )
        assertEquals(0, CycleCalculator.daysUntilImportantDate(sameDay, today))
    }

    @Test
    fun computesSupportStreakAccurately() {
        val today = LocalDate.of(2026, 10, 10)
        val dates = listOf(
            "2026-10-08",
            "2026-10-09",
            "2026-10-10"
        )
        assertEquals(3, CycleCalculator.computeSupportStreak(dates, today))

        val streakContinuingFromYesterday = listOf("2026-10-08", "2026-10-09")
        assertEquals(2, CycleCalculator.computeSupportStreak(streakContinuingFromYesterday, today))

        val brokenStreak = listOf("2026-10-06", "2026-10-07")
        assertEquals(0, CycleCalculator.computeSupportStreak(brokenStreak, today))
    }
}
