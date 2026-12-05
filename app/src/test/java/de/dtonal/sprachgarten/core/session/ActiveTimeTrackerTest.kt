package de.dtonal.sprachgarten.core.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class ActiveTimeTrackerTest {
    private val rules = SessionRules.DEFAULT

    @Test
    fun `time in the background does not count`() {
        val tracker = ActiveTimeTracker(NOW, rules)

        tracker.onBackground(NOW.plusSeconds(60))
        assertTrue(tracker.onForeground(NOW.plusSeconds(360)))

        assertEquals(90_000L, tracker.activeMillis(NOW.plusSeconds(390)))
        assertTrue(tracker.isInForeground)
    }

    @Test
    fun `more than 10 minutes in the background end the session`() {
        val tracker = ActiveTimeTracker(NOW, rules)

        tracker.onBackground(NOW.plusSeconds(60))

        assertFalse(tracker.onForeground(NOW.plusSeconds(60 + 601)))
        assertEquals(60_000L, tracker.activeMillis(NOW.plusSeconds(2_000)))
    }

    @Test
    fun `exactly 10 minutes in the background are still allowed`() {
        val tracker = ActiveTimeTracker(NOW, rules)

        tracker.onBackground(NOW)

        assertTrue(tracker.onForeground(NOW.plusSeconds(600)))
    }

    @Test
    fun `learning day starts at 4 o'clock local time`() {
        val berlin = ZoneId.of("Europe/Berlin")
        val dayStart = java.time.Instant.parse("2026-12-03T03:00:00Z")

        // 10:00 local time belongs to the same day.
        assertEquals(dayStart, LearningDay.start(NOW, berlin, 4))
        // 01:30 local time on the next day still belongs to the previous learning day.
        assertEquals(dayStart, LearningDay.start(java.time.Instant.parse("2026-12-04T00:30:00Z"), berlin, 4))
        // 04:00 local time starts the next one.
        assertEquals(
            dayStart.plusSeconds(86_400),
            LearningDay.start(java.time.Instant.parse("2026-12-04T03:00:00Z"), berlin, 4),
        )
    }
}
