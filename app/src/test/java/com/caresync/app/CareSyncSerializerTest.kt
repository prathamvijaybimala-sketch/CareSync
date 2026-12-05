package com.caresync.app

import com.caresync.app.data.CareSyncSerializer
import com.caresync.app.domain.ComfortItem
import com.caresync.app.domain.CycleCheckIn
import com.caresync.app.domain.ImportantDate
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.domain.PlayRating
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class CareSyncSerializerTest {

    @Test
    fun roundTripsFullPartnerProfileCleanly() {
        val original = PartnerProfile(
            partnerName = "Maya",
            lastPeriodStartIso = "2026-11-12",
            configuredCycleLength = 30,
            periodDurationDays = 6,
            periodStartHistory = listOf("2026-09-14", "2026-10-13", "2026-11-12"),
            showFertileWindow = false,
            discreetMode = true,
            remindersEnabled = true,
            onboardingCompleted = true,
            completedPlayDates = listOf("2026-11-15", "2026-11-16"),
            completedPlayIdsToday = listOf("m_warm_kit"),
            lastActiveDateIso = "2026-11-16",
            playRatings = mapOf("m_warm_kit" to PlayRating.LOVED, "m_back_rub" to PlayRating.SKIPPED),
            comfortKit = listOf(
                ComfortItem("c1", "Snack", "Hazelnut Dark Chocolate", "From the corner bakery")
            ),
            importantDates = listOf(
                ImportantDate("d1", "Our Anniversary", 2, 14, "Anniversary", "Book window table")
            ),
            checkIns = listOf(
                CycleCheckIn("2026-11-16", "Cozy", "Brought warm tea and watched a movie")
            )
        )

        val json = CareSyncSerializer.toJson(original)
        val restored = CareSyncSerializer.fromJson(json)

        assertEquals(original.partnerName, restored.partnerName)
        assertEquals(original.lastPeriodStartIso, restored.lastPeriodStartIso)
        assertEquals(original.configuredCycleLength, restored.configuredCycleLength)
        assertEquals(original.periodDurationDays, restored.periodDurationDays)
        assertEquals(original.periodStartHistory, restored.periodStartHistory)
        assertEquals(original.showFertileWindow, restored.showFertileWindow)
        assertEquals(original.discreetMode, restored.discreetMode)
        assertEquals(original.onboardingCompleted, restored.onboardingCompleted)
        assertEquals(original.playRatings, restored.playRatings)
        assertEquals(original.comfortKit, restored.comfortKit)
        assertEquals(original.importantDates, restored.importantDates)
        assertEquals(original.checkIns, restored.checkIns)
        assertEquals(1, JSONObject(json).getInt("schemaVersion"))
    }
}
