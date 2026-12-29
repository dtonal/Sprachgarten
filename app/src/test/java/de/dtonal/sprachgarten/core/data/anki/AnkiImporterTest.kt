package de.dtonal.sprachgarten.core.data.anki

import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
import de.dtonal.sprachgarten.core.data.learner.RoomAnkiNoteLinkRepository
import de.dtonal.sprachgarten.core.data.learner.RoomLearningProgressRepository
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.AnkiCard
import de.dtonal.sprachgarten.core.model.AnkiDeck
import de.dtonal.sprachgarten.core.model.AnkiLinkKind
import de.dtonal.sprachgarten.core.model.AnkiNote
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.SearchWord
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** The takeover at app start with made-up notes, never a real deck (doc-3 E19, E21, SG-81.2). */
@RunWith(RobolectricTestRunner::class)
internal class AnkiImporterTest {
    private val now = Instant.parse("2026-12-28T10:00:00Z")
    private val zone = ZoneId.of("Europe/Berlin")
    private val database = LearnerDatabase.inMemory(ApplicationProvider.getApplicationContext())
    private val links = RoomAnkiNoteLinkRepository(database)
    private val progress = RoomLearningProgressRepository(database, Dispatchers.Unconfined)
    private val anki = MemoryAnki()
    private val store =
        object : AnkiSettingsStore {
            var stored = AnkiSettings(enabled = true, deckIds = setOf(DECK))

            override fun load() = stored

            override fun save(settings: AnkiSettings) {
                stored = settings
            }
        }

    private val words =
        listOf(
            SearchWord("es-1", "casa", PartOfSpeech.NOUN, listOf("das Haus"), articles = listOf("la")),
            SearchWord("es-2", "perro", PartOfSpeech.NOUN, listOf("der Hund"), articles = listOf("el")),
            SearchWord("es-3", "gato", PartOfSpeech.NOUN, listOf("die Katze"), articles = listOf("el")),
            SearchWord("es-4", "banco", PartOfSpeech.NOUN, listOf("die Bank")),
            SearchWord("es-5", "banco", PartOfSpeech.NOUN, listOf("die Bank"), hint = "Sitz"),
            SearchWord("personal:es:1", "charlar", PartOfSpeech.VERB, listOf("plaudern")),
        )

    private fun importer(perDay: Int = 20) =
        AnkiImporter(
            anki = anki,
            settings = AnkiSettingsRepository(store),
            links = links,
            vocabulary = { words },
            ladderRules = LadderRules.DEFAULT,
            sessionRules = SessionRules(ankiImportDuePerDay = perDay),
            scheduler = FsrsScheduler(),
            clock = Clock.fixed(now, zone),
            history = AnkiImportHistory(ApplicationProvider.getApplicationContext()),
        )

    @Test
    fun storesOnlyTheLastCompletedCountsAndKeepsThemOnFailure() =
        runBlocking {
            val history = AnkiImportHistory(ApplicationProvider.getApplicationContext())
            val counts = AnkiImportResult.Done(1, 2, 3, 4, 5, 6)
            history.save(AnkiImportSummary(now, counts))
            val importer = importer()
            assertNull(importer.status.value.last)
            anki.readFailure = AnkiFailure.NO_PERMISSION
            importer.start()
            val failure = withTimeout(5000) { importer.status.first { !it.running } }
            assertEquals(AnkiFailure.NO_PERMISSION, failure.failure)
            assertEquals(AnkiImportSummary(now, counts), failure.last)
            anki.readFailure = null
            anki.notes.add(note(1, "casa", "Haus"))
            importer.start()
            val done = withTimeout(5000) { importer.status.first { !it.running } }
            assertNull(done.failure)
            assertEquals(AnkiImportSummary(now, AnkiImportResult.Done(reserved = 1)), done.last)
            val restarted = importer()
            anki.readFailure = AnkiFailure.FAILED
            restarted.start()
            assertEquals(done.last, withTimeout(5000) { restarted.status.first { !it.running } }.last)
        }

