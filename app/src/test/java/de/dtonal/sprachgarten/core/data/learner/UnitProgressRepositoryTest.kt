package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.srs.FsrsCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

internal class UnitProgressRepositoryTest : LearnerDatabaseTest() {
    private lateinit var units: UnitProgressRepository
    private lateinit var entries: LearningProgressRepository
    private lateinit var answerLog: AnswerLogRepository

    @Before
    fun createRepositories() {
        units = RoomUnitProgressRepository(database)
        entries = RoomLearningProgressRepository(database, Dispatchers.Unconfined)
        answerLog = RoomAnswerLogRepository(database)
    }

    private fun unit(
        unitId: String = UNIT,
        stage: Int = 1,
        status: LearningStatus = LearningStatus.IN_TRAINING,
    ) = UnitProgress(
        unitId = unitId,
        stage = stage,
        status = status,
        card = FsrsCard.new(T0),
        unlockedAt = T0,
    )

    private fun unitAnswer(
        entryId: String? = null,
        unitId: String = UNIT,
    ) = answer("unused").copy(
        entryId = entryId,
        unitId = unitId,
        exerciseStage = 3,
        sentenceIndex = 7,
        input = "hablo",
        result = AnswerResult.WRONG,
        categories = setOf(AnswerCategory.FORM_CONFUSION),
        occasion = ExerciseOccasion.NEW_UNIT,
        contact = 2,
        exerciseKind = ExerciseKind.TYPING,
        sentenceSource = SentenceSource.UNIT_SENTENCE,
        expectedCell = "indef.1sg",
        givenCell = "pres.1sg",
    )

    @Test
    fun `a unit that is not unlocked has no progress`() =
        runTest {
            assertNull(units.progress(UNIT))
            assertTrue(units.allProgress().isEmpty())
        }

    @Test
    fun `unlock stores the progress once`() =
        runTest {
            units.unlock(unit())

            assertEquals(unit(), units.progress(UNIT))
            assertThrows(IllegalStateException::class.java) { runBlocking { units.unlock(unit()) } }
        }

    @Test
    fun `recordAnswers stores progress and every field of the answers`() =
        runTest {
            units.unlock(unit())
            val arrived = unit(stage = 3).copy(settledAt = T0.plusSeconds(86_400))

            val stored = units.recordAnswers(arrived, listOf(unitAnswer(), unitAnswer(entryId = "es-000007")))

            assertEquals(arrived, units.progress(UNIT))
            assertEquals(stored, answerLog.forUnit(UNIT))
            assertEquals(listOf(null, "es-000007"), stored.map { it.entryId })
            assertEquals(unitAnswer().copy(id = stored[0].id), stored[0])
        }

    @Test
    fun `answers to a unit do not count for the word they practised`() =
        runTest {
            units.unlock(unit())
            entries.recordAnswer(progress("es-000007"), answer("es-000007"))
            units.recordAnswers(unit(), listOf(unitAnswer(entryId = "es-000007")))

            assertEquals(listOf(null), answerLog.forEntry("es-000007").map { it.unitId })
            assertEquals(2, answerLog.latest(10).size)
        }

    @Test
    fun `due units come earliest first without ignored ones`() =
        runTest {
            units.unlock(unit("es.a").let { it.copy(card = it.card.copy(due = T0.plusSeconds(20))) })
            units.unlock(unit("es.b").let { it.copy(card = it.card.copy(due = T0.plusSeconds(10))) })
            units.unlock(unit("es.c", status = LearningStatus.IGNORED))
            units.unlock(unit("es.d").let { it.copy(card = it.card.copy(due = T0.plusSeconds(999))) })

            assertEquals(listOf("es.b", "es.a"), units.due(T0.plusSeconds(60)).map { it.unitId })
        }

    @Test
    fun `answers must belong to the unit of the progress`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { units.recordAnswers(unit(), listOf(unitAnswer(unitId = "es.other"))) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { units.recordAnswers(unit(), emptyList()) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { entries.recordAnswer(progress("es-000007"), unitAnswer("es-000007")) }
        }
    }

    private companion object {
        const val UNIT = "es.indef.ar"
    }
}
