package com.caresync.app

import com.caresync.app.domain.CyclePhase
import com.caresync.app.domain.PartnerContentLibrary
import com.caresync.app.domain.PlayRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PartnerContentLibraryTest {

    @Test
    fun everyPhaseHasCompletePlaybookPlaysScriptsAndDateIdeas() {
        CyclePhase.entries.forEach { phase ->
            val plays = PartnerContentLibrary.playsForPhase(phase)
            val playbook = PartnerContentLibrary.playbookFor(phase)
            val scripts = PartnerContentLibrary.scriptsFor(phase)
            val dates = PartnerContentLibrary.dateIdeasFor(phase)

            assertTrue("Expected plays for $phase", plays.size >= 4)
            assertTrue("Expected feelings for $phase", playbook.whatSheMayFeel.isNotEmpty())
            assertTrue("Expected best moves for $phase", playbook.bestMoves.isNotEmpty())
            assertTrue("Expected avoid items for $phase", playbook.avoidList.isNotEmpty())
            assertTrue("Expected scripts for $phase", scripts.size >= 2)
            assertTrue("Expected date ideas for $phase", dates.size >= 2)
            assertNotEquals(phase.displayName, phase.discreetName)
        }
    }

    @Test
    fun lovedPlaysRankFirstAndSkippedPlaysRankLast() {
        val ratings = mapOf(
            "m_back_rub" to PlayRating.LOVED,
            "m_warm_kit" to PlayRating.SKIPPED
        )
        val ranked = PartnerContentLibrary.playsForPhase(CyclePhase.MENSTRUAL, ratings)

        assertEquals("m_back_rub", ranked.first().id)
        assertEquals("m_warm_kit", ranked.last().id)

        val featured = PartnerContentLibrary.featuredPlayForDate(
            CyclePhase.MENSTRUAL,
            LocalDate.of(2026, 7, 4),
            ratings
        )
        assertNotEquals("m_warm_kit", featured.id)
    }
}
