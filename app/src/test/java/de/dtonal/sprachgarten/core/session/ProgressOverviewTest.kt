package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressOverviewTest {
    private val progress = FakeProgress()
    private val lexicon =
        FakeLexicon(
            (1..10).map { lexiconEntry(esId(it), rank = it).copy(deprecated = it == 10) } +
                lexiconEntry("sv-000001", rank = 1),
        )
    private val overview = ProgressOverview(progress, lexicon)

    @Test
    fun `nothing learned yet`() =
        runTest {
            assertEquals(LearningProgress(inTraining = 0, mastered = 0), overview.progress("es"))
        }

    @Test
    fun `counts words in training and words that sit`() =
        runTest {
            store(esId(1), LearningStatus.IN_TRAINING)
            store(esId(2), LearningStatus.IN_TRAINING)
            store(esId(3), LearningStatus.MASTERED)
            store(esId(4), LearningStatus.IGNORED)

            assertEquals(LearningProgress(inTraining = 2, mastered = 1), overview.progress("es"))
        }

    @Test
    fun `only active entries of the language count`() =
        runTest {
            store(esId(1), LearningStatus.MASTERED)
            store(esId(10), LearningStatus.MASTERED)
            store("sv-000001", LearningStatus.IN_TRAINING)
            store("es-999999", LearningStatus.IN_TRAINING)

            assertEquals(LearningProgress(inTraining = 0, mastered = 1), overview.progress("es"))
            assertEquals(LearningProgress(inTraining = 1, mastered = 0), overview.progress("sv"))
        }

    private fun store(
        entryId: String,
        status: LearningStatus,
    ) {
        progress.stored[entryId] =
            EntryProgress(
                entryId = entryId,
                stage = 2,
                status = status,
                card = FsrsCard(FsrsState.REVIEW, null, 10.0, 5.0, NOW, NOW),
            )
    }
}
