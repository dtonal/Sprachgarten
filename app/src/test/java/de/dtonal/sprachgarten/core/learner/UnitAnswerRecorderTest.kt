package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.Rating
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class UnitAnswerRecorderTest {
    private val repository = FakeUnitRepository()
    private val rules = LadderRules(rulesVersion = 7)
    private val recorder =
        UnitAnswerRecorder(repository, UnitLadderPolicy(rules, FsrsScheduler(random = { 0.5 })), rules)
    private val sameDay: (Instant, Instant) -> Boolean = { _, _ -> false }
    private val laterDay: (Instant, Instant) -> Boolean = { _, _ -> true }

    private fun answer(
        grade: Grade,
        stage: Int = 1,
        occasion: ExerciseOccasion = ExerciseOccasion.NEW_UNIT,
        answeredAt: Instant = NOW,
    ) = GivenUnitAnswer(
        unitId = UNIT,
        ladder = UnitLadder.FORM,
        exerciseStage = stage,
        exerciseKind = if (stage == 1) ExerciseKind.CHOICE else ExerciseKind.TYPING,
        entryId = Es.hablar.id,
        sentenceSource = if (stage == 3) SentenceSource.UNIT_SENTENCE else null,
        sentenceIndex = if (stage == 3) 4 else null,
        expectedCell = "indef.1sg",
        input = "hablo",
        grade = grade,
        responseTimeMillis = 2_500,
        answeredAt = answeredAt,
        sessionId = 9,
        occasion = occasion,
        contact = if (occasion == ExerciseOccasion.NEW_UNIT) stage else null,
    )

    private val confusion = Grade(AnswerResult.WRONG, setOf(AnswerCategory.FORM_CONFUSION), "pres.1sg")

    @Test
    fun `the intro card stores the unlocked unit`() =
        runTest {
            val unlocked = recorder.unlock(UNIT, NOW)

            assertEquals(unlocked, repository.progress(UNIT))
            assertEquals(1, unlocked.stage)
            assertTrue(repository.log.isEmpty())
        }

    @Test
    fun `an answer changes only the unit and logs every field`() =
        runTest {
            recorder.unlock(UNIT, NOW)

            val (record, progress) = recorder.record(answer(confusion), sameDay)

            assertEquals(progress, repository.progress(UNIT))
            assertEquals(listOf(record), repository.log)
            assertEquals(UNIT to Es.hablar.id, record.unitId to record.entryId)
            assertEquals(ExerciseKind.CHOICE, record.exerciseKind)
            assertEquals("indef.1sg" to "pres.1sg", record.expectedCell to record.givenCell)
            assertEquals(setOf(AnswerCategory.FORM_CONFUSION), record.categories)
            assertEquals(Rating.AGAIN, record.rating)
            assertEquals(1 to 1, record.stageBefore to record.stageAfter)
            assertEquals(ExerciseOccasion.NEW_UNIT to 1, record.occasion to record.contact)
            assertEquals(7, record.rulesVersion)
            assertNull(record.listeningMode)
        }

    @Test
    fun `sentences of a unit are logged with their source`() =
        runTest {
            recorder.unlock(UNIT, NOW)

            val (record, _) = recorder.record(answer(Grade.CORRECT, stage = 3), sameDay)

            assertEquals(SentenceSource.UNIT_SENTENCE to 4, record.sentenceSource to record.sentenceIndex)
        }

    @Test
    fun `the learning day of the unlock decides whether the unit arrives`() =
        runTest {
            val unlocked = recorder.unlock(UNIT, NOW)
            repository.stored[UNIT] = unlocked.copy(stage = 3)
            var askedWith: Pair<Instant, Instant>? = null
            val tomorrow = NOW + Duration.ofDays(1)

            val (_, sameDayProgress) = recorder.record(answer(Grade.CORRECT, stage = 3), sameDay)
            val (_, progress) =
                recorder.record(
                    answer(Grade.CORRECT, stage = 3, answeredAt = tomorrow, occasion = ExerciseOccasion.DUE),
                ) {
                    unlockedAt,
                    answeredAt,
                    ->
                    askedWith = unlockedAt to answeredAt
                    true
                }

            assertNull(sameDayProgress.settledAt)
            assertEquals(tomorrow, progress.settledAt)
            assertEquals(NOW to tomorrow, askedWith)
        }

    @Test(expected = IllegalStateException::class)
    fun `a unit that is not unlocked cannot be answered`() =
        runTest {
            recorder.record(answer(Grade.CORRECT), laterDay)
        }

    @Test
    fun `a passed check stores all answers at once, only the last with the rating`() =
        runTest {
            val answers =
                (1..3).map { stage ->
                    answer(Grade.CORRECT, stage, ExerciseOccasion.CHECK, NOW.plusSeconds(stage * 10L))
                }

            val (records, progress) = recorder.recordCheck(answers)

            assertEquals(progress, repository.progress(UNIT))
            assertEquals(records, repository.log)
            assertEquals(3, progress.stage)
            assertEquals(NOW.plusSeconds(30), progress.settledAt)
            assertEquals(listOf(null, null, Rating.EASY), records.map { it.rating })
            assertEquals(listOf(3, 3, 3), records.map { it.stageAfter })
            assertTrue(records.all { it.stageBefore == null && it.occasion == ExerciseOccasion.CHECK })
            assertEquals(listOf(null, null, progress.card.stability), records.map { it.stabilityAfter })
        }

    @Test
    fun `a check passes with near misses`() =
        runTest {
            val nearMiss = Grade(AnswerResult.NEAR_MISS, setOf(AnswerCategory.DIACRITIC))
            val answers =
                listOf(Grade.CORRECT, nearMiss, Grade.CORRECT).mapIndexed { index, grade ->
                    answer(grade, index + 1, ExerciseOccasion.CHECK)
                }

            assertEquals(3, recorder.recordCheck(answers).second.stage)
        }

    @Test
    fun `a failed check ends with the first wrong answer and starts on stage 1`() =
        runTest {
            val answers =
                listOf(
                    answer(Grade.CORRECT, 1, ExerciseOccasion.CHECK),
                    answer(confusion, 2, ExerciseOccasion.CHECK),
                )

            val (records, progress) = recorder.recordCheck(answers)

            assertEquals(1, progress.stage)
            assertEquals(LearningStatus.IN_TRAINING, progress.status)
            assertNull(progress.settledAt)
            assertEquals(listOf(null, Rating.AGAIN), records.map { it.rating })
        }

    @Test(expected = IllegalArgumentException::class)
    fun `a check that goes on after a wrong answer is rejected`() =
        runTest {
            recorder.recordCheck(
                listOf(answer(confusion, 1, ExerciseOccasion.CHECK), answer(Grade.CORRECT, 2, ExerciseOccasion.CHECK)),
            )
        }

    @Test(expected = IllegalArgumentException::class)
    fun `an undecided check is rejected`() =
        runTest {
            recorder.recordCheck(listOf(answer(Grade.CORRECT, 1, ExerciseOccasion.CHECK)))
        }

    @Test(expected = IllegalStateException::class)
    fun `a check for an unlocked unit is rejected`() =
        runTest {
            recorder.unlock(UNIT, NOW)
            recorder.recordCheck(listOf(answer(confusion, 1, ExerciseOccasion.CHECK)))
        }

    @Test(expected = IllegalArgumentException::class)
    fun `check answers are not recorded one by one`() =
        runTest {
            recorder.unlock(UNIT, NOW)
            recorder.record(answer(Grade.CORRECT, occasion = ExerciseOccasion.CHECK), sameDay)
        }

    private class FakeUnitRepository : UnitProgressRepository {
        val stored = mutableMapOf<String, UnitProgress>()
        val log = mutableListOf<AnswerRecord>()

        override suspend fun progress(unitId: String) = stored[unitId]

        override suspend fun allProgress() = stored.values.toList()

        override suspend fun due(now: Instant) = stored.values.filter { it.card.due <= now }

        override suspend fun unlock(progress: UnitProgress) {
            check(progress.unitId !in stored)
            stored[progress.unitId] = progress
        }

        override suspend fun recordAnswers(
            progress: UnitProgress,
            answers: List<AnswerRecord>,
        ): List<AnswerRecord> {
            stored[progress.unitId] = progress
            return answers.map { answer -> answer.copy(id = log.size + 1L).also { log += it } }
        }
    }

    private companion object {
        const val UNIT = "es.indef.ar"
    }
}
