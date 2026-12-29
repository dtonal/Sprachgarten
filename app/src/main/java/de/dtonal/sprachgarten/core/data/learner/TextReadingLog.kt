package de.dtonal.sprachgarten.core.data.learner

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import de.dtonal.sprachgarten.core.learner.ReadingWordAction
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import java.time.Instant
import javax.inject.Inject

/**
 * One opening of a reading text in "Text lesen" (doc-15 T9.2). Created when the text is shown and
 * brought up to date while it stays open, like [StoryReading].
 *
 * @property readingTextId id of the reading text in the content database
 * @property requestId id of the request in the request log that delivered the text
 * @property translationsShown sentences whose translation was revealed
 * @property allTranslationsShown "Alle Übersetzungen zeigen" was used
 * @property listenedFirst the text was heard with "Erst hören" (doc-15 T4.4)
 * @property revealedAfterSentences after "Erst hören", the number of different sentences heard when
 *   the text was revealed; null if it was not revealed
 */
data class TextReading(
    val id: Long = 0,
    val readingTextId: String,
    val requestId: Long,
    val openedAt: Instant,
    val activeMillis: Long = 0,
    val scrolledToEnd: Boolean = false,
    val translationsShown: Int = 0,
    val allTranslationsShown: Boolean = false,
    val readAlouds: Int = 0,
    val listenedFirst: Boolean = false,
    val revealedAfterSentences: Int? = null,
)

/**
 * A tapped word of a reading text (doc-15 T9.2). Unlike [StoryWordTap] without the form, because the
 * text comes from outside: only the entry id, the number in the glossary or neither.
 */
data class TextReadingTap(
    val readingId: Long,
    val tappedAt: Instant,
    val target: ReadingWordTarget,
)

/**
 * An action on a word of a reading text (doc-15 T5, T9.2).
 *
 * @property target the entry or glossary word acted on; for [ReadingWordAction.TAKE_OVER_AS_OWN] the
 *   new own word, or [ReadingWordTarget.None] if its id is not known
 * @property fromSuggestions the action came from the list "Wörter aus diesem Text" (T5.5)
 */
data class TextReadingAction(
    val readingTextId: String,
    val actedAt: Instant,
    val target: ReadingWordTarget,
    val action: ReadingWordAction,
    val fromSuggestions: Boolean,
)

/**
 * Reading data of reading texts in the learner database (doc-15 T9.2): append only, except the
 * counts of an opening that is still open. Never any text, form or meaning (T5.6); reports of
 * reading texts go through [ReadingLogRepository.report].
 */
interface TextReadingLogRepository {
    /** Stores a new opening; returns it with its id. */
    suspend fun openReading(reading: TextReading): TextReading

    /** Brings the counts of an opening up to date. */
    suspend fun updateReading(reading: TextReading)

    suspend fun recordTap(tap: TextReadingTap)

    suspend fun recordAction(action: TextReadingAction)

    /** All openings, oldest first, for checks and later evaluation. */
    suspend fun readings(): List<TextReading>

    suspend fun taps(readingId: Long): List<TextReadingTap>

    /** The actions on the words of reading text [readingTextId], oldest first. */
    suspend fun actions(readingTextId: String): List<TextReadingAction>
}

@Entity(tableName = "text_reading", indices = [Index("reading_text_id")])
internal data class TextReadingEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "reading_text_id") val readingTextId: String,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "opened_at") val openedAt: Instant,
    @ColumnInfo(name = "active_millis") val activeMillis: Long,
    @ColumnInfo(name = "scrolled_to_end") val scrolledToEnd: Boolean,
    @ColumnInfo(name = "translations_shown") val translationsShown: Int,
    @ColumnInfo(name = "all_translations_shown") val allTranslationsShown: Boolean,
    @ColumnInfo(name = "read_alouds") val readAlouds: Int,
    @ColumnInfo(name = "listened_first", defaultValue = "0") val listenedFirst: Boolean,
    @ColumnInfo(name = "revealed_after_sentences") val revealedAfterSentences: Int?,
)

/** [entryId] and [glossaryNumber] both null: the word was found nowhere ("ohne Angabe"). */
@Entity(
    tableName = "text_reading_tap",
    foreignKeys = [
        ForeignKey(
            entity = TextReadingEntity::class,
            parentColumns = ["id"],
            childColumns = ["reading_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("reading_id"), Index("entry_id")],
)
internal data class TextReadingTapEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "reading_id") val readingId: Long,
    @ColumnInfo(name = "tapped_at") val tappedAt: Instant,
    @ColumnInfo(name = "entry_id") val entryId: String?,
    @ColumnInfo(name = "glossary_number") val glossaryNumber: Int?,
)

@Entity(tableName = "text_reading_action", indices = [Index("reading_text_id"), Index("entry_id")])
internal data class TextReadingActionEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "reading_text_id") val readingTextId: String,
    @ColumnInfo(name = "acted_at") val actedAt: Instant,
    @ColumnInfo(name = "entry_id") val entryId: String?,
    @ColumnInfo(name = "glossary_number") val glossaryNumber: Int?,
    @ColumnInfo(name = "action") val action: ReadingWordAction,
    @ColumnInfo(name = "from_suggestions") val fromSuggestions: Boolean,
)

