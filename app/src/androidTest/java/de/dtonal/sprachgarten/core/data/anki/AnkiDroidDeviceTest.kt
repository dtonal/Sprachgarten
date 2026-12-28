package de.dtonal.sprachgarten.core.data.anki

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks the link against a real AnkiDroid on the device (SG-81.1 AC #5): the learning-state
 * columns arrive and suspending works. Runs only if AnkiDroid 2.24.0+ is installed and has a deck
 * named [TEST_DECK] (or the instrumentation argument `ankiTestDeck`) with made-up notes; otherwise
 * it is skipped. It suspends one note of that deck and never touches other decks.
 */
@RunWith(AndroidJUnit4::class)
class AnkiDroidDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val anki = ContentResolverAnkiDroid(instrumentation.targetContext)
    private val testDeck = InstrumentationRegistry.getArguments().getString("ankiTestDeck") ?: TEST_DECK

    @Before
    fun grantAccess() {
        assumeTrue("AnkiDroid not installed", anki.availability() != AnkiAvailability.NOT_INSTALLED)
        assumeTrue("AnkiDroid older than 2.24.0", anki.availability() != AnkiAvailability.TOO_OLD)
        instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName,
            AnkiDroidContract.PERMISSION,
        )
        assertEquals(AnkiAvailability.READY, anki.availability())
    }

    @Test
    fun readsTheLearningStateAndSuspendsANote() =
        runBlocking {
            val decks = (anki.decks() as AnkiResult.Success).value
            val deck = decks.firstOrNull { it.name == testDeck }
            assumeTrue("No deck named $testDeck", deck != null)

            val notes = anki.notes(setOf(deck!!.id))
            assertTrue("Reading failed: $notes", notes is AnkiResult.Success)
            val read = (notes as AnkiResult.Success).value
            assertTrue("No notes in $testDeck", read.isNotEmpty())
            read.forEach { note ->
                assertTrue(note.guid.isNotBlank())
                assertTrue(note.cards.isNotEmpty())
            }

            val active = read.firstOrNull { note -> note.cards.none { it.suspended } }
            assumeTrue("All notes in $testDeck are suspended already", active != null)
            assertEquals(AnkiResult.Success(Unit), anki.suspendNote(active!!.id))

            val after = (anki.notes(setOf(deck.id)) as AnkiResult.Success).value.single { it.id == active.id }
            assertTrue(after.cards.all { it.suspended })
        }

    private companion object {
        const val TEST_DECK = "Sprachgarten-Test"
    }
}
