package de.dtonal.sprachgarten.core.data.content

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingTakeovers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant

/** The archive of reading texts in the content database (doc-15 T8). */
@RunWith(RobolectricTestRunner::class)
internal class ReadingTextArchiveRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val database = ContentDatabase.inMemory(context)
    private val t0 = Instant.parse("2026-12-28T10:00:00Z")

    @After
    fun close() = database.close()

    private fun archive(size: Int = ReadingRules.DEFAULT.readingArchiveSize) =
        RoomReadingTextArchiveRepository(database, ReadingRules(readingArchiveSize = size))

    @Test
    fun `the archive keeps 20 texts by default`() {
        assertEquals(20, ReadingRules.DEFAULT.readingArchiveSize)
    }

    @Test
    fun `a new text is stored unopened with title, source and answer`() =
        runBlocking {
            val archive = archive()
            val added = archive.add("es", "Speisekarte", ReadingSource.TEXT, """{"formatVersion":1}""", 7, t0)

            assertNull(added.openedAt)
            assertEquals(added, archive.text(added.id))
            assertEquals(ReadingSource.TEXT, archive.text(added.id)?.source)
            assertEquals(listOf(added), archive.latest("es"))
            assertEquals(emptyList<ArchivedReadingText>(), archive.latest("sv"))
        }

    @Test
    fun `texts come opened last first, a text never opened by its creation, and only the latest are kept`() =
        runBlocking {
            val archive = archive(size = 2)
            val first = archive.add("es", "Eins", ReadingSource.IMAGE, "{}", 1, t0)
            val second = archive.add("es", "Zwei", ReadingSource.IMAGE, "{}", 2, t0.plusSeconds(60))
            assertEquals(listOf(second.id, first.id), archive.latest("es").map { it.id })

            archive.markOpened(first.id, t0.plusSeconds(120))

            assertEquals(listOf(first.id, second.id), archive.latest("es").map { it.id })
            assertEquals(t0.plusSeconds(120), archive.text(first.id)?.openedAt)

            val third = archive.add("es", "Drei", ReadingSource.TEXT, "{}", 3, t0.plusSeconds(180))

            assertEquals(listOf(third.id, first.id), archive.latest("es").map { it.id })
            assertNull("The text opened longest ago is gone", archive.text(second.id))
        }

    @Test
    fun `the limit holds per language`() =
        runBlocking {
            val archive = archive(size = 1)
            val spanish = archive.add("es", "Eins", ReadingSource.IMAGE, "{}", 1, t0)
            val swedish = archive.add("sv", "Ett", ReadingSource.IMAGE, "{}", 2, t0.plusSeconds(60))

            assertEquals(listOf(spanish.id), archive.latest("es").map { it.id })
            assertEquals(listOf(swedish.id), archive.latest("sv").map { it.id })
        }

    @Test
    fun `takeovers, own words and reports are kept and a text can be deleted`() =
        runBlocking {
            val archive = archive()
            val text = archive.add("es", "Schild", ReadingSource.IMAGE, "{}", 1, t0)
            val other = archive.add("es", "Karte", ReadingSource.TEXT, "{}", 2, t0)

            archive.updateTakeovers(
                text.id,
                ReadingTakeovers(reserved = setOf("es-2", "es-1"), collected = setOf(3, 0)),
            )
            archive.markOwnWord(text.id, "barra", "personal:es:abc")
            archive.markOwnWord(text.id, "pulpo", "personal:es:def")
            archive.markSentenceReported(text.id, 4)
            archive.markNoteReported(text.id, ReadingNoteRef(2, 1))
            archive.markNoteReported(text.id, ReadingNoteRef(0, 0))

            val stored = archive.text(text.id)!!
            assertEquals(ReadingTakeovers(setOf("es-1", "es-2"), setOf(0, 3)), stored.takeovers)
            assertEquals(mapOf("barra" to "personal:es:abc", "pulpo" to "personal:es:def"), stored.ownWords)
            assertEquals(setOf(4), stored.reportedSentences)
            assertEquals(setOf(ReadingNoteRef(0, 0), ReadingNoteRef(2, 1)), stored.reportedNotes)

            archive.updateTakeovers(text.id, ReadingTakeovers(reserved = setOf("es-2")))
            assertEquals(ReadingTakeovers(reserved = setOf("es-2")), archive.text(text.id)?.takeovers)

            archive.delete(text.id)

            assertNull(archive.text(text.id))
            assertEquals(listOf(other.id), archive.latest("es").map { it.id })
        }

    @Test
    fun `changes to a text that is gone do nothing`() =
        runBlocking {
            val archive = archive()

            archive.markOwnWord("gone", "barra", "personal:es:abc")
            archive.markSentenceReported("gone", 1)
            archive.markNoteReported("gone", ReadingNoteRef(0, 0))

            assertEquals(emptyList<ArchivedReadingText>(), archive.latest("es"))
        }
}
