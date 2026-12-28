package de.dtonal.sprachgarten.core.data.anki

import android.app.Application
import android.content.pm.PackageInfo
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.data.anki.FakeAnkiProvider.FakeCard
import de.dtonal.sprachgarten.core.data.anki.FakeAnkiProvider.FakeDeck
import de.dtonal.sprachgarten.core.data.anki.FakeAnkiProvider.FakeNote
import de.dtonal.sprachgarten.core.model.AnkiCard
import de.dtonal.sprachgarten.core.model.AnkiDeck
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Reading and suspending through AnkiDroid's provider, against a stand-in with made-up notes (SG-81.1). */
@RunWith(RobolectricTestRunner::class)
internal class ContentResolverAnkiDroidTest {
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val anki = ContentResolverAnkiDroid(application)
    private lateinit var provider: FakeAnkiProvider

    @Before
    fun setUp() {
        provider = Robolectric.setupContentProvider(FakeAnkiProvider::class.java, AnkiDroidContract.AUTHORITY)
    }

    private fun install(versionName: String = "2.24.0") {
        shadowOf(application.packageManager).installPackage(
            PackageInfo().apply {
                packageName = AnkiDroidContract.PACKAGE
                this.versionName = versionName
            },
        )
    }

    private fun grant() = shadowOf(application).grantPermissions(AnkiDroidContract.PERMISSION)

    private fun ready() {
        install()
        grant()
    }

    private fun spanishDeck() {
        provider.decks += FakeDeck(10, "Spanisch")
        provider.decks += FakeDeck(20, "anderes")
        provider.notes += FakeNote(1, "guid-a", listOf("la casa", "das Haus"))
        provider.notes += FakeNote(2, "guid-b", listOf("der Hund", "el perro"))
        provider.notes += FakeNote(3, "guid-c", listOf("anders", "otro"))
        provider.cards +=
            FakeCard(
                noteId = 1,
                ord = 0,
                deckId = 10,
                queue = 2,
                type = 2,
                interval = 30,
                reps = 8,
                lapses = 1,
                factor = 2500,
                lastReview = 1_700_000_000,
                stability = 41.5,
                difficulty = 5.25,
            )
        provider.cards += FakeCard(noteId = 1, ord = 1, deckId = 10, queue = 0)
        provider.cards += FakeCard(noteId = 2, ord = 1, deckId = 10, queue = 1, type = 1, reps = 2)
        provider.cards += FakeCard(noteId = 2, ord = 0, deckId = 10)
        provider.cards += FakeCard(noteId = 3, ord = 0, deckId = 20)
    }

    @Test
    fun `availability follows installation, version and access`() {
        assertEquals(AnkiAvailability.NOT_INSTALLED, anki.availability())
        install("2.23.4")
        assertEquals(AnkiAvailability.TOO_OLD, anki.availability())
        install("2.24.0")
        assertEquals(AnkiAvailability.NO_PERMISSION, anki.availability())
        grant()
        assertEquals(AnkiAvailability.READY, anki.availability())
    }

    @Test
    fun `version names from 2_24_0 on carry the learning state`() {
        assertTrue(AnkiDroidVersion.supportsLearningState("2.24.0"))
        assertTrue(AnkiDroidVersion.supportsLearningState("2.24.0beta2"))
        assertTrue(AnkiDroidVersion.supportsLearningState("2.25"))
        assertTrue(AnkiDroidVersion.supportsLearningState("3.0.1"))
        assertTrue(!AnkiDroidVersion.supportsLearningState("2.23.9"))
        assertTrue(!AnkiDroidVersion.supportsLearningState("1.99.0"))
        assertTrue(!AnkiDroidVersion.supportsLearningState("unbekannt"))
        assertTrue(!AnkiDroidVersion.supportsLearningState(null))
    }

    @Test
    fun `decks are listed by name without filtered decks`() =
        runBlocking {
            ready()
            provider.decks += FakeDeck(2, "zweiter")
            provider.decks += FakeDeck(3, "Gefiltert", dynamic = true)
            provider.decks += FakeDeck(1, "Erster")

            assertEquals(AnkiResult.Success(listOf(AnkiDeck(1, "Erster"), AnkiDeck(2, "zweiter"))), anki.decks())
        }

