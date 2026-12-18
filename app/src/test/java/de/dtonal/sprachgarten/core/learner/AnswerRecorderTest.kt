package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.Rating
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class AnswerRecorderTest {
    private val repository = FakeProgressRepository()
    private val rules = LadderRules(rulesVersion = 7)
    private val recorder = AnswerRecorder(repository, LadderPolicy(rules, FsrsScheduler(random = { 0.5 })), rules)

    private fun answer(
        grade: Grade,
        exerciseStage: Int = 1,
        answeredAt: Instant = NOW,
        listeningMode: ListeningMode? = null,
    ) = GivenAnswer(
        entryId = Es.casa.id,
        finalStage = 3,
        exerciseStage = exerciseStage,
        sentenceIndex = null,
        input = "das Haus",
        grade = grade,
        responseTimeMillis = 1_800,
        answeredAt = answeredAt,
        sessionId = 4,
        occasion = ExerciseOccasion.NEW_WORD,
        newWordContact = 1,
        listeningMode = listeningMode,
    )

    @Test
    fun `first answer stores new progress and a complete log entry`() =
        runTest {
            val (record, progress) = recorder.record(answer(Grade.CORRECT))

            assertEquals(progress, repository.progress(Es.casa.id))
            assertEquals(listOf(record), repository.log)
            assertEquals(2, progress.stage)
            assertEquals(LearningStatus.IN_TRAINING, progress.status)
            assertNull(record.stageBefore)
            assertEquals(2, record.stageAfter)
            assertEquals(Rating.GOOD, record.rating)
            assertEquals(progress.card.stability, record.stabilityAfter)
            assertEquals(7, record.rulesVersion)
            assertEquals(listOf(4L, 1_800L), listOf(record.sessionId, record.responseTimeMillis))
            assertEquals(ExerciseOccasion.NEW_WORD to 1, record.occasion to record.contact)
            assertEquals(ExerciseKind.CHOICE, record.exerciseKind)
            assertNull(record.unitId)
            assertNull(record.sentenceSource)
        }

    @Test
    fun `typed answers and gap sentences are logged with kind and source (doc-11 G14_5)`() =
        runTest {
            recorder.record(answer(Grade.CORRECT))
            val otherForm = Grade(AnswerResult.NEAR_MISS, setOf(AnswerCategory.OTHER_FORM_OF_WORD), "pres.1sg")
            val (record, _) =
                recorder.record(
                    answer(otherForm, exerciseStage = 3, answeredAt = NOW.plusSeconds(60)).copy(sentenceIndex = 1),
                )

            assertEquals(ExerciseKind.TYPING, record.exerciseKind)
            assertEquals(SentenceSource.ENTRY_EXAMPLE to 1, record.sentenceSource to record.sentenceIndex)
            assertEquals("pres.1sg", record.givenCell)
        }

    @Test
    fun `the log tells how a stage-2 exercise was presented`() =
        runTest {
            recorder.record(answer(Grade.CORRECT))
            val (record, progress) =
                recorder.record(
                    answer(
                        Grade.CORRECT,
                        exerciseStage = 2,
                        answeredAt = NOW.plusSeconds(60),
                        listeningMode = ListeningMode.SOUND_OFF,
                    ),
                )

            assertEquals(2 to ListeningMode.SOUND_OFF, record.exerciseStage to record.listeningMode)
            // Graded as stage 2, the entry climbs as if it had been heard (doc-4 R2).
            assertEquals(3, progress.stage)
        }

    @Test
    fun `every answer updates progress and appends to the log`() =
        runTest {
            recorder.record(answer(Grade.CORRECT))
            val nearMiss = Grade(AnswerResult.NEAR_MISS, setOf(AnswerCategory.ARTICLE_MISSING))
            val (record, progress) =
                recorder.record(
                    answer(nearMiss, exerciseStage = 2, answeredAt = NOW.plusSeconds(60)),
                )

            assertEquals(2, repository.log.size)
            assertEquals(2, record.stageBefore)
            assertEquals(3, progress.stage)
            assertEquals(Rating.HARD, record.rating)
            assertEquals(setOf(AnswerCategory.ARTICLE_MISSING), record.categories)
            assertEquals(progress, repository.progress(Es.casa.id))
        }

    @Test
    fun `another matching word is logged without rating and leaves progress unchanged`() =
        runTest {
            val (_, before) = recorder.record(answer(Grade.KNOWN_ALREADY))

            val (record, after) = recorder.record(answer(Grade.OTHER_MATCHING_WORD, exerciseStage = 3))

            assertEquals(before, after)
            assertNull(record.rating)
            assertEquals(3 to 3, record.stageBefore to record.stageAfter)
        }

    private class FakeProgressRepository : LearningProgressRepository {
        val stored = mutableMapOf<String, EntryProgress>()
        val log = mutableListOf<AnswerRecord>()

        override suspend fun progress(entryId: String) = stored[entryId]

        override suspend fun progress(entryIds: Collection<String>) = stored.filterKeys { it in entryIds }

        override suspend fun allProgress() = stored.values.toList()

        override suspend fun due(now: Instant) = stored.values.filter { it.card.due <= now }

        override suspend fun statusCounts() = stored.values.groupingBy { it.status }.eachCount()

        override suspend fun recordAnswer(
            progress: EntryProgress,
            answer: AnswerRecord,
        ): AnswerRecord {
            stored[progress.entryId] = progress
            return answer.copy(id = log.size + 1L).also { log += it }
        }
    }
}
