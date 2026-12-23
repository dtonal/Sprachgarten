package de.dtonal.sprachgarten.core.model

import java.time.Instant

/** Why an entry is taken out of the vocabulary training (doc-4 R5.1). */
enum class HoldKind {
    /** Out of the training until [EntryHold.until]; it then returns by itself. */
    PAUSED,

    /** Out of the training until the learner brings it back. */
    BLOCKED,
}

/**
 * An entry the learner took out of the vocabulary training (doc-4 R5.1), kept in the learner database
 * by entry id only. It is a mark next to the learning status, not a status: stage, FSRS state and
 * status of the entry stay as they are, and an entry without progress can be held as well.
 *
 * @property since when the learner paused or blocked the entry
 * @property until when a pause ends; null for a block, which has no end
 */
data class EntryHold(
    val entryId: String,
    val kind: HoldKind,
    val since: Instant,
    val until: Instant?,
) {
    init {
        require((kind == HoldKind.PAUSED) == (until != null)) { "Only a pause has an end: $this" }
        require(until == null || until.isAfter(since)) { "A pause ends after it starts: $this" }
    }

    /** True while the entry stays out of the training at [now]; a pause ends at [until]. */
    fun isActive(now: Instant): Boolean = until == null || now.isBefore(until)
}
