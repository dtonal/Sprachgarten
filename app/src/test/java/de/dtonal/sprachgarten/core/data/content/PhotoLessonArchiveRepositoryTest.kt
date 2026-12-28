package de.dtonal.sprachgarten.core.data.content

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant

/** The archive of photo lessons in the content database (doc-13 P11). */
@RunWith(RobolectricTestRunner::class)
internal class PhotoLessonArchiveRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val database = ContentDatabase.inMemory(context)
    private val t0 = Instant.parse("2026-12-27T10:00:00Z")

    @After
    fun close() = database.close()

    private fun archive(size: Int = 20) =
        RoomPhotoLessonArchiveRepository(database, PhotoLessonRules(photoLessonArchiveSize = size))

    @Test
    fun `a new lesson is stored unopened with its answer`() =
        runBlocking {
            val archive = archive()
            val added = archive.add("es", "Ein Markt", """{"formatVersion":1}""", 7, t0)

            assertNull(added.openedAt)
            assertEquals(added, archive.lesson(added.id))
            assertEquals(listOf(added), archive.latest("es"))
            assertEquals(emptyList<ArchivedPhotoLesson>(), archive.latest("sv"))
        }

    @Test
    fun `lessons come opened last first and only the latest are kept`() =
        runBlocking {
            val archive = archive(size = 2)
            val first = archive.add("es", "Eins", "{}", 1, t0)
            val second = archive.add("es", "Zwei", "{}", 2, t0.plusSeconds(60))
            archive.markOpened(first.id, t0.plusSeconds(120))

            assertEquals(listOf(first.id, second.id), archive.latest("es").map { it.id })
            assertEquals(t0.plusSeconds(120), archive.lesson(first.id)?.openedAt)

            val third = archive.add("es", "Drei", "{}", 3, t0.plusSeconds(180))

            assertEquals(listOf(third.id, first.id), archive.latest("es").map { it.id })
            assertNull("The lesson opened longest ago is gone", archive.lesson(second.id))
        }

    @Test
    fun `picks and deselected words are kept and a lesson can be deleted`() =
        runBlocking {
            val archive = archive()
            val added = archive.add("es", "Ein Markt", "{}", 1, t0)

            archive.updateSelection(added.id, mapOf(3 to "es-110", 0 to "personal:es:1"), setOf(4, 1))

            val stored = archive.lesson(added.id)!!
            assertEquals(mapOf(0 to "personal:es:1", 3 to "es-110"), stored.choices)
            assertEquals(setOf(1, 4), stored.excluded)

            archive.delete(added.id)

            assertNull(archive.lesson(added.id))
        }

    @Test
    fun `an own word taken over is kept with its id and survives a new selection`() =
        runBlocking {
            val archive = archive()
            val added = archive.add("es", "Ein Markt", "{}", 1, t0)
            assertEquals(emptySet<Int>(), added.ownWords)

            archive.updateSelection(added.id, mapOf(3 to "es-110"), setOf(1))
            archive.markOwnWord(added.id, 2, "personal:es:mesa")

            val stored = archive.lesson(added.id)!!
            assertEquals(mapOf(2 to "personal:es:mesa", 3 to "es-110"), stored.choices)
            assertEquals(setOf(2), stored.ownWords)
            assertEquals(setOf(1), stored.excluded)
            archive.markOwnWord("missing", 0, "personal:es:x")
            assertNull(archive.lesson("missing"))
        }

    @Test
    fun `reservations and reports of a lesson are kept`() =
        runBlocking {
            val archive = archive()
            val added = archive.add("es", "Ein Markt", "{}", 1, t0)

            archive.markReserved(added.id, setOf(2, 0))
            archive.markReserved(added.id, setOf(3))
            archive.markWordReported(added.id, 1)
            archive.markSentenceReported(added.id, 3)

            val stored = archive.lesson(added.id)!!
            assertEquals(setOf(0, 2, 3), stored.reserved)
            assertEquals(setOf(1), stored.reportedWords)
            assertEquals(setOf(3), stored.reportedSentences)
        }
}
