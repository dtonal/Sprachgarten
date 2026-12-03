package de.dtonal.sprachgarten.core.model

import de.dtonal.sprachgarten.core.srs.FsrsCard

/**
 * Learning progress of one lexicon entry (doc-3 E11), as kept in the learner database.
 *
 * It refers to the entry only through [entryId] and holds no lexicon content (doc-3 E7).
 *
 * @property entryId stable lexicon entry id, e.g. `es-000123` (doc-7 F4)
 * @property stage current stage on the exercise ladder, 1 to 4 (doc-4 R2)
 * @property card FSRS memory state that decides when the entry is due (doc-3 E10)
 */
data class EntryProgress(
    val entryId: String,
    val stage: Int,
    val status: LearningStatus,
    val card: FsrsCard,
)
