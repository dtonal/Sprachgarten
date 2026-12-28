package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** Spreading words due at once after a takeover (doc-8 S4.5, SG-81.2). */
internal class AnkiDueSpreaderTest {
    private val zone = ZoneId.of("Europe/Berlin")
    private val now = Instant.parse("2026-12-28T10:00:00Z")
    private val scheduler = FsrsScheduler()
    private val spreader = AnkiDueSpreader(SessionRules(ankiImportDuePerDay = 2), scheduler)

    /** Due now; a longer overdue time means a lower retrievability. */
    private fun overdue(days: Long) =
        scheduler.takenOver(stability = 5.0, difficulty = 5.0, lastReview = now.minus(Duration.ofDays(5 + days)))

    private val tomorrow = Instant.parse("2026-12-29T03:00:00Z") // 04:00 in Berlin

    @Test
    fun `up to the limit nothing moves`() {
        assertEquals(
            emptyMap<String, Instant>(),
            spreader.spread(mapOf("a" to overdue(1), "b" to overdue(2)), now, zone),
        )
    }

    @Test
    fun `the least likely remembered stay due, the rest move by learning day`() {
        val cards = (1..7L).associate { "e$it" to overdue(it) }

        val moved = spreader.spread(cards, now, zone)

        // e7 and e6 are the most overdue and stay due today.
        assertEquals(setOf("e1", "e2", "e3", "e4", "e5"), moved.keys)
        assertEquals(tomorrow, moved["e5"])
        assertEquals(tomorrow, moved["e4"])
        assertEquals(tomorrow.plus(Duration.ofDays(1)), moved["e3"])
        assertEquals(tomorrow.plus(Duration.ofDays(1)), moved["e2"])
        assertEquals(tomorrow.plus(Duration.ofDays(2)), moved["e1"])
    }

    @Test
    fun `words due later are neither counted nor moved`() {
        val later: FsrsCard = scheduler.takenOver(stability = 30.0, difficulty = 5.0, lastReview = now)
        val cards = mapOf("a" to overdue(1), "b" to overdue(2), "later1" to later, "later2" to later)

        assertEquals(emptyMap<String, Instant>(), spreader.spread(cards, now, zone))
    }
}
