package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.session.FakeAnswerLog
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.LoadWordDetails
import de.dtonal.sprachgarten.core.session.NOW
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.WordHolds
import de.dtonal.sprachgarten.core.session.WordOverview
import de.dtonal.sprachgarten.core.session.answer
import de.dtonal.sprachgarten.core.session.esId
import de.dtonal.sprachgarten.core.session.lexiconEntry
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class WordsViewModelTest {
    private val progress = FakeProgress()
    private val lexicon =
        FakeLexicon((1..4).map { lexiconEntry(esId(it), rank = it) } + lexiconEntry("sv-000001", rank = 1))

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    @Test
    fun `nothing is loaded before the overview is opened`() =
        runTest {
            val state = viewModel().state.value

            assertNull(state.words)
            assertEquals(emptyList<Any>(), state.shownWords)
            assertEquals(WordFilter.ALL, state.filter)
            assertEquals(0, state.counts.getValue(WordFilter.ALL))
        }

    @Test
    fun `without progress the list is empty`() =
        runTest {
            val viewModel = viewModel()

            viewModel.refresh()

            assertEquals(emptyList<Any>(), viewModel.state.value.words)
        }

    @Test
    fun `shows the learned words of the language taught with counts per status`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            store(esId(3), LearningStatus.IN_TRAINING)
            store("sv-000001", LearningStatus.MASTERED)
            val viewModel = viewModel()

            viewModel.refresh()

            val state = viewModel.state.value
            assertEquals(listOf(esId(1), esId(2), esId(3)), state.shownWords.map { it.entryId })
            assertEquals(
                mapOf(
                    WordFilter.ALL to 3,
                    WordFilter.IN_TRAINING to 2,
                    WordFilter.MASTERED to 1,
                    WordFilter.PAUSED to 0,
                    WordFilter.BLOCKED to 0,
                ),
                state.counts,
            )
        }

    @Test
    fun `filters by status`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            store(esId(3), LearningStatus.IN_TRAINING)
            val viewModel = viewModel()
            viewModel.refresh()

            viewModel.selectFilter(WordFilter.MASTERED)
            assertEquals(
                listOf(esId(2)),
                viewModel.state.value.shownWords
                    .map { it.entryId },
            )

            viewModel.selectFilter(WordFilter.IN_TRAINING)
            assertEquals(
                listOf(esId(1), esId(3)),
                viewModel.state.value.shownWords
                    .map { it.entryId },
            )

            viewModel.selectFilter(WordFilter.ALL)
            assertEquals(3, viewModel.state.value.shownWords.size)
            // The counts do not depend on the filter.
            assertEquals(
                2,
                viewModel.state.value.counts
                    .getValue(WordFilter.IN_TRAINING),
            )
        }

    @Test
    fun `refreshing includes the sessions since and keeps the filter`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            val viewModel = viewModel()
            viewModel.refresh()
            viewModel.selectFilter(WordFilter.MASTERED)
            assertEquals(emptyList<Any>(), viewModel.state.value.shownWords)

            store(esId(1), LearningStatus.MASTERED)
            store(esId(4), LearningStatus.IN_TRAINING)
            viewModel.refresh()

            assertEquals(WordFilter.MASTERED, viewModel.state.value.filter)
            assertEquals(
                listOf(esId(1)),
                viewModel.state.value.shownWords
                    .map { it.entryId },
            )
            assertEquals(
                2,
                viewModel.state.value.counts
                    .getValue(WordFilter.ALL),
            )
        }

    @Test
    fun `viewing changes no learning progress`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            val before = progress.stored.toMap()
            val viewModel = viewModel()

            viewModel.refresh()
            WordFilter.entries.forEach(viewModel::selectFilter)

            assertEquals(before, progress.stored)
            assertEquals(emptyList<Any>(), progress.log)
        }

    @Test
    fun `held words count only as paused or blocked and can be brought back`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.MASTERED)
            store(esId(3), LearningStatus.IN_TRAINING)
            val wordHolds = WordHolds(holds, SessionRules.DEFAULT, clock)
            wordHolds.pause(esId(1), days = 7)
            wordHolds.block(esId(4))
            val viewModel = viewModel(wordHolds)
            viewModel.refresh()

            assertEquals(
                listOf(4, 1, 1, 1, 1),
                WordFilter.entries.map {
                    viewModel.state.value.counts
                        .getValue(it)
                },
            )
            viewModel.selectFilter(WordFilter.BLOCKED)
            assertEquals(
                listOf(esId(4)),
                viewModel.state.value.shownWords
                    .map { it.entryId },
            )

            viewModel.release(esId(4))
            viewModel.release(esId(1))

            assertEquals(emptyList<Any>(), viewModel.state.value.shownWords)
            assertEquals(
                2,
                viewModel.state.value.counts
                    .getValue(WordFilter.IN_TRAINING),
            )
            // Bringing a word back changes no learning progress (doc-4 R5.1).
            assertEquals(emptyList<Any>(), progress.log)
        }

    @Test
    fun `details use effective stage and configured stability and sort just this word newest first`() =
        runTest {
            val id = esId(1)
            val vm = viewModel()
            progress.stored[id] =
                EntryProgress(id, 4, LearningStatus.IN_TRAINING, FsrsCard.new(NOW).copy(stability = 11.999))
            progress.log.addAll(listOf(answer(1), answer(2), answer(3, entryId = id, answeredAt = NOW)))
            vm.refresh()
            val word =
                vm.state.value.words!!
                    .single()
            vm.selectWord(word)
            val details = requireNotNull(vm.state.value.details)
            assertEquals(listOf(3L, 1L), details.answers.map { it.record.id })
            val mastery = requireNotNull(details.mastery)
            assertEquals(3, mastery.finalStage)
            assertEquals(true, mastery.atFinalStage)
            assertEquals(false, mastery.stable)
            assertEquals(true, mastery.copy(stability = 12.0).stable)
            assertEquals(false, mastery.copy(stage = 2).atFinalStage)
            assertEquals(NOW, mastery.due)
            vm.selectWord(null)
            assertNull(vm.state.value.details)
            vm.selectWord(word)
            vm.refresh()
            assertNull(vm.state.value.details)
            progress.stored.clear()
            vm.selectWord(word)
            assertNull(requireNotNull(vm.state.value.details).mastery)
        }

    private val holds = FakeHolds()
    private val clock = Clock.fixed(NOW, ZoneId.of("Europe/Berlin"))

    private fun viewModel(wordHolds: WordHolds? = null) =
        WordsViewModel(
            details =
                LoadWordDetails(
                    progress,
                    FakeAnswerLog(progress),
                    lexicon,
                    TrainingVocabulary {
                        TrainingWords()
                    },
                    LadderRules(masteredMinStabilityDays = 12.0),
                ),
            overview = WordOverview(progress, lexicon, holds = holds, clock = clock),
            languageModules = LanguageModules(setOf(SpanishLanguageModule)),
            holds = wordHolds,
        )

    private fun store(
        entryId: String,
        status: LearningStatus,
    ) {
        progress.stored[entryId] = EntryProgress(entryId, stage = 2, status = status, card = FsrsCard.new(NOW))
    }
}
