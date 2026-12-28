package de.dtonal.sprachgarten.core.model

import java.time.Instant

/** How an Anki note was handled (doc-3 E21). */
enum class AnkiLinkKind {
    /** Taken over with its learning state. */
    IMPORTED,

    /** No card was learned: the entry was reserved (doc-8 S4.5). */
    RESERVED,

    /** The entry already had a learning state or a reservation; it stays unchanged (doc-4 R2.1). */
    EXISTING,

    /** Skipped in the review list: no entry, the note stays active in Anki. */
    SKIPPED,
}

/**
 * Link of an Anki note to an entry, kept in the learner database (doc-3 E21). Only IDs and numbers,
 * never the text of the note.
 *
 * @property guid of the Anki note; stays the same across sync and reinstall of Anki
 * @property entryId null for [AnkiLinkKind.SKIPPED]
 * @property rulesVersion `ankiImportRulesVersion` of the takeover (doc-4 R11)
 * @property stage stage given by the takeover, null without a learning state
 * @property stability FSRS stability given by the takeover
 * @property difficulty FSRS difficulty given by the takeover
 * @property intervalDays interval of the card in Anki the state came from
 * @property lapses lapses of that card in Anki
 * @property suspendConfirmed the cards are suspended in Anki and checked
 */
data class AnkiNoteLink(
    val guid: String,
    val entryId: String?,
    val kind: AnkiLinkKind,
    val linkedAt: Instant,
    val rulesVersion: Int,
    val stage: Int? = null,
    val stability: Double? = null,
    val difficulty: Double? = null,
    val intervalDays: Int? = null,
    val lapses: Int? = null,
    val suspendConfirmed: Boolean = false,
)
