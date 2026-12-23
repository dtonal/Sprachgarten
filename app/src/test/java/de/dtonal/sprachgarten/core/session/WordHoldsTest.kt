package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.HoldKind
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class WordHoldsTest {
    private val zone = ZoneId.of("Europe/Berlin")
    private val repository = FakeHolds()
    private val holds = WordHolds(repository, SessionRules.DEFAULT, Clock.fixed(NOW, zone))

    @Test
    fun `a pause ends at the start of the learning day after its days`() {
        // NOW is 10:00 in Berlin on 3 December: a week later, at 04:00 local time.
        assertEquals(
            Instant.parse("2026-12-10T03:00:00Z"),
            WordHolds.pauseEnd(NOW, zone, days = 7, dayStartHour = 4),
        )
        // Shortly after midnight still belongs to the previous learning day (doc-8, Begriffe).
        assertEquals(
            Instant.parse("2026-12-10T03:00:00Z"),
            WordHolds.pauseEnd(Instant.parse("2026-12-03T23:30:00Z"), zone, days = 7, dayStartHour = 4),
        )
    }

    @Test
    fun `a pause across the change to summer time still ends at four o'clock local time`() {
        val end = WordHolds.pauseEnd(Instant.parse("2027-03-20T09:00:00Z"), zone, days = 30, dayStartHour = 4)

        assertEquals(4, end.atZone(zone).hour)
        assertEquals("2027-04-19", end.atZone(zone).toLocalDate().toString())
    }

    @Test
    fun `pausing stores a pause with its end, blocking one without`() =
        runTest {
            val paused = holds.pause(esId(1), days = 30)
            val blocked = holds.block(esId(2))

            assertEquals(EntryHold(esId(1), HoldKind.PAUSED, NOW, WordHolds.pauseEnd(NOW, zone, 30, 4)), paused)
            assertEquals(EntryHold(esId(2), HoldKind.BLOCKED, NOW, null), blocked)
            assertEquals(listOf(paused, blocked), holds.active())
        }

    @Test
    fun `blocking a paused word replaces the pause and releasing ends both`() =
        runTest {
            holds.pause(esId(1), days = 7)
            holds.block(esId(1))
            assertEquals(HoldKind.BLOCKED, holds.active().single().kind)

            holds.release(esId(1))

            assertEquals(emptyList<EntryHold>(), holds.active())
        }

    @Test
    fun `only the offered pause lengths are accepted`() =
        runTest {
            assertEquals(listOf(7, 30, 90), holds.pauseDurationsDays)
            val failure = runCatching { holds.pause(esId(1), days = 3) }.exceptionOrNull()
            assertTrue(failure is IllegalArgumentException)
            assertEquals(emptyList<EntryHold>(), holds.active())
        }

    @Test
    fun `a pause is active until its end, a block always`() {
        val pause = EntryHold(esId(1), HoldKind.PAUSED, NOW, NOW.plusSeconds(60))
        assertTrue(pause.isActive(NOW.plusSeconds(59)))
        assertFalse(pause.isActive(NOW.plusSeconds(60)))
        assertTrue(EntryHold(esId(1), HoldKind.BLOCKED, NOW, null).isActive(NOW.plusSeconds(1_000_000_000)))
    }

    @Test
    fun `only a pause has an end, and it ends after it starts`() {
        assertThrows(
            IllegalArgumentException::class.java,
        ) { EntryHold(esId(1), HoldKind.BLOCKED, NOW, NOW.plusSeconds(1)) }
        assertThrows(IllegalArgumentException::class.java) { EntryHold(esId(1), HoldKind.PAUSED, NOW, null) }
        assertThrows(IllegalArgumentException::class.java) { EntryHold(esId(1), HoldKind.PAUSED, NOW, NOW) }
    }
}
