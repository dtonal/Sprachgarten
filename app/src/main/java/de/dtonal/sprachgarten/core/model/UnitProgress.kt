package de.dtonal.sprachgarten.core.model

import de.dtonal.sprachgarten.core.srs.FsrsCard
import java.time.Instant

/**
 * Learning progress of one grammar unit (doc-11 G8), kept like [EntryProgress]: one state per unit,
 * not per form or sentence. A unit without progress is unknown, that is not unlocked.
 *
 * @property unitId stable unit id from the catalog, e.g. `es.neg.no` (doc-11 G1)
 * @property stage current stage on the ladder of the unit, 1 to its final stage (doc-11 G9.1)
 * @property card FSRS memory state; new until the first answer (doc-11 G10.1)
 * @property unlockedAt when the unit was introduced
 * @property settledAt when the unit arrived (doc-11 G8); stays once set, even if the unit drops back
 */
data class UnitProgress(
    val unitId: String,
    val stage: Int,
    val status: LearningStatus,
    val card: FsrsCard,
    val unlockedAt: Instant,
    val settledAt: Instant? = null,
) {
    val isSettled: Boolean get() = settledAt != null
}
