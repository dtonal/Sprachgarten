package de.dtonal.sprachgarten.core.data.anki

import android.content.ContentProvider
import android.content.ContentValues
import android.content.pm.PackageManager
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.Card
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.Deck
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.Note
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.ReviewInfo

/**
 * Stand-in for AnkiDroid's `CardContentProvider` (doc-3 E21), with made-up notes only, never a real
 * deck (E19). Follows the documented behaviour: Anki search `did:` in the selection, null for notes
 * without a match, unknown columns rejected before 2.24.0, errors while suspending swallowed.
 */
internal class FakeAnkiProvider : ContentProvider() {
    data class FakeDeck(
        val id: Long,
        val name: String,
        val dynamic: Boolean = false,
    )

    data class FakeCard(
        val noteId: Long,
        val ord: Int,
        val deckId: Long,
        var queue: Int = 0,
        val type: Int = 0,
        val interval: Int = 0,
        val reps: Int = 0,
        val lapses: Int = 0,
        val factor: Int = 0,
        val lastReview: Long? = null,
        val stability: Double? = null,
        val difficulty: Double? = null,
    )

    data class FakeNote(
        val id: Long,
        val guid: String,
        val fields: List<String>,
        val modelId: Long = 1,
    )

    val decks = mutableListOf<FakeDeck>()
    val notes = mutableListOf<FakeNote>()
    val cards = mutableListOf<FakeCard>()

    /** Like AnkiDroid before 2.24.0: the learning-state columns are unknown. */
    var withoutLearningState = false

    /** Like a failed suspend inside AnkiDroid: the update reports success, the card stays active. */
    var suspendIgnored = false

    /** Throws as AnkiDroid does when its storage is not set up. */
    var broken = false

    val suspendRequests = mutableListOf<Pair<Long, Int>>()

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? {
        checkAccess()
        val segments = uri.pathSegments
        return when {
            segments == listOf("decks") -> {
                cursor(projection!!, decks) { column, deck ->
                    when (column) {
                        Deck.ID -> deck.id
                        Deck.NAME -> deck.name
                        Deck.DYNAMIC -> deck.dynamic
                        else -> error("Unknown deck column $column")
                    }
                }
            }

            segments == listOf("cards") -> {
                val decks = deckIds(selection)
                cursor(projection!!, cards.filter { it.deckId in decks }, ::cardValue)
            }

            segments == listOf("notes") -> {
                val decks = deckIds(selection)
                val noteIds = cards.filter { it.deckId in decks }.map { it.noteId }.toSet()
                val matching = notes.filter { it.id in noteIds }
                if (matching.isEmpty()) {
                    null
                } else {
                    cursor(projection!!, matching) { column, note ->
                        when (column) {
                            Note.ID -> note.id
                            Note.GUID -> note.guid
                            Note.MODEL_ID -> note.modelId
                            Note.FIELDS -> note.fields.joinToString(Note.FIELD_SEPARATOR.toString())
                            else -> throw IllegalArgumentException("Unknown column $column")
                        }
                    }
                }
            }

            segments.size == 3 && segments[0] == "notes" && segments[2] == "cards" -> {
                val noteId = segments[1].toLong()
                cursor(projection!!, cards.filter { it.noteId == noteId }, ::cardValue)
            }

            else -> {
                throw IllegalArgumentException("Unsupported uri $uri")
            }
        }
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int {
        checkAccess()
        require(uri.pathSegments == listOf("schedule")) { "Unsupported uri $uri" }
        val noteId = values!!.getAsLong(ReviewInfo.NOTE_ID)
        val ord = values.getAsInteger(ReviewInfo.ORD)
        if (values.getAsInteger(ReviewInfo.SUSPEND) == 1) {
            suspendRequests += noteId to ord
            if (!suspendIgnored) cards.filter { it.noteId == noteId && it.ord == ord }.forEach { it.queue = -1 }
        }
        return 1
    }

    private fun checkAccess() {
        if (broken) throw IllegalStateException("AnkiDroid storage is not configured")
        if (context!!.checkCallingOrSelfPermission(AnkiDroidContract.PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            throw SecurityException("Permission not granted")
        }
    }

    private fun deckIds(selection: String?): Set<Long> =
        Regex("""did:(\d+)""").findAll(selection.orEmpty()).map { it.groupValues[1].toLong() }.toSet()

    private fun cardValue(
        column: String,
        card: FakeCard,
    ): Any? {
        // Type, reps and lapses are older than the other learning-state columns.
        if (withoutLearningState && column in NEW_COLUMNS) {
            throw UnsupportedOperationException("Column \"$column\" is unknown")
        }
        return when (column) {
            Card.NOTE_ID -> card.noteId
            Card.ORD -> card.ord
            Card.DECK_ID -> card.deckId
            Card.TYPE -> card.type
            Card.QUEUE -> card.queue
            Card.INTERVAL -> card.interval
            Card.REPS -> card.reps
            Card.LAPSES -> card.lapses
            Card.SM2_FACTOR -> card.factor
            Card.LAST_REVIEW_SECONDS -> card.lastReview
            Card.FSRS_STABILITY -> card.stability
            Card.FSRS_DIFFICULTY -> card.difficulty
            else -> throw UnsupportedOperationException("Column \"$column\" is unknown")
        }
    }

    private fun <T> cursor(
        projection: Array<out String>,
        rows: List<T>,
        value: (String, T) -> Any?,
    ): Cursor =
        MatrixCursor(projection).apply {
            rows.forEach { row -> addRow(projection.map { value(it, row) }) }
        }

    override fun getType(uri: Uri): String? = null

    override fun insert(
        uri: Uri,
        values: ContentValues?,
    ): Uri? = throw UnsupportedOperationException()

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = throw UnsupportedOperationException()

    private companion object {
        val NEW_COLUMNS =
            setOf(
                Card.QUEUE,
                Card.INTERVAL,
                Card.SM2_FACTOR,
                Card.LAST_REVIEW_SECONDS,
                Card.FSRS_STABILITY,
                Card.FSRS_DIFFICULTY,
            )
    }
}
