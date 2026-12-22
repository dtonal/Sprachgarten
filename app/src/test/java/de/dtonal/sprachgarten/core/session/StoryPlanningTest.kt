package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.FsrsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration

class StoryPlanningTest {
    private val required = listOf("es.satz.aussage", "es.praes.ar")

    @Test
    fun `reading unlocks with enough known words and the units for simple sentences`() {
        val unlock = ReadingUnlock.of(150, required, required, required.toSet(), unlockedBefore = false)

        assertTrue(unlock.unlocked)
        assertEquals(emptyList<String>(), unlock.missingUnits)
    }

    @Test
    fun `too few known words keep reading locked and show the progress`() {
        val unlock = ReadingUnlock.of(87, required, required, required.toSet(), unlockedBefore = false)

        assertFalse(unlock.unlocked)
        assertEquals(87, unlock.knownWords)
        assertEquals(150, unlock.minKnownWords)
    }

    @Test
    fun `a missing unit keeps reading locked and is named`() {
        val unlock = ReadingUnlock.of(400, required, required, setOf("es.satz.aussage"), unlockedBefore = false)

        assertFalse(unlock.unlocked)
        assertEquals(listOf("es.praes.ar"), unlock.missingUnits)
    }

    @Test
    fun `units the lexicon does not have are not required`() {
        val withoutUnits = ReadingUnlock.of(150, required, emptyList(), emptySet(), unlockedBefore = false)
        val partly =
            ReadingUnlock.of(
                150,
                required,
                listOf("es.praes.ar"),
                setOf("es.praes.ar"),
                unlockedBefore = false,
            )

        assertTrue(withoutUnits.unlocked)
        assertTrue(partly.unlocked)
    }

    @Test
    fun `once unlocked reading stays open below the threshold`() {
        val unlock = ReadingUnlock.of(20, required, required, emptySet(), unlockedBefore = true)

        assertTrue(unlock.unlocked)
        assertEquals(emptyList<String>(), unlock.missingUnits)
    }

    @Test
    fun `target words are entries in training from stage 2 with the lowest recall first`() {
        val scheduler = FsrsScheduler()
        val progress =
            listOf(
                reviewed("a", stage = 2, stabilityDays = 10.0),
                reviewed("b", stage = 3, stabilityDays = 1.0),
                reviewed("c", stage = 1, stabilityDays = 0.5),
                reviewed("d", stage = 4, stabilityDays = 5.0, status = LearningStatus.MASTERED),
                reviewed("e", stage = 4, stabilityDays = 3.0),
            )

        val targets = StoryTargetWords(scheduler).select(progress, recentTargets = emptySet(), now = NOW)

        assertEquals(listOf("b", "e", "a"), targets)
    }

    @Test
    fun `target words skip those of the latest stories and stop at the configured number`() {
        val scheduler = FsrsScheduler()
        val progress = (1..8).map { reviewed("w$it", stage = 2, stabilityDays = it.toDouble()) }

        val targets = StoryTargetWords(scheduler).select(progress, recentTargets = setOf("w1", "w2"), now = NOW)

        assertEquals(listOf("w3", "w4", "w5", "w6", "w7"), targets)
    }

    private fun reviewed(
        id: String,
        stage: Int,
        stabilityDays: Double,
        status: LearningStatus = LearningStatus.IN_TRAINING,
    ) = EntryProgress(
        id,
        stage,
        status,
        FsrsCard(
            state = FsrsState.REVIEW,
            step = null,
            stability = stabilityDays,
            difficulty = 5.0,
            due = NOW,
            lastReview = NOW.minus(Duration.ofDays(3)),
        ),
    )
}
