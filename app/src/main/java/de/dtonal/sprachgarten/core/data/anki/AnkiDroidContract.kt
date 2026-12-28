package de.dtonal.sprachgarten.core.data.anki

import android.net.Uri

/**
 * The parts of AnkiDroid's interface for other apps (`FlashCardsContract`) the takeover uses
 * (doc-3 E21). Copied as constants instead of adding AnkiDroid's API library: only a few names are
 * needed, and the learning-state columns are newer than its last published version.
 */
internal object AnkiDroidContract {
    const val PACKAGE = "com.ichi2.anki"
    const val AUTHORITY = "$PACKAGE.flashcards"
    const val PERMISSION = "$PACKAGE.permission.READ_WRITE_DATABASE"

    /** First version with the learning-state columns of a card (doc-3 E21). */
    val MIN_VERSION = listOf(2, 24, 0)

    private val authorityUri: Uri = Uri.parse("content://$AUTHORITY")

    /** Query only; the selection is an Anki search, no match gives null instead of an empty cursor. */
    val NOTES_URI: Uri = Uri.withAppendedPath(authorityUri, "notes")

    /** Query only; the selection is an Anki search. */
    val CARDS_URI: Uri = Uri.withAppendedPath(authorityUri, "cards")
    val DECKS_URI: Uri = Uri.withAppendedPath(authorityUri, "decks")

    /** Update with note ID, ord and [ReviewInfo.SUSPEND] suspends one card, due or not. */
    val SCHEDULE_URI: Uri = Uri.withAppendedPath(authorityUri, "schedule")

    /** All cards of one note; the selection is ignored. */
    fun noteCardsUri(noteId: Long): Uri =
        NOTES_URI
            .buildUpon()
            .appendPath(noteId.toString())
            .appendPath("cards")
            .build()

    object Note {
        const val ID = "_id"
        const val GUID = "guid"
        const val MODEL_ID = "mid"
        const val FIELDS = "flds"

        /** Separates the fields in [FIELDS]. */
        const val FIELD_SEPARATOR = '\u001f'
    }

    object Card {
        const val NOTE_ID = "note_id"
        const val ORD = "ord"
        const val DECK_ID = "deck_id"
        const val TYPE = "type"
        const val QUEUE = "queue"
        const val INTERVAL = "interval"
        const val REPS = "reps"
        const val LAPSES = "lapses"
        const val SM2_FACTOR = "sm2_factor"
        const val LAST_REVIEW_SECONDS = "last_review_time_secs"
        const val FSRS_STABILITY = "fsrs_stability"
        const val FSRS_DIFFICULTY = "fsrs_difficulty"

        /** Not in AnkiDroid's default projection; asked for explicitly. Unknown before 2.24.0. */
        val PROJECTION =
            arrayOf(
                NOTE_ID,
                ORD,
                DECK_ID,
                TYPE,
                QUEUE,
                INTERVAL,
                REPS,
                LAPSES,
                SM2_FACTOR,
                LAST_REVIEW_SECONDS,
                FSRS_STABILITY,
                FSRS_DIFFICULTY,
            )
    }

    object Deck {
        const val ID = "deck_id"
        const val NAME = "deck_name"

        /** True for a filtered deck, whose cards belong to another deck. */
        const val DYNAMIC = "deck_dyn"
    }

    object ReviewInfo {
        const val NOTE_ID = "note_id"
        const val ORD = "ord"
        const val SUSPEND = "suspended"
    }
}
