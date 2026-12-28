package de.dtonal.sprachgarten.core.data.anki

import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.Card
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.Deck
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.Note
import de.dtonal.sprachgarten.core.data.anki.AnkiDroidContract.ReviewInfo
import de.dtonal.sprachgarten.core.model.AnkiCard
import de.dtonal.sprachgarten.core.model.AnkiDeck
import de.dtonal.sprachgarten.core.model.AnkiNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * [AnkiDroid] through its content provider (`FlashCardsContract`, doc-3 E21). Each call checks the
 * availability first and turns what the provider throws into an [AnkiFailure]: the provider runs
 * in AnkiDroid's process, and only a few exception types cross it.
 */
class ContentResolverAnkiDroid
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : AnkiDroid {
        override fun availability(): AnkiAvailability {
            val info =
                try {
                    context.packageManager.getPackageInfo(AnkiDroidContract.PACKAGE, 0)
                } catch (e: PackageManager.NameNotFoundException) {
                    return AnkiAvailability.NOT_INSTALLED
                }
            if (!AnkiDroidVersion.supportsLearningState(info.versionName)) return AnkiAvailability.TOO_OLD
            val granted =
                ContextCompat.checkSelfPermission(context, AnkiDroidContract.PERMISSION) ==
                    PackageManager.PERMISSION_GRANTED
            return if (granted) AnkiAvailability.READY else AnkiAvailability.NO_PERMISSION
        }

        override suspend fun decks(): AnkiResult<List<AnkiDeck>> =
            access {
                val decks =
                    query(AnkiDroidContract.DECKS_URI, arrayOf(Deck.ID, Deck.NAME, Deck.DYNAMIC)) { cursor ->
                        if (cursor.isTrue(Deck.DYNAMIC)) {
                            null
                        } else {
                            AnkiDeck(id = cursor.long(Deck.ID), name = cursor.string(Deck.NAME))
                        }
                    }
                decks.sortedBy { it.name.lowercase() }
            }

        override suspend fun notes(deckIds: Set<Long>): AnkiResult<List<AnkiNote>> {
            if (deckIds.isEmpty()) return AnkiResult.Success(emptyList())
            // Anki search over the chosen decks, e.g. "(did:1 OR did:2)".
            val search = deckIds.sorted().joinToString(separator = " OR ", prefix = "(", postfix = ")") { "did:$it" }
            return access {
                val cards = query(AnkiDroidContract.CARDS_URI, Card.PROJECTION, search) { it.card() }
                val cardsByNote = cards.groupBy { it.noteId }
                query(
                    AnkiDroidContract.NOTES_URI,
                    arrayOf(Note.ID, Note.GUID, Note.MODEL_ID, Note.FIELDS),
                    search,
                ) { cursor ->
                    val id = cursor.long(Note.ID)
                    AnkiNote(
                        id = id,
                        guid = cursor.string(Note.GUID),
                        modelId = cursor.long(Note.MODEL_ID),
                        fields = cursor.string(Note.FIELDS).split(Note.FIELD_SEPARATOR),
                        cards = cardsByNote[id].orEmpty().sortedBy { it.ord },
                    )
                }
            }
        }

        override suspend fun suspendNote(noteId: Long): AnkiResult<Unit> =
            accessResult {
                val uri = AnkiDroidContract.noteCardsUri(noteId)
                val queues = { query(uri, arrayOf(Card.ORD, Card.QUEUE)) { it.int(Card.ORD) to it.int(Card.QUEUE) } }
                val before = queues()
                if (before.isEmpty()) return@accessResult AnkiResult.Failure(AnkiFailure.NOTE_MISSING)
                before.filter { (_, queue) -> queue != AnkiCard.QUEUE_SUSPENDED }.forEach { (ord, _) ->
                    val values =
                        ContentValues().apply {
                            put(ReviewInfo.NOTE_ID, noteId)
                            put(ReviewInfo.ORD, ord)
                            put(ReviewInfo.SUSPEND, 1)
                        }
                    context.contentResolver.update(AnkiDroidContract.SCHEDULE_URI, values, null, null)
                }
                // AnkiDroid swallows errors while suspending; only the queue read back tells.
                val after = queues()
                if (after.isNotEmpty() && after.all { (_, queue) -> queue == AnkiCard.QUEUE_SUSPENDED }) {
                    AnkiResult.Success(Unit)
                } else {
                    AnkiResult.Failure(AnkiFailure.NOT_SUSPENDED)
                }
            }

        private suspend fun <T> access(block: () -> T): AnkiResult<T> = accessResult { AnkiResult.Success(block()) }

        private suspend fun <T> accessResult(block: () -> AnkiResult<T>): AnkiResult<T> =
            withContext(Dispatchers.IO) {
                when (availability()) {
                    AnkiAvailability.NOT_INSTALLED -> {
                        AnkiResult.Failure(AnkiFailure.NOT_INSTALLED)
                    }

                    AnkiAvailability.TOO_OLD -> {
                        AnkiResult.Failure(AnkiFailure.TOO_OLD)
                    }

                    AnkiAvailability.NO_PERMISSION -> {
                        AnkiResult.Failure(AnkiFailure.NO_PERMISSION)
                    }

                    AnkiAvailability.READY -> {
                        try {
                            block()
                        } catch (e: SecurityException) {
                            AnkiResult.Failure(AnkiFailure.NO_PERMISSION)
                        } catch (e: UnsupportedOperationException) {
                            // AnkiDroid rejects columns it does not know, i.e. a version before 2.24.0.
                            AnkiResult.Failure(AnkiFailure.TOO_OLD)
                        } catch (e: RuntimeException) {
                            // Whatever else crosses from AnkiDroid's process (illegal state or argument,
                            // a dead process): the takeover waits for the next start.
                            AnkiResult.Failure(AnkiFailure.FAILED)
                        }
                    }
                }
            }

        private fun <T : Any> query(
            uri: Uri,
            projection: Array<String>,
            selection: String? = null,
            row: (Cursor) -> T?,
        ): List<T> =
            context.contentResolver.query(uri, projection, selection, null, null)?.use { cursor ->
                buildList { while (cursor.moveToNext()) row(cursor)?.let(::add) }
            } ?: emptyList()
    }

