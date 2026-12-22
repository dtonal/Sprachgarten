package de.dtonal.sprachgarten.core.data.content

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.learner.CheckedStory
import de.dtonal.sprachgarten.core.learner.GlossaryEntry
import de.dtonal.sprachgarten.core.learner.StoryQuestion
import de.dtonal.sprachgarten.core.learner.StorySentence
import de.dtonal.sprachgarten.core.session.StoryRules
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant

/** The archive of stories in the content database (doc-12 I3.5, I8.3). */
@RunWith(RobolectricTestRunner::class)
internal class StoryArchiveRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val database = ContentDatabase.inMemory(context)
    private val t0 = Instant.parse("2026-12-22T10:00:00Z")

    private val story =
        CheckedStory(
            title = "Im Café",
            sentences = listOf(StorySentence("Ana entra en un café.", "Ana geht in ein Café.")),
            units = setOf("es.satz.aussage", "es.praes.ar"),
            names = listOf("Ana"),
            glossary = listOf(GlossaryEntry("camarero", "camarero", "der Kellner")),
            questions = listOf(StoryQuestion("Wo ist Ana?", listOf("im Café", "zu Hause", "im Bus", "im Park"), 0)),
            targetWordsUsed = setOf("es-104"),
        )

    @After
    fun close() = database.close()

    private fun archive(size: Int = 20) = RoomStoryArchiveRepository(database, StoryRules(storyArchiveSize = size))

    @Test
    fun `a story is stored with all its content`() =
        runBlocking {
            val archive = archive()
            val added = archive.add("es", story, setOf("es-104", "es-101"), 7, t0)

            assertEquals(added, archive.story(added.id))
            assertEquals(listOf(added), archive.latest("es"))
            assertEquals(emptyList<ArchivedStory>(), archive.latest("sv"))
            assertEquals(story, StoryJson.decode(StoryJson.encode(story)))
        }

    @Test
    fun `only the stories read last are kept`() =
        runBlocking {
            val archive = archive(size = 2)
            val first = archive.add("es", story.copy(title = "Eins"), emptySet(), 1, t0)
            val second = archive.add("es", story.copy(title = "Zwei"), emptySet(), 2, t0.plusSeconds(60))
            archive.markRead(first.id, t0.plusSeconds(120))
            archive.add("es", story.copy(title = "Drei"), emptySet(), 3, t0.plusSeconds(180))

            assertEquals(listOf("Drei", "Eins"), archive.latest("es").map { it.story.title })
            assertNull(archive.story(second.id))
        }

    @Test
    fun `a reported story disappears`() =
        runBlocking {
            val archive = archive()
            val added = archive.add("es", story, emptySet(), 1, t0)

            archive.delete(added.id)

            assertEquals(emptyList<ArchivedStory>(), archive.latest("es"))
        }
}
