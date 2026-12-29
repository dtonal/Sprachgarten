package de.dtonal.sprachgarten.core.ui.start

import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.anki.AnkiImportStatus
import de.dtonal.sprachgarten.core.data.anki.AnkiImportTrigger
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.LearningProgress
import de.dtonal.sprachgarten.core.session.NOW
import de.dtonal.sprachgarten.core.session.ProgressOverview
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.esId
import de.dtonal.sprachgarten.core.session.lexiconEntry
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.ui.FakeSpeechOutput
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
internal class StartViewModelTest {
    private val speech = FakeSpeechOutput()
    private val soundSetting = SoundSetting()
    private val spanish = Locale.forLanguageTag("es-ES")
    private val progress = FakeProgress()
    private val lexicon = FakeLexicon((1..5).map { lexiconEntry(esId(it), rank = it) } + lexiconEntry("sv-000001", 1))

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private val occasions = mutableListOf<Pair<String, AiRequestOccasion>>()
    private var ankiStarts = 0
    private val ankiPending = MutableStateFlow(0)

    @Test
    fun `opening the app starts the background generation of gap sentences`() =
        runTest {
            viewModel()

            assertEquals(listOf("es-ES" to AiRequestOccasion.APP_START), occasions)
        }

    @Test
    fun `offers the session budgets and starts with 10 minutes`() =
        runTest {
            val state = viewModel().state.value

            assertEquals(spanish, state.locale)
            assertEquals(listOf(5, 10, 20, 30), state.budgetsMinutes)
            assertEquals(10, state.selectedBudgetMinutes)
        }

    @Test
    fun `without 10 minutes on offer the shortest budget is chosen`() =
        runTest {
            val state = viewModel(SessionRules(sessionBudgetsMinutes = listOf(30, 15))).state.value

            assertEquals(listOf(15, 30), state.budgetsMinutes)
            assertEquals(15, state.selectedBudgetMinutes)
        }

    @Test
    fun `the learner chooses another budget`() =
        runTest {
            val viewModel = viewModel()

            viewModel.selectBudget(20)
            assertEquals(20, viewModel.state.value.selectedBudgetMinutes)

            viewModel.selectBudget(7)
            assertEquals(20, viewModel.state.value.selectedBudgetMinutes)
        }

    @Test
    fun `shows the progress in the language taught`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            store("sv-000001", LearningStatus.MASTERED)

            val state = viewModel().state.value

            assertEquals(LearningProgress(inTraining = 1, mastered = 1), state.progress)
        }

    @Test
    fun `refreshing counts the progress of the session just ended`() =
        runTest {
            val viewModel = viewModel()
            assertEquals(LearningProgress(inTraining = 0, mastered = 0), viewModel.state.value.progress)

            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.IN_TRAINING)
            viewModel.refreshProgress()

            assertEquals(LearningProgress(inTraining = 2, mastered = 0), viewModel.state.value.progress)
        }

    @Test
    fun `checks the voice of the language taught on start`() =
        runTest {
            speech.availability = SpeechAvailability.MISSING_DATA

            val state = viewModel().state.value

            assertEquals(listOf(spanish), speech.checked)
            assertEquals(SpeechAvailability.MISSING_DATA, state.speech)
        }

    @Test
    fun `checks the voice again when the app comes back`() =
        runTest {
            speech.availability = SpeechAvailability.MISSING_DATA
            val viewModel = viewModel()

            // Installed in the settings while the app was in the background (SG-37).
            speech.availability = SpeechAvailability.AVAILABLE
            viewModel.onForeground()
            assertEquals(SpeechAvailability.AVAILABLE, viewModel.state.value.speech)

            speech.availability = SpeechAvailability.MISSING_DATA
            viewModel.onForeground()
            assertEquals(SpeechAvailability.MISSING_DATA, viewModel.state.value.speech)
            assertEquals(listOf(spanish, spanish, spanish), speech.checked)
        }

    @Test
    fun `sound is on until the learner switches it off`() =
        runTest {
            val viewModel = viewModel()
            assertFalse(viewModel.state.value.soundOff)

            viewModel.setSoundOff(true)

            assertTrue(viewModel.state.value.soundOff)
            assertTrue(soundSetting.soundOff.value)
            viewModel.setSoundOff(false)
            assertFalse(viewModel.state.value.soundOff)
        }

    @Test
    fun `the app start begins the takeover from AnkiDroid once`() {
        viewModel()

        assertEquals(1, ankiStarts)
    }

    @Test
    fun `shows how many notes from AnkiDroid wait for the review list`() =
        runTest {
            val viewModel = viewModel()
            assertEquals(0, viewModel.state.value.ankiPending)

            ankiPending.value = 3

            assertEquals(3, viewModel.state.value.ankiPending)
        }

    @Test
    fun `follows the sound switched during a session`() =
        runTest {
            val viewModel = viewModel()

            soundSetting.setSoundOff(true)

            assertTrue(viewModel.state.value.soundOff)
        }

    private fun viewModel(rules: SessionRules = SessionRules.DEFAULT) =
        StartViewModel(
            overview = ProgressOverview(progress, lexicon),
            speech = speech,
            soundSetting = soundSetting,
            rules = rules,
            languageModules = LanguageModules(setOf(SpanishLanguageModule)),
            aiContent = { tag, occasion -> occasions += tag to occasion },
            ankiImport =
                object : AnkiImportTrigger {
                    override val pending = ankiPending
                    override val status = MutableStateFlow(AnkiImportStatus())

                    override fun start() {
                        ankiStarts++
                    }
                },
        )

    private fun store(
        entryId: String,
        status: LearningStatus,
    ) {
        progress.stored[entryId] = EntryProgress(entryId, stage = 2, status = status, card = FsrsCard.new(NOW))
    }
}