private fun Cursor.card(): AnkiCard =
    AnkiCard(
        noteId = long(Card.NOTE_ID),
        ord = int(Card.ORD),
        deckId = long(Card.DECK_ID),
        type = int(Card.TYPE),
        queue = int(Card.QUEUE),
        intervalDays = int(Card.INTERVAL),
        reps = int(Card.REPS),
        lapses = int(Card.LAPSES),
        sm2Factor = int(Card.SM2_FACTOR),
        lastReviewSeconds = longOrNull(Card.LAST_REVIEW_SECONDS),
        fsrsStability = doubleOrNull(Card.FSRS_STABILITY),
        fsrsDifficulty = doubleOrNull(Card.FSRS_DIFFICULTY),
    )

private fun Cursor.index(column: String): Int = getColumnIndexOrThrow(column)

private fun Cursor.long(column: String): Long = getLong(index(column))

private fun Cursor.int(column: String): Int = getInt(index(column))

private fun Cursor.string(column: String): String = getString(index(column)).orEmpty()

private fun Cursor.longOrNull(column: String): Long? = index(column).let { if (isNull(it)) null else getLong(it) }

private fun Cursor.doubleOrNull(column: String): Double? = index(column).let { if (isNull(it)) null else getDouble(it) }

/** AnkiDroid hands out booleans; across processes they arrive as a number or as text. */
private fun Cursor.isTrue(column: String): Boolean {
    val index = getColumnIndex(column)
    if (index < 0 || isNull(index)) return false
    return when (getType(index)) {
        Cursor.FIELD_TYPE_INTEGER -> getInt(index) != 0
        else -> getString(index).let { it == "1" || it.equals("true", ignoreCase = true) }
    }
}
