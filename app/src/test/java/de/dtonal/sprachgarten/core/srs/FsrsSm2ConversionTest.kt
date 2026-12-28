package de.dtonal.sprachgarten.core.srs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import kotlin.math.exp
import kotlin.math.pow

/** Estimate of the FSRS state from SM-2 values, as fsrs-rs `memory_state_from_sm2` (doc-4 R2.1, SG-81.2). */
internal class FsrsSm2ConversionTest {
    private val scheduler = FsrsScheduler()
    private val w = FsrsParameters.DEFAULT

    @Test
    fun `at 90 percent retention the stability is the interval`() {
        assertEquals(10.0, scheduler.memoryStateFromSm2(2.5, 10.0).first, 1e-9)
        assertEquals(120.0, scheduler.memoryStateFromSm2(1.3, 120.0).first, 1e-9)
    }

    @Test
    fun `the difficulty follows the formula of fsrs-rs`() {
        val stability = 10.0
        val expected = 11 - (2.5 - 1) / (exp(w[8]) * stability.pow(-w[9]) * (exp(0.1 * w[10]) - 1))

        assertEquals(expected.coerceIn(1.0, 10.0), scheduler.memoryStateFromSm2(2.5, 10.0).second, 1e-9)
    }

    @Test
    fun `a lower ease gives a higher difficulty, always between 1 and 10`() {
        val easy = scheduler.memoryStateFromSm2(2.8, 30.0).second
        val hard = scheduler.memoryStateFromSm2(1.3, 30.0).second

        assertTrue(hard > easy)
        listOf(1.3, 2.5, 5.0).forEach { ease ->
            listOf(0.0, 1.0, 1000.0).forEach { interval ->
                assertTrue(scheduler.memoryStateFromSm2(ease, interval).second in 1.0..10.0)
            }
        }
    }

    @Test
    fun `an interval of 0 days keeps the smallest stability`() {
        assertEquals(FsrsParameters.STABILITY_MIN, scheduler.memoryStateFromSm2(2.5, 0.0).first, 1e-12)
    }

    @Test
    fun `a card taken over is in review and due one interval after its last review`() {
        val last = Instant.parse("2026-12-01T08:00:00Z")
        val card = scheduler.takenOver(stability = 30.0, difficulty = 12.0, lastReview = last)

        assertEquals(FsrsState.REVIEW, card.state)
        assertEquals(null, card.step)
        assertEquals(10.0, card.difficulty!!, 0.0)
        assertEquals(last.plus(Duration.ofDays(30)), card.due)
        assertEquals(last, scheduler.takenOver(1.0, 5.0, last, dueAt = last).due)
    }
}
