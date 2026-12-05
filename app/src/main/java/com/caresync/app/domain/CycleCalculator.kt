package com.caresync.app.domain

import java.time.LocalDate
import java.time.Year
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

object CycleCalculator {

    private const val MIN_CYCLE_LENGTH = 21
    private const val MAX_CYCLE_LENGTH = 45
    private const val MIN_PERIOD_DURATION = 2
    private const val MAX_PERIOD_DURATION = 10

    fun parseLocalDateOrDefault(iso: String, fallback: LocalDate = LocalDate.now()): LocalDate {
        return try {
            LocalDate.parse(iso)
        } catch (_: Exception) {
            fallback
        }
    }

    fun latestPeriodStart(profile: PartnerProfile, fallback: LocalDate = LocalDate.now()): LocalDate {
        val parsedHistory = profile.periodStartHistory
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
        val configured = parseLocalDateOrDefault(profile.lastPeriodStartIso, fallback)
        return (parsedHistory + configured).maxOrNull() ?: configured
    }

    /**
     * Dynamically adapts cycle length from recorded period starts when >= 2 valid logs exist,
     * ignoring obvious missed-log gaps (> 60 days) and clamping to healthy biological bounds.
     */
    fun computeEffectiveCycleLength(profile: PartnerProfile): Int {
        val sortedDates = profile.periodStartHistory
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .distinct()
            .sorted()

        if (sortedDates.size < 2) {
            return profile.configuredCycleLength.coerceIn(MIN_CYCLE_LENGTH, MAX_CYCLE_LENGTH)
        }

        val validIntervals = sortedDates.zipWithNext { prev, next ->
            ChronoUnit.DAYS.between(prev, next).toInt()
        }.filter { it in MIN_CYCLE_LENGTH..60 }
            .takeLast(6)

        if (validIntervals.isEmpty()) {
            return profile.configuredCycleLength.coerceIn(MIN_CYCLE_LENGTH, MAX_CYCLE_LENGTH)
        }

        return validIntervals.average().roundToInt().coerceIn(MIN_CYCLE_LENGTH, MAX_CYCLE_LENGTH)
    }

    fun snapshotForDate(profile: PartnerProfile, targetDate: LocalDate): CycleSnapshot {
        val anchor = latestPeriodStart(profile, targetDate)
        val cycleLen = computeEffectiveCycleLength(profile)
        val periodLen = profile.periodDurationDays.coerceIn(MIN_PERIOD_DURATION, MAX_PERIOD_DURATION)

        val diffDays = ChronoUnit.DAYS.between(anchor, targetDate).toInt()
        val zeroBasedDay = ((diffDays % cycleLen) + cycleLen) % cycleLen
        val cycleDay = zeroBasedDay + 1

        val ovulationDay = (cycleLen - 14).coerceIn(periodLen + 2, cycleLen - 6)
        val fertileStart = (ovulationDay - 4).coerceAtLeast(periodLen + 1)
        val fertileEnd = (ovulationDay + 1).coerceAtMost(cycleLen - 1)
        val pmsStart = (cycleLen - 5).coerceAtLeast(ovulationDay + 2)

        val phase = when {
            cycleDay <= periodLen -> CyclePhase.MENSTRUAL
            cycleDay in (ovulationDay - 1)..(ovulationDay + 1) -> CyclePhase.OVULATION
            cycleDay < ovulationDay - 1 -> CyclePhase.FOLLICULAR
            else -> CyclePhase.LUTEAL
        }

        val isPmsWindow = cycleDay >= pmsStart
        val isFertileWindow = cycleDay in fertileStart..fertileEnd
        val isOvulationDay = cycleDay == ovulationDay

        val daysUntilNextPeriod = cycleLen - zeroBasedDay
        val nextPeriodStart = targetDate.plusDays(daysUntilNextPeriod.toLong())

        val daysUntilPms = when {
            isPmsWindow -> 0
            cycleDay < pmsStart -> pmsStart - cycleDay
            else -> (cycleLen - cycleDay) + pmsStart
        }

        val ovulationDate = targetDate.plusDays((ovulationDay - cycleDay).toLong())

        val phaseProgress = when (phase) {
            CyclePhase.MENSTRUAL -> cycleDay.toFloat() / periodLen.toFloat()
            CyclePhase.FOLLICULAR -> {
                val span = ((ovulationDay - 2) - periodLen).coerceAtLeast(1)
                ((cycleDay - periodLen).coerceAtLeast(1)).toFloat() / span.toFloat()
            }
            CyclePhase.OVULATION -> {
                ((cycleDay - (ovulationDay - 2)).coerceIn(1, 3)).toFloat() / 3f
            }
            CyclePhase.LUTEAL -> {
                val lutealStart = ovulationDay + 1
                val span = (cycleLen - lutealStart).coerceAtLeast(1)
                ((cycleDay - lutealStart).coerceAtLeast(1)).toFloat() / span.toFloat()
            }
        }.coerceIn(0f, 1f)

        val cycleProgress = (cycleDay.toFloat() / cycleLen.toFloat()).coerceIn(0f, 1f)

        val (dateScore, dateVerdict) = when {
            phase == CyclePhase.FOLLICULAR -> 5 to "Great energy for a new restaurant, outing, or weekend plan."
            phase == CyclePhase.OVULATION -> 5 to "Peak social glow — ideal for a dressed-up date night or trip."
            phase == CyclePhase.LUTEAL && !isPmsWindow -> 4 to "Steady cozy pace — relaxed dinner or scenic walk works great."
            phase == CyclePhase.LUTEAL && isPmsWindow -> 2 to "Low-pressure comfort night — stay in with her favorite takeout."
            else -> 2 to "Rest comes first — cozy movie, warm drink, zero schedule pressure."
        }

        return CycleSnapshot(
            date = targetDate,
            cycleDay = cycleDay,
            effectiveCycleLength = cycleLen,
            periodDuration = periodLen,
            phase = phase,
            isPmsWindow = isPmsWindow,
            isFertileWindow = isFertileWindow,
            isOvulationDay = isOvulationDay,
            daysUntilNextPeriod = daysUntilNextPeriod,
            daysUntilPms = daysUntilPms,
            nextPeriodStart = nextPeriodStart,
            ovulationDate = ovulationDate,
            phaseProgress = phaseProgress,
            cycleProgress = cycleProgress,
            dateNightScore = dateScore,
            dateNightVerdict = dateVerdict
        )
    }

    fun daysUntilImportantDate(date: ImportantDate, today: LocalDate): Int {
        val safeMonth = date.month.coerceIn(1, 12)
        fun dateInYear(year: Int): LocalDate {
            val maxDay = java.time.Month.of(safeMonth).length(Year.isLeap(year.toLong()))
            val safeDay = date.day.coerceIn(1, maxDay)
            return LocalDate.of(year, safeMonth, safeDay)
        }

        val thisYear = dateInYear(today.year)
        val nextOccurrence = if (!thisYear.isBefore(today)) thisYear else dateInYear(today.year + 1)
        return ChronoUnit.DAYS.between(today, nextOccurrence).toInt()
    }

    fun computeSupportStreak(completedDatesIso: List<String>, today: LocalDate): Int {
        val dates = completedDatesIso
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .toSet()

        if (dates.isEmpty()) return 0

        var cursor = if (today in dates) today else today.minusDays(1)
        if (cursor !in dates) return 0

        var streak = 0
        while (cursor in dates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun isLoggedPeriodStart(profile: PartnerProfile, date: LocalDate): Boolean {
        val iso = date.toString()
        return profile.lastPeriodStartIso == iso || profile.periodStartHistory.contains(iso)
    }
}