    @After
    fun close() = database.close()

    /** A note of type "Einfach (und umgekehrte Richtung)": ord 0 asks field 0, ord 1 field 1. */
    private fun note(
        id: Long,
        front: String,
        back: String,
        type0: Int = 0,
        type1: Int = 0,
        interval: Int = 30,
        queue: Int = 0,
    ) = AnkiNote(
        id = id,
        guid = "guid-$id",
        modelId = 1,
        fields = listOf(front, back),
        cards =
            listOf(type0, type1).mapIndexed { ord, type ->
                AnkiCard(
                    noteId = id,
                    ord = ord,
                    deckId = DECK,
                    type = type,
                    queue = queue,
                    intervalDays = if (type >= 2) interval else 0,
                    reps = 3,
                    lapses = 1,
                    sm2Factor = 2500,
                    lastReviewSeconds =
                        if (type >=
                            2
                        ) {
                            now.minus(Duration.ofDays(interval.toLong())).epochSecond
                        } else {
                            null
                        },
                    fsrsStability = null,
                    fsrsDifficulty = null,
                )
            },
    )

    @Test
    fun `a unique learned note is taken over with its state and suspended`() =
        runTest {
            anki.notes += note(1, "la casa", "das Haus", type0 = 2, type1 = 2, interval = 30)

            val result = importer().run()

            assertEquals(AnkiImportResult.Done(imported = 1), result)
            val stored = progress.progress("es-1")!!
            assertEquals(3, stored.stage)
            assertEquals(LearningStatus.IN_TRAINING, stored.status)
            val link = links.all().single()
            assertEquals(AnkiLinkKind.IMPORTED, link.kind)
            assertEquals(30, link.intervalDays)
            assertTrue(link.suspendConfirmed)
            assertEquals(listOf(1L), anki.suspended)
        }

    @Test
    fun `new notes are reserved in the order of Anki`() =
        runTest {
            anki.notes += note(20, "el gato", "die Katze")
            anki.notes += note(10, "der Hund", "el perro")

            assertEquals(AnkiImportResult.Done(reserved = 2), importer().run())
            assertEquals(listOf("es-2", "es-3"), database.reservations().ids())
            assertNull(progress.progress("es-2"))
        }

    @Test
    fun `ambiguous, missing and unsupported notes wait in Anki and are not suspended`() =
        runTest {
            anki.notes += note(1, "banco", "Bank")
            anki.notes += note(2, "mesa", "Tisch")
            anki.notes += AnkiNote(3, "guid-3", 2, listOf("casa", "Haus", "Beispiel"), emptyList())

            assertEquals(AnkiImportResult.Done(pending = 3), importer().run())
            assertEquals(emptyList<Any>(), links.all())
            assertEquals(emptyList<Long>(), anki.suspended)
        }

    @Test
    fun `own words are matched too`() =
        runTest {
            anki.notes += note(1, "plaudern", "charlar", type1 = 2)

            assertEquals(AnkiImportResult.Done(imported = 1), importer().run())
            // Spanish at the back: ord 1 recognises, so only the recognition card is learned.
            assertEquals(2, progress.progress("personal:es:1")?.stage)
        }

    @Test
    fun `an existing state wins, duplicates only get the link`() =
        runTest {
            anki.notes += note(1, "la casa", "das Haus", type0 = 2, type1 = 2, interval = 5)
            anki.notes += note(2, "casa", "Haus", type0 = 2, type1 = 2, interval = 90)

            assertEquals(AnkiImportResult.Done(imported = 1, existing = 1), importer().run())
            assertEquals(2, progress.progress("es-1")?.stage)
            assertEquals(listOf(1L, 2L), anki.suspended)
        }

    @Test
    fun `notes with a link are not looked at again`() =
        runTest {
            anki.notes += note(1, "la casa", "das Haus", type0 = 2)
            importer().run()

            assertEquals(AnkiImportResult.Done(), importer().run())
            assertEquals(1, links.all().size)
            assertEquals(listOf(1L), anki.suspended)
        }

