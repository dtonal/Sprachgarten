package de.dtonal.sprachgarten.core.ui.anki

import de.dtonal.sprachgarten.core.data.anki.AnkiAvailability
import de.dtonal.sprachgarten.core.data.anki.AnkiDroid
import de.dtonal.sprachgarten.core.data.anki.AnkiFailure
import de.dtonal.sprachgarten.core.data.anki.AnkiImportStatus
import de.dtonal.sprachgarten.core.data.anki.AnkiImportTrigger
import de.dtonal.sprachgarten.core.data.anki.AnkiResult
import de.dtonal.sprachgarten.core.data.anki.AnkiSettings
import de.dtonal.sprachgarten.core.data.anki.AnkiSettingsRepository
import de.dtonal.sprachgarten.core.data.anki.AnkiSettingsStore
import de.dtonal.sprachgarten.core.model.AnkiDeck
import de.dtonal.sprachgarten.core.model.AnkiNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class AnkiSettingsViewModelTest {
    private class MemoryStore(
        var stored: AnkiSettings = AnkiSettings(),
    ) : AnkiSettingsStore {
        override fun load() = stored

        override fun save(settings: AnkiSettings) {
            stored = settings
        }
    }

    private class FakeAnki(
        var availability: AnkiAvailability = AnkiAvailability.READY,
        var decks: AnkiResult<List<AnkiDeck>> =
            AnkiResult.Success(
                listOf(AnkiDeck(1, "Spanisch"), AnkiDeck(2, "Reise")),
            ),
    ) : AnkiDroid {
        var deckReads = 0

        override fun availability() = availability

        override suspend fun decks(): AnkiResult<List<AnkiDeck>> {
            deckReads++
            return decks
        }

        override suspend fun notes(deckIds: Set<Long>): AnkiResult<List<AnkiNote>> = AnkiResult.Success(emptyList())

        override suspend fun suspendNote(noteId: Long): AnkiResult<Unit> = AnkiResult.Success(Unit)
    }

    private val importer =
        object : AnkiImportTrigger {
            override val pending = MutableStateFlow(0)
            override val status = MutableStateFlow(AnkiImportStatus())
            var starts = 0

            override fun start() {
                starts++
                status.value = AnkiImportStatus(running = true)
            }
        }

    @Test
    fun onlyStartsWithChosenDeckAndWhileIdle() {
        val model = viewModel()
        model.setEnabled(true)
        model.importNow()
        assertEquals(0, importer.starts)
        model.setDeckChosen(1, true)
        model.importNow()
        model.importNow()
        assertTrue(model.state.value.takeover.running)
        assertEquals(1, importer.starts)
        importer.status.value = AnkiImportStatus(failure = AnkiFailure.FAILED)
        assertTrue(model.state.value.canImport)
        assertEquals(AnkiFailure.FAILED, model.state.value.takeover.failure)
    }

    private val store = MemoryStore()
    private val anki = FakeAnki()

    private fun viewModel() = AnkiSettingsViewModel(anki, AnkiSettingsRepository(store), importer)

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    @Test
    fun `switched off nothing is read from AnkiDroid`() {
        val viewModel = viewModel()
        viewModel.refresh()

        assertFalse(viewModel.state.value.enabled)
        assertNull(viewModel.state.value.decks)
        assertEquals(0, anki.deckReads)
    }

    @Test
    fun `switching on asks for the access only when it is missing`() {
        anki.availability = AnkiAvailability.NO_PERMISSION
        val viewModel = viewModel()
        viewModel.refresh()
        assertFalse(viewModel.state.value.askPermission)

        viewModel.setEnabled(true)
        assertTrue(viewModel.state.value.askPermission)
        assertTrue(store.stored.enabled)

        // Granted in the system dialog.
        anki.availability = AnkiAvailability.READY
        viewModel.permissionAnswered()
        assertFalse(viewModel.state.value.askPermission)
        assertEquals(AnkiAvailability.READY, viewModel.state.value.availability)
        assertEquals(
            2,
            viewModel.state.value.decks
                ?.size,
        )
    }

    @Test
    fun `a refused access can be asked again`() {
        anki.availability = AnkiAvailability.NO_PERMISSION
        val viewModel = viewModel()
        viewModel.setEnabled(true)
        viewModel.permissionAnswered()
        assertEquals(AnkiAvailability.NO_PERMISSION, viewModel.state.value.availability)
        assertFalse(viewModel.state.value.askPermission)

        viewModel.requestPermission()
        assertTrue(viewModel.state.value.askPermission)
    }

    @Test
    fun `switching on with access granted lists the decks without asking`() {
        val viewModel = viewModel()
        viewModel.setEnabled(true)

        assertFalse(viewModel.state.value.askPermission)
        assertEquals(
            listOf("Spanisch", "Reise"),
            viewModel.state.value.decks
                ?.map { it.name },
        )
    }

    @Test
    fun `missing or old AnkiDroid shows why and asks nothing`() {
        anki.availability = AnkiAvailability.NOT_INSTALLED
        val viewModel = viewModel()
        viewModel.setEnabled(true)
        assertEquals(AnkiAvailability.NOT_INSTALLED, viewModel.state.value.availability)
        assertFalse(viewModel.state.value.askPermission)

        anki.availability = AnkiAvailability.TOO_OLD
        viewModel.refresh()
        assertEquals(AnkiAvailability.TOO_OLD, viewModel.state.value.availability)
        assertEquals(0, anki.deckReads)
    }

    @Test
    fun `only the IDs of chosen decks are stored`() {
        val viewModel = viewModel()
        viewModel.setEnabled(true)

        viewModel.setDeckChosen(1, true)
        viewModel.setDeckChosen(2, true)
        viewModel.setDeckChosen(2, false)

        assertEquals(setOf(1L), store.stored.deckIds)
        assertEquals(setOf(1L), viewModel.state.value.chosenDeckIds)
    }

    @Test
    fun `switching off keeps the chosen decks`() {
        store.stored = AnkiSettings(enabled = true, deckIds = setOf(1))
        val viewModel = viewModel()

        viewModel.setEnabled(false)
        assertEquals(AnkiSettings(enabled = false, deckIds = setOf(1)), store.stored)
        assertFalse(viewModel.state.value.enabled)
    }

    @Test
    fun `a failed read shows a hint, a revoked access the access hint`() {
        anki.decks = AnkiResult.Failure(AnkiFailure.FAILED)
        val viewModel = viewModel()
        viewModel.setEnabled(true)
        assertTrue(viewModel.state.value.decksFailed)

        anki.decks = AnkiResult.Failure(AnkiFailure.NO_PERMISSION)
        anki.availability = AnkiAvailability.NO_PERMISSION
        // The check happens right after the failed read, here simulated by a revoke between both.
        val revoked =
            object : AnkiDroid by anki {
                private var checks = 0

                override fun availability() =
                    if (checks++ ==
                        0
                    ) {
                        AnkiAvailability.READY
                    } else {
                        AnkiAvailability.NO_PERMISSION
                    }
            }
        val second = AnkiSettingsViewModel(revoked, AnkiSettingsRepository(store), importer)
        second.refresh()
        assertFalse(second.state.value.decksFailed)
        assertEquals(AnkiAvailability.NO_PERMISSION, second.state.value.availability)
    }
}
