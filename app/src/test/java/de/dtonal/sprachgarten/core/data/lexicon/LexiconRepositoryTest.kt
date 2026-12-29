package de.dtonal.sprachgarten.core.data.lexicon

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.CoroutineContext

@RunWith(RobolectricTestRunner::class)
internal class LexiconRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var database: LexiconDatabase
    private lateinit var repository: LexiconRepository

    @Before
    fun openLexicon() {
        val source =
            LexiconFile(context).build(
                name = "source.db",
                version = 7,
                entries =
                    listOf(
                        entryRow("es-000001", "casa", rank = 120, genders = """["feminine"]"""),
                        entryRow(
                            id = "es-000002",
                            lemma = "agua",
                            rank = 312,
                            genders = """["feminine"]""",
                            articles = """["el","un"]""",
                            meanings = """["das Wasser"]""",
                            level = "A1",
                            tags = """["essen-trinken"]""",
                        ),
                        entryRow("es-000003", "estudiante", rank = 120, genders = """["masculine","feminine"]"""),
                        entryRow(
                            id = "es-000004",
                            lemma = "vídeo",
                            rank = 900,
                            alternatives = """["video"]""",
                            hint = "Film",
                            synonyms = """["es-000003"]""",
                            usageNote = "In Lateinamerika meist: video",
                        ),
                        entryRow(
                            id = "es-000005",
                            lemma = "tener ganas de",
                            rank = 50,
                            kind = "phrase",
                            pos = null,
                            genders = "[]",
                            meanings = """["Lust haben zu","Lust haben auf"]""",
                        ),
                        entryRow("sv-000001", "hus", rank = 1, genders = """["neuter"]"""),
                    ),
                examples =
                    listOf(
                        // Inserted out of order: the position decides.
                        exampleRow("es-000002", 1, "Bebo [[agua]].", "Ich trinke Wasser."),
                        exampleRow(
                            "es-000002",
                            0,
                            "El [[agua]] está muy fría.",
                            "Das Wasser ist sehr kalt.",
                            """["aguas"]""",
                        ),
                    ),
                deprecated =
                    listOf(
                        DeprecatedEntryEntity("es-000006", "es", replacedBy = "es-000004"),
                        DeprecatedEntryEntity("es-000007", "es", replacedBy = null),
                    ),
                sources =
                    listOf(
                        // Inserted out of order: language and position decide.
                        LexiconSourceEntity("sv", 0, "Kelly", "CC BY 4.0", "https://example.org/kelly", null),
                        LexiconSourceEntity("es", 1, "Zweite Quelle", "CC0", null, null),
                        LexiconSourceEntity("es", 0, "ELELex", "CC BY-NC-SA 4.0", "https://example.org/elelex", "ELE"),
                    ),
            )
        database = LexiconDatabase.open(context, "lexicon-test.db", installation = "1", source = source)
        repository = RoomLexiconRepository(database, Dispatchers.Unconfined)
    }

    @After
    fun closeLexicon() {
        database.close()
    }

    @Test
    fun summariesMatchActiveSpanishEntries() =
        runTest {
            val expected =
                repository.entriesByRank("es").map {
                    WordSummary(it.id, it.lemma, it.partOfSpeech, it.mainMeaning, it.hint)
                }
            assertEquals(expected.toSet(), repository.summaries("es").toSet())
        }

    @Test
    fun `version is the lexicon version of the file`() =
        runTest {
            assertEquals(7, repository.version())
        }

    @Test
    fun `entries of a language come by rank, equal ranks by id`() =
        runTest {
            val ids = repository.entriesByRank("es").map { it.id }

            assertEquals(listOf("es-000005", "es-000001", "es-000003", "es-000002", "es-000004"), ids)
        }

    @Test
    fun `entries by rank can be paged`() =
        runTest {
            assertEquals(
                listOf("es-000001", "es-000003"),
                repository.entriesByRank("es", limit = 2, offset = 1).map { it.id },
            )
            assertEquals(listOf("sv-000001"), repository.entriesByRank("sv").map { it.id })
            assertEquals(emptyList<LexiconEntry>(), repository.entriesByRank("es", limit = 0))
        }

    @Test
    fun `entry by id maps all fields and orders examples by position`() =
        runTest {
            val expected =
                LexiconEntry(
                    id = "es-000002",
                    kind = EntryKind.WORD,
                    lemma = "agua",
                    partOfSpeech = PartOfSpeech.NOUN,
                    rank = 312,
                    genders = listOf(Gender.FEMININE),
                    articles = listOf("el", "un"),
                    meanings = listOf("das Wasser"),
                    examples =
                        listOf(
                            ExampleSentence("El [[agua]] está muy fría.", "Das Wasser ist sehr kalt.", listOf("aguas")),
                            ExampleSentence("Bebo [[agua]].", "Ich trinke Wasser."),
                        ),
                    level = "A1",
                    tags = listOf("essen-trinken"),
                )

            assertEquals(expected, repository.entry("es-000002"))
        }

    @Test
    fun `entry maps hint, alternatives, synonyms, usage note and two genders`() =
        runTest {
            val video = repository.entry("es-000004")!!
            assertEquals("Film", video.hint)
            assertEquals(listOf("video"), video.alternatives)
            assertEquals(setOf("es-000003"), video.synonyms)
            assertEquals("In Lateinamerika meist: video", video.usageNote)
            assertEquals(listOf(Gender.MASCULINE, Gender.FEMININE), repository.entry("es-000003")!!.genders)
            assertEquals(listOf(Gender.NEUTER), repository.entry("sv-000001")!!.genders)
        }

    @Test
    fun `phrase has no part of speech and keeps the order of its meanings`() =
        runTest {
            val phrase = repository.entry("es-000005")!!

            assertEquals(EntryKind.PHRASE, phrase.kind)
            assertNull(phrase.partOfSpeech)
            assertEquals("Lust haben zu", phrase.mainMeaning)
            assertEquals(emptyList<ExampleSentence>(), phrase.examples)
        }

    @Test
    fun `deprecated and missing ids have no entry`() =
        runTest {
            assertNull(repository.entry("es-000006"))
            assertNull(repository.entry("es-999999"))
        }

    @Test
    fun `entries for a list of ids leave out deprecated and missing ones`() =
        runTest {
            val entries = repository.entries(listOf("es-000001", "es-000006", "es-999999", "sv-000001", "es-000001"))

            assertEquals(setOf("es-000001", "sv-000001"), entries.keys)
            assertEquals("hus", entries.getValue("sv-000001").lemma)
        }

    @Test
    fun `deprecated ids come with their replacement, missing ids are left out`() =
        runTest {
            val deprecated = repository.deprecated(listOf("es-000006", "es-000007", "es-000001", "es-999999"))

            assertEquals(mapOf("es-000006" to "es-000004", "es-000007" to null), deprecated)
        }

    @Test
    fun `sources come by language and position with all fields`() =
        runTest {
            assertEquals(
                listOf(
                    LexiconSource("es", "ELELex", "CC BY-NC-SA 4.0", "https://example.org/elelex", "ELE"),
                    LexiconSource("es", "Zweite Quelle", "CC0"),
                    LexiconSource("sv", "Kelly", "CC BY 4.0", "https://example.org/kelly"),
                ),
                repository.sources(),
            )
        }

    @Test
    fun `a lexicon without sources has none`() =
        runTest {
            val source = LexiconFile(context).build(name = "no-sources.db", version = 1, entries = emptyList())
            val empty = LexiconDatabase.open(context, "lexicon-no-sources.db", installation = "1", source = source)
            try {
                assertEquals(emptyList<LexiconSource>(), RoomLexiconRepository(empty, Dispatchers.Unconfined).sources())
            } finally {
                empty.close()
            }
        }

    @Test
    fun `many ids are queried in chunks`() =
        runTest {
            val ids = (1..2_000).map { "es-%06d".format(it) }

            assertEquals(5, repository.entries(ids).size)
            assertEquals(2, repository.deprecated(ids).size)
        }

    @Test
    fun `entries by rank are mapped on the injected dispatcher, not the caller's`() =
        runBlocking {
            val mapping = CountingDispatcher(Dispatchers.Default)
            val background = RoomLexiconRepository(database, mapping)
            val caller = Executors.newSingleThreadExecutor { Thread(it, "caller") }.asCoroutineDispatcher()
            try {
                val entries = withContext(caller) { background.entriesByRank("es") }

                assertEquals(repository.entriesByRank("es"), entries)
                // Room resumes after the query in the context it was called from; for the mapping
                // after it to run off the caller, that context must be the injected dispatcher.
                assertTrue("dispatches: ${mapping.dispatches.get()}", mapping.dispatches.get() >= 2)
            } finally {
                caller.close()
            }
        }

    private class CountingDispatcher(
        private val delegate: CoroutineDispatcher,
    ) : CoroutineDispatcher() {
        val dispatches = AtomicInteger()

        override fun dispatch(
            context: CoroutineContext,
            block: Runnable,
        ) {
            dispatches.incrementAndGet()
            delegate.dispatch(context, block)
        }
    }
}
