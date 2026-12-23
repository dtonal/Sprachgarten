package de.dtonal.sprachgarten.core.data.personal

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.session.FakeLexicon
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
internal class LexiconWishRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val db = Room.inMemoryDatabaseBuilder(context, PersonalDatabase::class.java).build()
    private val now = Instant.parse("2026-12-23T12:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    private fun finding(
        lemma: String,
        at: String = "2026-12-21T10:00:00Z",
        meaning: String = "der Churro",
    ) = WishFinding(
        "es",
        lemma,
        PartOfSpeech.NOUN,
        Gender.MASCULINE,
        meaning,
        WishExample("Un [[$lemma]].", "Ein $meaning."),
        Instant.parse(at),
    )

    private fun entry(
        id: String,
        lemma: String,
        pos: PartOfSpeech,
    ) = LexiconEntry(id, EntryKind.WORD, lemma, pos, 1, meanings = listOf("x"))

    private fun repository(vararg entries: LexiconEntry) =
        LexiconWishRepository(db, FakeLexicon(entries.toList()), clock)

    @After
    fun close() = db.close()

    @Test
    fun duplicatesCountAsOneWishWithAStableRandomId() =
        runBlocking {
            val repo = repository()
            val first = repo.add(finding("churro"))
            val second = repo.add(finding(" Churro ", at = "2026-12-22T10:00:00Z", meaning = "das Gebäck"))
            repo.add(finding("porra"))

            assertEquals(first.id, second.id)
            assertEquals(4, UUID.fromString(first.id).version())
            val wishes = repo.wishes()
            assertEquals(listOf("churro", "porra"), wishes.map { it.lemma }.sorted())
            val churro = wishes.single { it.lemma == "churro" }
            assertEquals(2, churro.finds)
            assertEquals("der Churro", churro.meaning)
            assertEquals(Instant.parse("2026-12-22T10:00:00Z"), churro.lastSeen)
        }

    @Test
    fun wishesTheLexiconContainsDisappearButNotForAnotherPartOfSpeech() =
        runBlocking {
            repository().run {
                add(finding("churro"))
                add(finding("porra"))
                val id = add(finding("ensaimada")).id
                link(id, "personal:es:00000000-0000-4000-8000-000000000001")
            }
            val updated =
                repository(
                    entry("es-000001", "Churro", PartOfSpeech.NOUN),
                    entry("es-000002", "porra", PartOfSpeech.VERB),
                )

            val wishes = updated.wishes()

            assertEquals(listOf("ensaimada", "porra"), wishes.map { it.lemma }.sorted())
            assertEquals(
                "personal:es:00000000-0000-4000-8000-000000000001",
                wishes.single { it.lemma == "ensaimada" }.personalWordId,
            )
            // Deleted for good, not only hidden.
            assertEquals(2, db.wishes().all("es").size)
        }

    @Test
    fun exportSetsTheTimeAndKeepsAllWishes() =
        runBlocking {
            val repo = repository()
            assertNull(repo.export { it })
            repo.add(finding("churro"))
            repo.add(finding("porra"))

            val json = repo.export { it }

            assertTrue(json!!.contains("\"lemma\": \"churro\""))
            assertTrue(json.contains("\"exportedAt\": \"2026-12-23T12:00:00Z\""))
            val wishes = repo.wishes()
            assertEquals(2, wishes.size)
            assertTrue(wishes.all { it.lastExportedAt == now })
        }

    @Test
    fun aFailedWriteLeavesTheExportTimeUnset() =
        runBlocking {
            val repo = repository()
            repo.add(finding("churro"))
            runCatching { repo.export<Unit> { error("disk full") } }
            assertNull(repo.wishes().single().lastExportedAt)
        }

    @Test
    fun deleteRemovesOnlyThatWish() =
        runBlocking {
            val repo = repository()
            val churro = repo.add(finding("churro"))
            repo.add(finding("porra"))
            repo.delete(churro.id)
            assertEquals(listOf("porra"), repo.wishes().map { it.lemma })
        }
}
