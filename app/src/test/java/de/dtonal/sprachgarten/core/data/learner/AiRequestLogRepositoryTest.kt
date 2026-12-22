package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.Instant

/** The request log of the AI functions (doc-12 I11.3). */
internal class AiRequestLogRepositoryTest : LearnerDatabaseTest() {
    private lateinit var log: AiRequestLogRepository
    private val t0 = Instant.parse("2026-12-22T10:00:00Z")

    @Before
    fun createRepository() {
        log = RoomAiRequestLogRepository(database)
    }

    private fun request(
        requestedAt: Instant = t0,
        outcome: AiRequestOutcome = AiRequestOutcome.SUCCESS,
        rejections: List<AiRejectionRecord> = emptyList(),
    ) = AiRequestRecord(
        requestedAt = requestedAt,
        kind = AiRequestKind.GAP_SENTENCES,
        occasion = AiRequestOccasion.SESSION_END,
        language = "es",
        model = "fake",
        effort = "none",
        promptVersion = 1,
        formatVersion = 1,
        inputTokens = 1200,
        outputTokens = 300,
        durationMillis = 4200,
        outcome = outcome,
        delivered = 4,
        accepted = 4 - rejections.size,
        rejections = rejections,
    )

    @Test
    fun `every field of a request and its rejections is stored`() =
        runTest {
            val rejections =
                listOf(
                    AiRejectionRecord(
                        AiRejectReason.UNKNOWN_WORD,
                        AiTarget(AiTargetKind.ENTRY, "es-000110"),
                        "Mi [[casa]] es enorme.",
                    ),
                    AiRejectionRecord(
                        AiRejectReason.CONTRAST_FORM,
                        AiTarget(AiTargetKind.UNIT, "es.verb.ser-estar-adj"),
                        "x",
                    ),
                    AiRejectionRecord(AiRejectReason.SCHEMA),
                )
            val full = request(rejections = rejections)

            val stored = log.record(full)

            assertEquals(full.copy(id = stored.id), stored)
            assertEquals(listOf(stored), log.since(t0))
        }

    @Test
    fun `a failed request is stored without answer data`() =
        runTest {
            val failed =
                request(outcome = AiRequestOutcome.TIMEOUT).copy(
                    model = null,
                    effort = null,
                    inputTokens = null,
                    outputTokens = null,
                    durationMillis = null,
                    delivered = 0,
                    accepted = 0,
                )

            assertEquals(listOf(log.record(failed)), log.since(t0))
        }

    @Test
    fun `since returns the requests from the given time on, oldest first`() =
        runTest {
            log.record(request(requestedAt = t0.minusSeconds(1)))
            val second = log.record(request(requestedAt = t0))
            val third = log.record(request(requestedAt = t0.plusSeconds(60)))

            assertEquals(listOf(second, third), log.since(t0))
        }

    @Test
    fun `errors that stop a request before sending have no outcome`() {
        assertNull(AiRequestOutcome.of(AiError.NO_KEY))
        assertNull(AiRequestOutcome.of(AiError.DAILY_LIMIT_REACHED))
        assertEquals(AiRequestOutcome.INVALID_FORMAT, AiRequestOutcome.of(AiError.INVALID_RESPONSE))
        assertEquals(AiRequestOutcome.RATE_LIMITED, AiRequestOutcome.of(AiError.RATE_LIMITED))
    }
}
