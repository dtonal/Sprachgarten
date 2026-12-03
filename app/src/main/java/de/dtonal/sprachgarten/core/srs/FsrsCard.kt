// Ported from py-fsrs v6.3.4 (https://github.com/open-spaced-repetition/py-fsrs),
// Copyright (c) 2022 Open Spaced Repetition, MIT License. See THIRD_PARTY_NOTICES.md.
package de.dtonal.sprachgarten.core.srs

import java.time.Instant

/**
 * FSRS memory state of one lexicon entry for one learner (doc-3 E11).
 *
 * The card carries no entry id of its own: the learner database links it to the entry.
 *
 * @property step current learning or relearning step, null in [FsrsState.REVIEW]
 * @property stability days until retrievability drops to 90 %, null before the first review
 * @property difficulty between 1 and 10, null before the first review
 * @property due when the card should be reviewed next
 * @property lastReview time of the last review, null before the first review
 */
data class FsrsCard(
    val state: FsrsState,
    val step: Int?,
    val stability: Double?,
    val difficulty: Double?,
    val due: Instant,
    val lastReview: Instant?,
) {
    companion object {
        /** A card that has never been reviewed and is due at [due]. */
        fun new(due: Instant): FsrsCard =
            FsrsCard(
                state = FsrsState.LEARNING,
                step = 0,
                stability = null,
                difficulty = null,
                due = due,
                lastReview = null,
            )
    }
}

/** One past answer, used to recompute a card with other settings. */
data class FsrsReview(
    val rating: Rating,
    val reviewedAt: Instant,
)
