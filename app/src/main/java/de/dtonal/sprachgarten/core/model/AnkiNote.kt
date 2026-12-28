package de.dtonal.sprachgarten.core.model

/**
 * A deck in AnkiDroid the learner can choose for the takeover (doc-3 E21). Only its [id] is
 * stored; the name is read live for the settings.
 */
data class AnkiDeck(
    val id: Long,
    val name: String,
)

/**
 * One card of an Anki note with the learning-state columns AnkiDroid gives out from 2.24.0 on
 * (doc-3 E21). Values as AnkiDroid stores them; doc-4 R2.1 translates them.
 *
 * @property ord number of the card within its note (0 front to back, 1 back to front for
 *   "Einfach (und umgekehrte Richtung)")
 * @property type 0 new, 1 learning, 2 review, 3 relearning
 * @property queue -3 and -2 buried, -1 suspended, 0 new, 1 learning, 2 review, 3 day learning, 4 preview
 * @property intervalDays scheduled days between reviews, 0 while learning
 * @property sm2Factor ease in permille (2500 = 250 %), unused under FSRS
 * @property lastReviewSeconds time of the last review in epoch seconds, null if none is stored
 * @property fsrsStability days until recall falls to 90 %, null if Anki has no FSRS state
 * @property fsrsDifficulty FSRS difficulty, null if Anki has no FSRS state
 */
data class AnkiCard(
    val noteId: Long,
    val ord: Int,
    val deckId: Long,
    val type: Int,
    val queue: Int,
    val intervalDays: Int,
    val reps: Int,
    val lapses: Int,
    val sm2Factor: Int,
    val lastReviewSeconds: Long?,
    val fsrsStability: Double?,
    val fsrsDifficulty: Double?,
) {
    val suspended: Boolean get() = queue == QUEUE_SUSPENDED

    companion object {
        const val QUEUE_SUSPENDED = -1
    }
}

/**
 * A note read from AnkiDroid with its cards from the chosen decks (doc-3 E21). Never stored: the
 * learner database keeps only the [guid] and IDs (E7, E19).
 *
 * @property id note ID in this AnkiDroid installation, used to suspend its cards
 * @property guid stays the same across sync and reinstall of Anki
 * @property modelId ID of the note type
 * @property fields the fields in their order, as plain text from Anki
 */
data class AnkiNote(
    val id: Long,
    val guid: String,
    val modelId: Long,
    val fields: List<String>,
    val cards: List<AnkiCard>,
)