@Dao
internal interface TextReadingLogDao {
    @Insert
    suspend fun insert(reading: TextReadingEntity): Long

    @Query(
        "UPDATE text_reading SET active_millis = :activeMillis, scrolled_to_end = :scrolledToEnd, " +
            "translations_shown = :translationsShown, all_translations_shown = :allTranslationsShown, " +
            "read_alouds = :readAlouds, listened_first = :listenedFirst, " +
            "revealed_after_sentences = :revealedAfterSentences WHERE id = :id",
    )
    suspend fun update(
        id: Long,
        activeMillis: Long,
        scrolledToEnd: Boolean,
        translationsShown: Int,
        allTranslationsShown: Boolean,
        readAlouds: Int,
        listenedFirst: Boolean,
        revealedAfterSentences: Int?,
    )

    @Insert
    suspend fun insert(tap: TextReadingTapEntity)

    @Insert
    suspend fun insert(action: TextReadingActionEntity)

    @Query("SELECT * FROM text_reading ORDER BY id")
    suspend fun readings(): List<TextReadingEntity>

    @Query("SELECT * FROM text_reading_tap WHERE reading_id = :readingId ORDER BY id")
    suspend fun taps(readingId: Long): List<TextReadingTapEntity>

    @Query("SELECT * FROM text_reading_action WHERE reading_text_id = :readingTextId ORDER BY id")
    suspend fun actions(readingTextId: String): List<TextReadingActionEntity>
}

internal class RoomTextReadingLogRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : TextReadingLogRepository {
        private val dao = database.textReadingLogDao()

        override suspend fun openReading(reading: TextReading): TextReading {
            val id =
                dao.insert(
                    TextReadingEntity(
                        id = 0,
                        readingTextId = reading.readingTextId,
                        requestId = reading.requestId,
                        openedAt = reading.openedAt,
                        activeMillis = reading.activeMillis,
                        scrolledToEnd = reading.scrolledToEnd,
                        translationsShown = reading.translationsShown,
                        allTranslationsShown = reading.allTranslationsShown,
                        readAlouds = reading.readAlouds,
                        listenedFirst = reading.listenedFirst,
                        revealedAfterSentences = reading.revealedAfterSentences,
                    ),
                )
            return reading.copy(id = id)
        }

        override suspend fun updateReading(reading: TextReading) =
            dao.update(
                reading.id,
                reading.activeMillis,
                reading.scrolledToEnd,
                reading.translationsShown,
                reading.allTranslationsShown,
                reading.readAlouds,
                reading.listenedFirst,
                reading.revealedAfterSentences,
            )

        override suspend fun recordTap(tap: TextReadingTap) =
            dao.insert(
                TextReadingTapEntity(
                    id = 0,
                    readingId = tap.readingId,
                    tappedAt = tap.tappedAt,
                    entryId = tap.target.entryId(),
                    glossaryNumber = tap.target.glossaryNumber(),
                ),
            )

        override suspend fun recordAction(action: TextReadingAction) =
            dao.insert(
                TextReadingActionEntity(
                    id = 0,
                    readingTextId = action.readingTextId,
                    actedAt = action.actedAt,
                    entryId = action.target.entryId(),
                    glossaryNumber = action.target.glossaryNumber(),
                    action = action.action,
                    fromSuggestions = action.fromSuggestions,
                ),
            )

        override suspend fun readings(): List<TextReading> =
            dao.readings().map {
                TextReading(
                    id = it.id,
                    readingTextId = it.readingTextId,
                    requestId = it.requestId,
                    openedAt = it.openedAt,
                    activeMillis = it.activeMillis,
                    scrolledToEnd = it.scrolledToEnd,
                    translationsShown = it.translationsShown,
                    allTranslationsShown = it.allTranslationsShown,
                    readAlouds = it.readAlouds,
                    listenedFirst = it.listenedFirst,
                    revealedAfterSentences = it.revealedAfterSentences,
                )
            }

        override suspend fun taps(readingId: Long): List<TextReadingTap> =
            dao.taps(readingId).map { TextReadingTap(it.readingId, it.tappedAt, target(it.entryId, it.glossaryNumber)) }

        override suspend fun actions(readingTextId: String): List<TextReadingAction> =
            dao.actions(readingTextId).map {
                TextReadingAction(
                    readingTextId = it.readingTextId,
                    actedAt = it.actedAt,
                    target = target(it.entryId, it.glossaryNumber),
                    action = it.action,
                    fromSuggestions = it.fromSuggestions,
                )
            }

        private fun ReadingWordTarget.entryId(): String? = (this as? ReadingWordTarget.Entry)?.entryId

        private fun ReadingWordTarget.glossaryNumber(): Int? = (this as? ReadingWordTarget.Glossary)?.number

        private fun target(
            entryId: String?,
            glossaryNumber: Int?,
        ): ReadingWordTarget =
            when {
                entryId != null -> ReadingWordTarget.Entry(entryId)
                glossaryNumber != null -> ReadingWordTarget.Glossary(glossaryNumber)
                else -> ReadingWordTarget.None
            }
    }