    @Test
    fun `cards suspended before the takeover are left alone`() =
        runTest {
            anki.notes += note(1, "la casa", "das Haus", queue = -1)

            assertEquals(AnkiImportResult.Done(), importer().run())
            assertEquals(emptyList<Any>(), links.all())
        }

    @Test
    fun `a failed suspend is tried again at the next start, a confirmed one never`() =
        runTest {
            anki.notes += note(1, "la casa", "das Haus")
            anki.suspendWorks = false
            assertEquals(AnkiImportResult.Done(reserved = 1, suspendFailed = 1), importer().run())
            assertTrue(!links.all().single().suspendConfirmed)

            anki.suspendWorks = true
            assertEquals(AnkiImportResult.Done(), importer().run())
            assertTrue(links.all().single().suspendConfirmed)

            importer().run()
            assertEquals(listOf(1L, 1L), anki.suspendRequests)
        }

    @Test
    fun `many words due at once are spread over the next learning days`() =
        runTest {
            val spanish = listOf("casa" to "Haus", "perro" to "Hund", "gato" to "Katze")
            spanish.forEachIndexed { index, (es, de) ->
                anki.notes += note(index + 1L, es, de, type0 = 2, type1 = 2, interval = 30 + index * 10)
            }
            // Last reviews lie one interval back, so all three are due now.

            val result = importer(perDay = 1).run()

            assertEquals(AnkiImportResult.Done(imported = 3, postponed = 2), result)
            val dues = listOf("es-1", "es-2", "es-3").map { progress.progress(it)!!.card.due }
            assertEquals(1, dues.count { !it.isAfter(now) })
        }

    @Test
    fun `switched off, without decks or without AnkiDroid nothing happens`() =
        runTest {
            anki.notes += note(1, "la casa", "das Haus")
            store.stored = AnkiSettings(enabled = false, deckIds = setOf(DECK))
            assertEquals(AnkiImportResult.NotRun, importer().run())
            store.stored = AnkiSettings(enabled = true)
            assertEquals(AnkiImportResult.NotRun, importer().run())
            store.stored = AnkiSettings(enabled = true, deckIds = setOf(DECK))
            anki.availability = AnkiAvailability.NO_PERMISSION
            assertEquals(AnkiImportResult.NotRun, importer().run())
            assertEquals(emptyList<Any>(), links.all())
        }

    @Test
    fun `a failure reading AnkiDroid is reported`() =
        runTest {
            anki.readFailure = AnkiFailure.TOO_OLD

            assertEquals(AnkiImportResult.Failed(AnkiFailure.TOO_OLD), importer().run())
        }

    @Test
    fun `the review list holds the open notes with their candidates, sorted as in Anki`() =
        runTest {
            anki.notes += note(3, "mesa", "Tisch")
            anki.notes += note(2, "banco", "Bank")
            anki.notes += note(1, "la casa", "das Haus")
            anki.notes += AnkiNote(4, "guid-4", 2, listOf("casa", "Haus", "x"), emptyList())
            val importer = importer()
            importer.run()
            assertEquals(3, importer.pending.value)

            val notes = (importer.pendingNotes() as AnkiResult.Success).value

            assertEquals(listOf(2L, 3L, 4L), notes.map { it.note.id })
            val banco = notes[0]
            assertEquals(AnkiPendingReason.AMBIGUOUS, banco.reason)
            assertEquals(0, banco.spanishField)
            assertEquals(
                listOf(
                    AnkiPendingCandidate("es-4", 0, "banco", "die Bank"),
                    AnkiPendingCandidate("es-5", 0, "banco", "die Bank (Sitz)"),
                ),
                banco.candidates,
            )
            assertEquals(AnkiPendingReason.NO_MATCH, notes[1].reason)
            assertEquals(AnkiPendingReason.UNSUPPORTED, notes[2].reason)
            assertEquals(3, importer.pending.value)
        }

