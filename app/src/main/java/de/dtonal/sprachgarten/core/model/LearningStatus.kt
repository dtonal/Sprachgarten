package de.dtonal.sprachgarten.core.model

/** Learning status of a lexicon entry (doc-4 R5). */
enum class LearningStatus {
    /** Never answered. Not stored: an entry without [EntryProgress] is unknown. */
    UNKNOWN,

    /** Answered at least once, not yet [MASTERED]. */
    IN_TRAINING,

    /** Final stage reached and FSRS stability high enough (doc-4 R5). Can drop back. */
    MASTERED,

    /** Reserved for later; ignored entries are never scheduled (doc-4 R5). */
    IGNORED,
}