    @Test
    fun `notes of the chosen decks come with their cards and learning state`() =
        runBlocking {
            ready()
            spanishDeck()

            val notes = (anki.notes(setOf(10)) as AnkiResult.Success).value

            assertEquals(listOf("guid-a", "guid-b"), notes.map { it.guid }.sorted())
            val house = notes.single { it.guid == "guid-a" }
            assertEquals(listOf("la casa", "das Haus"), house.fields)
            assertEquals(listOf(0, 1), house.cards.map { it.ord })
            assertEquals(
                AnkiCard(
                    noteId = 1,
                    ord = 0,
                    deckId = 10,
                    type = 2,
                    queue = 2,
                    intervalDays = 30,
                    reps = 8,
                    lapses = 1,
                    sm2Factor = 2500,
                    lastReviewSeconds = 1_700_000_000,
                    fsrsStability = 41.5,
                    fsrsDifficulty = 5.25,
                ),
                house.cards.first(),
            )
            // Without FSRS state and review time AnkiDroid gives null.
            val newCard = house.cards.last()
            assertNull(newCard.fsrsStability)
            assertNull(newCard.fsrsDifficulty)
            assertNull(newCard.lastReviewSeconds)
            assertEquals(listOf(0, 1), notes.single { it.guid == "guid-b" }.cards.map { it.ord })
        }

    @Test
    fun `no decks or decks without notes give no notes`() =
        runBlocking {
            ready()
            spanishDeck()

            assertEquals(AnkiResult.Success(emptyList<Any>()), anki.notes(emptySet()))
            assertEquals(AnkiResult.Success(emptyList<Any>()), anki.notes(setOf(99)))
            assertEquals(1, (anki.notes(setOf(10, 20)) as AnkiResult.Success).value.count { it.guid == "guid-c" })
        }

    @Test
    fun `missing learning-state columns are reported as too old`() =
        runBlocking {
            // The version name looks fine, but AnkiDroid rejects the columns.
            ready()
            spanishDeck()
            provider.withoutLearningState = true

            assertEquals(AnkiResult.Failure(AnkiFailure.TOO_OLD), anki.notes(setOf(10)))
        }

    @Test
    fun `without access nothing is read`() =
        runBlocking {
            install()
            spanishDeck()

            assertEquals(AnkiResult.Failure(AnkiFailure.NO_PERMISSION), anki.notes(setOf(10)))
            assertEquals(AnkiResult.Failure(AnkiFailure.NO_PERMISSION), anki.decks())
            assertEquals(AnkiResult.Failure(AnkiFailure.NO_PERMISSION), anki.suspendNote(1))
        }

    @Test
    fun `access revoked while reading is reported, not thrown`() =
        runBlocking {
            ready()
            spanishDeck()
            shadowOf(application).denyPermissions(AnkiDroidContract.PERMISSION)

            assertEquals(AnkiResult.Failure(AnkiFailure.NO_PERMISSION), anki.notes(setOf(10)))
        }

    @Test
    fun `without AnkiDroid or with an old version nothing is read`() =
        runBlocking {
            assertEquals(AnkiResult.Failure(AnkiFailure.NOT_INSTALLED), anki.decks())
            install("2.23.0")
            grant()
            assertEquals(AnkiResult.Failure(AnkiFailure.TOO_OLD), anki.notes(setOf(10)))
        }

    @Test
    fun `a broken AnkiDroid is reported as failed`() =
        runBlocking {
            ready()
            provider.broken = true

            assertEquals(AnkiResult.Failure(AnkiFailure.FAILED), anki.decks())
        }

    @Test
    fun `suspending a note suspends all its cards and checks them`() =
        runBlocking {
            ready()
            spanishDeck()

            assertEquals(AnkiResult.Success(Unit), anki.suspendNote(1))

            assertEquals(listOf(1L to 0, 1L to 1), provider.suspendRequests)
            assertTrue(provider.cards.filter { it.noteId == 1L }.all { it.queue == -1 })
            assertTrue(provider.cards.filter { it.noteId == 2L }.none { it.queue == -1 })
        }

    @Test
    fun `cards already suspended are not asked again`() =
        runBlocking {
            ready()
            spanishDeck()
            provider.cards.first { it.noteId == 1L && it.ord == 0 }.queue = -1

            assertEquals(AnkiResult.Success(Unit), anki.suspendNote(1))
            assertEquals(listOf(1L to 1), provider.suspendRequests)
        }

    @Test
    fun `a suspend swallowed by AnkiDroid is reported`() =
        runBlocking {
            ready()
            spanishDeck()
            provider.suspendIgnored = true

            assertEquals(AnkiResult.Failure(AnkiFailure.NOT_SUSPENDED), anki.suspendNote(1))
        }

    @Test
    fun `suspending a note without cards is reported as missing`() =
        runBlocking {
            ready()
            spanishDeck()

            assertEquals(AnkiResult.Failure(AnkiFailure.NOTE_MISSING), anki.suspendNote(42))
        }
}
