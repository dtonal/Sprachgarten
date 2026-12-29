package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.srs.FsrsCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

internal class LearningProgressRepositoryTest : LearnerDatabaseTest() {
    private lateinit var repository: LearningProgressRepository
    private lateinit var answerLog: AnswerLogRepository

    @Before
    fun createRepositories() {
        repository = RoomLearningProgressRepository(database, Dispatchers.Unconfined)
        answerLog = RoomAnswerLogRepository(database)
    }

    @Test
    fun `first stored contact consumes only its own reservation`() =
        runTest {
            val id = "personal:es:test"
            val reservations = database.reservations()
            reservations.add(Reservation(id))
            reservations.add(Reservation("es-000002"))
            repository.recordAnswer(progress(id), answer(id).copy(stageBefore = null))
            assertEquals(listOf("es-000002"), reservations.ids())
            assertEquals(progress(id), repository.progress(id))
        }

    @Test
    fun `unknown entry has no progress`() =
        runTest {
            assertNull(repository.progress("es-000001"))
            assertTrue(repository.allProgress().isEmpty())
        }

    @Test
    fun `recordAnswer stores progress and answer`() =
        runTest {
            val progress = progress("es-000001")

            val stored = repository.recordAnswer(progress, answer("es-000001"))

            assertNotEquals(0L, stored.id)
            assertEquals(progress, repository.progress("es-000001"))
            assertEquals(listOf(stored), answerLog.forEntry("es-000001"))
        }

    @Test
    fun `progress of a new card keeps nullable FSRS fields`() =
        runTest {
            val progress = progress("sv-000001").copy(card = FsrsCard.new(T0))

            repository.recordAnswer(progress, answer("sv-000001"))

            assertEquals(progress, repository.progress("sv-000001"))
        }

    @Test
    fun `recordAnswer overwrites the progress and appends to the log`() =
        runTest {
            repository.recordAnswer(progress("es-000001", stage = 1), answer("es-000001"))
            val updated = progress("es-000001", stage = 2, due = T0.plusSeconds(86_400))
            repository.recordAnswer(updated, answer("es-000001", answeredAt = T0.plusSeconds(60)))

            assertEquals(listOf(updated), repository.allProgress())
            assertEquals(2, answerLog.forEntry("es-000001").size)
        }

    @Test
    fun `near miss answer keeps its categories and an answer without rating stays without`() =
        runTest {
            val nearMiss =
                answer("es-000001", result = AnswerResult.NEAR_MISS).copy(
                    categories = setOf(AnswerCategory.DIACRITIC, AnswerCategory.ARTICLE_MISSING),
                )
            val synonym = answer("es-000001", result = AnswerResult.OTHER_MATCHING_WORD, rating = null)

            val stored =
                listOf(nearMiss, synonym).map { repository.recordAnswer(progress("es-000001"), it) }

            assertEquals(stored, answerLog.forEntry("es-000001"))
        }

    @Test
    fun `answer is not logged if storing it fails, and the progress is rolled back`() =
        runTest {
            // A session id that does not exist violates the foreign key of the answer log.
            val orphan = answer("es-000001", sessionId = 999)

            val result = runCatching { repository.recordAnswer(progress("es-000001"), orphan) }

            assertTrue(result.isFailure)

            assertNull(repository.progress("es-000001"))
            assertTrue(answerLog.forEntry("es-000001").isEmpty())
        }

    @Test
    fun `recordAnswer rejects inconsistent input`() =
        runTest {
            val mismatch = runCatching { repository.recordAnswer(progress("es-000001"), answer("es-000002")) }
            val unknown =
                runCatching {
                    repository.recordAnswer(progress("es-000001", status = LearningStatus.UNKNOWN), answer("es-000001"))
                }
            val storedTwice =
                runCatching { repository.recordAnswer(progress("es-000001"), answer("es-000001").copy(id = 7)) }

            listOf(mismatch, unknown, storedTwice).forEach {
                assertTrue(it.exceptionOrNull() is IllegalArgumentException)
            }
            assertTrue(repository.allProgress().isEmpty())
        }

    @Test
    fun `progress by ids returns only stored entries, also for many ids`() =
        runTest {
            val stored = listOf("es-000001", "es-000700").map { progress(it) }
            stored.forEach { repository.recordAnswer(it, answer(it.entryId)) }
            val ids = (1..1_200).map { "es-%06d".format(it) }

            val result = repository.progress(ids)

            assertEquals(stored.associateBy { it.entryId }, result)
        }

    @Test
    fun `due returns due entries earliest first and leaves out ignored ones`() =
        runTest {
            val now = T0.plusSeconds(1_000)
            val late = progress("es-000001", due = T0.plusSeconds(500))
            val early = progress("es-000002", due = T0)
            val exactlyNow = progress("es-000003", due = now)
            val notYet = progress("es-000004", due = now.plusMillis(1))
            val ignored = progress("es-000005", due = T0, status = LearningStatus.IGNORED)
            val mastered = progress("es-000006", due = T0.plusSeconds(700), status = LearningStatus.MASTERED)
            listOf(late, early, exactlyNow, notYet, ignored, mastered).forEach {
                repository.recordAnswer(it, answer(it.entryId))
            }

            assertEquals(listOf(early, late, mastered, exactlyNow), repository.due(now))
        }

    @Test
    fun `status counts count stored statuses`() =
        runTest {
            listOf(
                progress("es-000001"),
                progress("es-000002"),
                progress("es-000003", status = LearningStatus.MASTERED),
            ).forEach { repository.recordAnswer(it, answer(it.entryId)) }

            assertEquals(
                mapOf(LearningStatus.IN_TRAINING to 2, LearningStatus.MASTERED to 1),
                repository.statusCounts(),
            )
        }
}
