package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.PhotoLessonStatus
import de.dtonal.sprachgarten.core.learner.PhotoPart
import de.dtonal.sprachgarten.core.learner.PhotoRejection
import de.dtonal.sprachgarten.core.learner.ReadingAnswerCounts
import de.dtonal.sprachgarten.core.learner.ReadingPart
import de.dtonal.sprachgarten.core.learner.ReadingRejection
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun `a photo request keeps its counts and rejections without text`() =
        runTest {
            val photo =
                request().copy(
                    kind = AiRequestKind.PHOTO_LESSON,
                    occasion = AiRequestOccasion.ON_DEMAND,
                    photo =
                        AiPhotoRequestDetails(
                            status = PhotoLessonStatus.OK,
                            wordsFromText = 7,
                            wordsFromImage = 3,
                            texts = 2,
                            sentences = 8,
                            sentencesFromPhoto = 1,
                            foundInLexicon = 6,
                            foundOwnWords = 1,
                            ambiguous = 1,
                            notFound = 1,
                            acceptedSentences = 6,
                            rejections =
                                listOf(
                                    PhotoRejection(PhotoPart.WORD, 4, AiRejectReason.SCHEMA),
                                    PhotoRejection(PhotoPart.SENTENCE, 2, AiRejectReason.LOCKED_UNIT),
                                ),
                        ),
                )
            val other = request(requestedAt = t0.plusSeconds(1))

            val stored = log.record(photo)
            val storedOther = log.record(other)

            assertEquals(listOf(photo.copy(id = stored.id), storedOther), log.since(t0))
        }

    @Test
    fun `a photo request without a readable answer has no status`() =
        runTest {
            val retry =
                request(outcome = AiRequestOutcome.INVALID_FORMAT).copy(
                    kind = AiRequestKind.PHOTO_LESSON,
                    occasion = AiRequestOccasion.AUTO_RETRY,
                    photo = AiPhotoRequestDetails(status = null),
                )

            assertEquals(listOf(log.record(retry)), log.since(t0))
        }

    @Test
    fun `photo details are refused for other kinds of request`() =
        runTest {
            val story = request().copy(kind = AiRequestKind.STORY, photo = AiPhotoRequestDetails(status = null))

            val refused = runCatching { log.record(story) }.exceptionOrNull()

            assertTrue(refused is IllegalArgumentException)
            assertEquals(emptyList<AiRequestRecord>(), log.since(t0))
        }

    @Test
    fun `a reading request keeps its counts and rejections without text`() =
        runTest {
            val reading =
                request().copy(
                    kind = AiRequestKind.TEXT_READING,
                    occasion = AiRequestOccasion.ON_DEMAND,
                    reading =
                        AiReadingRequestDetails(
                            source = ReadingSource.TEXT,
                            status = ReadingStatus.OK,
                            truncated = true,
                            delivered = ReadingAnswerCounts(sentences = 40, notes = 12, glossaryWords = 9),
                            acceptedSentences = 39,
                            acceptedNotes = 11,
                            acceptedGlossaryWords = 8,
                            placeholders = 3,
                            pastedChars = 2875,
                            pastedReplacements = 2,
                            rejections =
                                listOf(
                                    ReadingRejection(ReadingPart.SENTENCE, 17, AiRejectReason.SCHEMA),
                                    ReadingRejection(ReadingPart.NOTE, 1, AiRejectReason.NOT_IN_TEXT, sentence = 4),
                                    ReadingRejection(ReadingPart.GLOSSARY_WORD, 6, AiRejectReason.DUPLICATE),
                                ),
                        ),
                )
            val other = request(requestedAt = t0.plusSeconds(1))

            val stored = log.record(reading)
            val storedOther = log.record(other)

            assertEquals(listOf(reading.copy(id = stored.id), storedOther), log.since(t0))
        }

    @Test
    fun `a reading request from an image without a readable answer has no status and no pasted counts`() =
        runTest {
            val retry =
                request(outcome = AiRequestOutcome.INVALID_FORMAT).copy(
                    kind = AiRequestKind.TEXT_READING,
                    occasion = AiRequestOccasion.AUTO_RETRY,
                    reading = AiReadingRequestDetails(source = ReadingSource.IMAGE, status = null),
                )

            val stored = log.record(retry)

            assertEquals(listOf(stored), log.since(t0))
            assertNull(stored.reading?.pastedChars)
        }

    @Test
    fun `reading details are refused for any other kind`() =
        runTest {
            val story = request().copy(reading = AiReadingRequestDetails(source = ReadingSource.TEXT, status = null))

            val refused = runCatching { log.record(story) }.exceptionOrNull()

            assertTrue(refused is IllegalArgumentException)
            assertEquals(emptyList<AiRequestRecord>(), log.since(t0))
        }

    @Test
    fun `a request cannot carry photo and reading details at once`() =
        runTest {
            val both =
                request().copy(
                    kind = AiRequestKind.PHOTO_LESSON,
                    photo = AiPhotoRequestDetails(status = null),
                    reading = AiReadingRequestDetails(source = ReadingSource.IMAGE, status = null),
                )

            val refused = runCatching { log.record(both) }.exceptionOrNull()

            assertTrue(refused is IllegalArgumentException)
            assertEquals(emptyList<AiRequestRecord>(), log.since(t0))
        }

    @Test
    fun `errors that stop a request before sending have no outcome`() {
        assertNull(AiRequestOutcome.of(AiError.NO_KEY))
        assertNull(AiRequestOutcome.of(AiError.DAILY_LIMIT_REACHED))
        assertEquals(AiRequestOutcome.INVALID_FORMAT, AiRequestOutcome.of(AiError.INVALID_RESPONSE))
        assertEquals(AiRequestOutcome.RATE_LIMITED, AiRequestOutcome.of(AiError.RATE_LIMITED))
    }
}
