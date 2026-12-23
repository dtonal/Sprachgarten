package de.dtonal.sprachgarten.core.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate

internal class AiRequestQuotaTest {
    private val store = InMemoryQuotaStore()
    private val clock = MutableClock(MORNING)

    @Test
    fun `allows requests up to the daily limit and no more`() {
        val quota = quota(store, clock, limit = 3)

        repeat(3) { assertTrue(quota.tryAcquire(AiRequestKind.STORY)) }

        assertFalse(quota.tryAcquire(AiRequestKind.STORY))
        assertEquals(3, quota.usage().count)
    }

    @Test
    fun `the default limit is 20 requests`() {
        val quota = AiRequestQuota(store, clock, DAY_START_HOUR, AiLimits())

        repeat(20) { assertTrue(quota.tryAcquire(AiRequestKind.STORY)) }

        assertFalse(quota.tryAcquire(AiRequestKind.STORY))
    }

    @Test
    fun `the count starts again with the next learning day`() {
        val quota = quota(store, clock, limit = 1)
        assertTrue(quota.tryAcquire(AiRequestKind.STORY))

        // 02:00 local time still belongs to the learning day that began at 04:00 the day before.
        clock.now = MORNING + Duration.ofHours(16)
        assertFalse(quota.tryAcquire(AiRequestKind.STORY))

        clock.now = MORNING + Duration.ofHours(18)
        assertEquals(0, quota.usage().count)
        assertTrue(quota.tryAcquire(AiRequestKind.STORY))
        assertEquals(AiQuotaRecord(LocalDate.of(2026, 12, 23), 1), store.record)
    }

    @Test
    fun `the count survives a new quota on the same store`() {
        quota(store, clock).tryAcquire(AiRequestKind.STORY)

        assertEquals(1, quota(store, clock).usage().count)
    }

    @Test
    fun `a limit of zero allows no request`() {
        assertFalse(quota(store, clock, limit = 0).tryAcquire(AiRequestKind.STORY))
    }
}