    @Test
    fun `the side is preset from the candidates, else from the typical characters`() =
        runTest {
            anki.notes += note(1, "der Bär", "el oso")
            anki.notes += note(2, "Hund", "can")

            val notes = (importer().pendingNotes() as AnkiResult.Success).value

            assertEquals(listOf(1, 1), notes.map { it.spanishField })
            // "Hund" only fits on the German side: Spanish is then the other field.
            assertEquals(listOf(AnkiPendingCandidate("es-2", 1, "perro", "der Hund")), notes[1].candidates)
            assertEquals(AnkiPendingReason.ONE_SIDE, notes[1].reason)
        }

    @Test
    fun `assigning a note takes it over with its state and suspends it`() =
        runTest {
            anki.notes += note(1, "banco", "Bank", type0 = 2, type1 = 2, interval = 30)
            val importer = importer()
            importer.run()
            val note = (importer.pendingNotes() as AnkiResult.Success).value.single()

            assertTrue(importer.assign(note, "es-5", spanishField = 0))

            assertEquals(3, progress.progress("es-5")?.stage)
            assertEquals(AnkiLinkKind.IMPORTED, links.all().single().kind)
            assertTrue(links.all().single().suspendConfirmed)
            assertEquals(listOf(1L), anki.suspended)
            assertEquals(0, importer.pending.value)
            assertEquals(emptyList<AnkiPendingNote>(), (importer.pendingNotes() as AnkiResult.Success).value)
        }

    @Test
    fun `an own word saved for a note is assigned like an entry`() =
        runTest {
            anki.notes += note(1, "mesa", "Tisch")
            val importer = importer()
            val note = (importer.pendingNotes() as AnkiResult.Success).value.single()

            assertTrue(importer.assign(note, "personal:es:2", spanishField = 0))

            assertEquals(listOf("personal:es:2"), database.reservations().ids())
        }

    @Test
    fun `skipping keeps the note active in Anki and out of the list`() =
        runTest {
            anki.notes += note(1, "mesa", "Tisch")
            val importer = importer()
            val note = (importer.pendingNotes() as AnkiResult.Success).value.single()

            assertTrue(importer.skip(note))

            assertEquals(AnkiLinkKind.SKIPPED, links.all().single().kind)
            assertNull(links.all().single().entryId)
            assertEquals(emptyList<Long>(), anki.suspendRequests)
            assertEquals(emptyList<AnkiPendingNote>(), (importer.pendingNotes() as AnkiResult.Success).value)
            assertEquals(AnkiImportResult.Done(), importer.run())
            assertEquals(emptyList<Long>(), anki.suspendRequests)
            assertTrue(!importer.skip(note))
        }

    private class MemoryAnki : AnkiDroid {
        val notes = mutableListOf<AnkiNote>()
        var availability = AnkiAvailability.READY
        var readFailure: AnkiFailure? = null
        var suspendWorks = true
        val suspendRequests = mutableListOf<Long>()
        val suspended = mutableListOf<Long>()

        override fun availability() = availability

        override suspend fun decks() = AnkiResult.Success(listOf(AnkiDeck(DECK, "Test")))

        override suspend fun notes(deckIds: Set<Long>): AnkiResult<List<AnkiNote>> =
            readFailure?.let { AnkiResult.Failure(it) }
                ?: AnkiResult.Success(
                    notes.filter { note ->
                        note.cards.isEmpty() ||
                            note.cards.any { it.deckId in deckIds }
                    },
                )

        override suspend fun suspendNote(noteId: Long): AnkiResult<Unit> {
            suspendRequests += noteId
            if (!suspendWorks) return AnkiResult.Failure(AnkiFailure.NOT_SUSPENDED)
            suspended += noteId
            val index = notes.indexOfFirst { it.id == noteId }
            notes[index] = notes[index].let { note -> note.copy(cards = note.cards.map { it.copy(queue = -1) }) }
            return AnkiResult.Success(Unit)
        }
    }

    private companion object {
        const val DECK = 7L
    }
}
