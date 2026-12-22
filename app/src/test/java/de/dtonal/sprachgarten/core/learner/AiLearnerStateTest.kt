package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.srs.FsrsCard
import org.junit.Assert.assertEquals
import org.junit.Test

class AiLearnerStateTest {
    private fun entry(
        id: String,
        stage: Int,
        status: LearningStatus,
    ) = EntryProgress(id, stage, status, FsrsCard.new(NOW))

    @Test
    fun `known entries are those in training or mastered, unit words from the given stage on`() {
        val state =
            AiLearnerState.of(
                entries =
                    listOf(
                        entry("es-1", 1, LearningStatus.IN_TRAINING),
                        entry("es-2", 2, LearningStatus.IN_TRAINING),
                        entry("es-3", 4, LearningStatus.MASTERED),
                        entry("es-4", 3, LearningStatus.IGNORED),
                    ),
                units = listOf(UnitProgress("es.praes.ar", 1, LearningStatus.IN_TRAINING, FsrsCard.new(NOW), NOW)),
                unitWordMinStage = 2,
            )

        assertEquals(setOf("es-1", "es-2", "es-3"), state.knownEntries)
        assertEquals(setOf("es-2", "es-3"), state.unitWords)
        assertEquals(setOf("es.praes.ar"), state.unlockedUnits)
    }
}
