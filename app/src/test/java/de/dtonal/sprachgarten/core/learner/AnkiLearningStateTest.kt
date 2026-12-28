package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnkiCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.FsrsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

/** Every row of the table in doc-4 R2.1, in both directions of a note (SG-81.2). */
internal class AnkiLearningStateTest {
    private val now = Instant.parse("2026-12-28T10:00:00Z")
    private val lastReview = now.minus(Duration.ofDays(5))
    private val scheduler = FsrsScheduler()
    private val state = AnkiLearningState(LadderRules.DEFAULT, scheduler)

    private fun card(
        ord: Int,
        type: Int,
        interval: Int = 0,
        lapses: Int = 0,
        factor: Int = 2500,
        stability: Double? = null,
        difficulty: Double? = null,
        reviewed: Instant? = lastReview,
    ) = AnkiCard(
        noteId = 1,
        ord = ord,
        deckId = 1,
        type = type,
        queue = type,
        intervalDays = interval,
        reps = 5,
        lapses = lapses,
        sm2Factor = factor,
        lastReviewSeconds = reviewed?.epochSecond,
        fsrsStability = stability,
        fsrsDifficulty = difficulty,
    )

    private fun progress(takeover: AnkiTakeover) = takeover as AnkiTakeover.Progress

    @Test
    fun `recall card learned with a long interval gives stage 3 from the recall card`() {
        // Spanish in field 0: ord 0 recognises, ord 1 recalls.
        val recall = card(ord = 1, type = 2, interval = 21, stability = 30.0, difficulty = 4.0)
        val result = progress(state.takeover(listOf(card(ord = 0, type = 2, interval = 60), recall), 0, now))

        assertEquals(3, result.stage)
        assertEquals(recall, result.source)
        assertFalse(result.estimated)
        assertEquals(30.0, result.card.stability!!, 0.0)
        assertEquals(4.0, result.card.difficulty!!, 0.0)
        assertEquals(FsrsState.REVIEW, result.card.state)
        assertEquals(lastReview, result.card.lastReview)
    }

    @Test
    fun `with Spanish at the back the cards swap their role`() {
        val recall = card(ord = 0, type = 3, interval = 40)
        val result = progress(state.takeover(listOf(recall, card(ord = 1, type = 0)), 1, now))

        assertEquals(3, result.stage)
        assertEquals(recall, result.source)
    }

    @Test
    fun `recall card learned with a shorter interval gives stage 2 from the recall card`() {
        val recall = card(ord = 1, type = 2, interval = 20)
        val result = progress(state.takeover(listOf(card(ord = 0, type = 2, interval = 90), recall), 0, now))

        assertEquals(2, result.stage)
        assertEquals(recall, result.source)
    }

    @Test
    fun `only the recognition card learned gives stage 2 from it`() {
        val recognition = card(ord = 1, type = 2, interval = 50)
        val result = progress(state.takeover(listOf(card(ord = 0, type = 1), recognition), 1, now))

        assertEquals(2, result.stage)
        assertEquals(recognition, result.source)
    }

    @Test
    fun `no card learned reserves the word`() {
        assertEquals(AnkiTakeover.Reserve, state.takeover(listOf(card(0, type = 0), card(1, type = 1)), 0, now))
        assertEquals(AnkiTakeover.Reserve, state.takeover(emptyList(), 0, now))
    }

    @Test
    fun `without FSRS values the state is estimated from SM-2`() {
        val result = progress(state.takeover(listOf(card(ord = 1, type = 2, interval = 10, factor = 2300)), 0, now))

        val (stability, difficulty) = scheduler.memoryStateFromSm2(2.3, 10.0)
        assertTrue(result.estimated)
        assertEquals(stability, result.card.stability!!, 1e-9)
        assertEquals(difficulty, result.card.difficulty!!, 1e-9)
    }

    @Test
    fun `due one interval after the last review`() {
        val result =
            progress(
                state.takeover(
                    listOf(card(ord = 1, type = 2, interval = 10, stability = 10.0, difficulty = 5.0)),
                    0,
                    now,
                ),
            )

        assertEquals(lastReview.plus(Duration.ofDays(10)), result.card.due)
    }

    @Test
    fun `without a review time the word is due from the takeover`() {
        val result = progress(state.takeover(listOf(card(ord = 1, type = 2, interval = 10, reviewed = null)), 0, now))

        assertEquals(now, result.card.due)
        assertEquals(now, result.card.lastReview)
    }

    @Test
    fun `a card without stored ease starts from SM-2's default ease`() {
        val result = progress(state.takeover(listOf(card(ord = 1, type = 2, interval = 10, factor = 0)), 0, now))

        assertEquals(scheduler.memoryStateFromSm2(2.5, 10.0).second, result.card.difficulty!!, 1e-9)
    }
}
