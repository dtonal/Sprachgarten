package de.dtonal.sprachgarten.core.data.learner

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.Instant

/** Unlocking of "Lesen", reading data and reports in the learner database (doc-12 I3.6, I11). */
internal class ReadingLogRepositoryTest : LearnerDatabaseTest() {
    private lateinit var log: ReadingLogRepository
    private val t0 = Instant.parse("2026-12-22T10:00:00Z")

    @Before
    fun createRepository() {
        log = RoomReadingLogRepository(database)
    }

    @Test
    fun `reading is unlocked once and keeps the first time`() =
        runTest {
            assertNull(log.unlockedAt("es"))

            log.unlock("es", t0)
            log.unlock("es", t0.plusSeconds(60))

            assertEquals(t0, log.unlockedAt("es"))
            assertNull(log.unlockedAt("sv"))
        }

    @Test
    fun `an opening is stored and its counts are brought up to date`() =
        runTest {
            val reading = log.openReading(StoryReading(storyId = "story-1", requestId = 7, openedAt = t0))

            log.updateReading(
                reading.copy(activeMillis = 42_000, scrolledToEnd = true, translationsShown = 3, readAlouds = 2),
            )

            assertEquals(
                listOf(StoryReading(reading.id, "story-1", 7, t0, 42_000, true, 3, 2)),
                log.readings(),
            )
        }

    @Test
    fun `taps and answers belong to their opening`() =
        runTest {
            val first = log.openReading(StoryReading(storyId = "story-1", requestId = 7, openedAt = t0))
            val second =
                log.openReading(
                    StoryReading(storyId = "story-1", requestId = 7, openedAt = t0.plusSeconds(600)),
                )
            val tap =
                StoryWordTap(first.id, t0.plusSeconds(5), "habla", "es-101", targetWord = true, glossaryWord = false)
            val glossary =
                StoryWordTap(second.id, t0.plusSeconds(605), "perro", null, targetWord = false, glossaryWord = true)
            val answer =
                StoryQuestionAnswer(first.id, t0.plusSeconds(30), 1, 2, correct = false, responseMillis = 4_000)

            log.recordTap(tap)
            log.recordTap(glossary)
            log.recordAnswer(answer)

            assertEquals(listOf(tap), log.taps(first.id))
            assertEquals(listOf(glossary), log.taps(second.id))
            assertEquals(listOf(answer), log.answers(first.id))
            assertEquals(emptyList<StoryQuestionAnswer>(), log.answers(second.id))
        }

    @Test
    fun `a report keeps the full content and its optional reason`() =
        runTest {
            val report =
                AiReport(
                    reportedAt = t0,
                    kind = AiReportKind.STORY,
                    contentId = "story-1",
                    requestId = 7,
                    content = """{"title":"Im Café"}""",
                    reason = AiReportReason.TRANSLATION_WRONG,
                )

            val stored = log.report(report)
            log.report(report.copy(reason = null))

            assertEquals(listOf(stored, report.copy(id = stored.id + 1, reason = null)), log.reports())
        }

    @Test
    fun `reports of a reading sentence and a whole reading text are stored with their kinds`() =
        runTest {
            val sentence =
                AiReport(
                    reportedAt = t0,
                    kind = AiReportKind.READING_SENTENCE,
                    contentId = "reading-1",
                    requestId = 9,
                    content = """{"text":"Hola, [Name].","translation":"Hallo, [Name]."}""",
                    targetKind = "sentence",
                    targetId = "3",
                    reason = AiReportReason.TRANSLATION_WRONG,
                )
            val text =
                sentence.copy(
                    kind = AiReportKind.READING_TEXT,
                    content = """{"formatVersion":1,"status":"ok"}""",
                    targetKind = null,
                    targetId = null,
                    reason = null,
                )

            val stored = listOf(log.report(sentence), log.report(text))

            assertEquals(stored, log.reports())
            assertEquals(
                listOf(AiReportKind.READING_SENTENCE, AiReportKind.READING_TEXT),
                log.reports().map { it.kind },
            )
        }
}
