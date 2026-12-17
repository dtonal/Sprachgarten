package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.NOW
import de.dtonal.sprachgarten.core.session.WordOverview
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
                mapOf(WordFilter.ALL to 3, WordFilter.IN_TRAINING to 2, WordFilter.MASTERED to 1),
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

    private fun viewModel() =
        WordsViewModel(
            overview = WordOverview(progress, lexicon),
            languageModules = LanguageModules(setOf(SpanishLanguageModule)),
        )

    private fun store(
        entryId: String,
        status: LearningStatus,
    ) {
        progress.stored[entryId] = EntryProgress(entryId, stage = 2, status = status, card = FsrsCard.new(NOW))
    }
}
