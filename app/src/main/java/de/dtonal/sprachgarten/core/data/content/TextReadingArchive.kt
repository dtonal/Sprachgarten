package de.dtonal.sprachgarten.core.data.content

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingTakeovers
import org.json.JSONObject
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/** An explanation of a reading text, by the number of its sentence and its position among the notes shown. */
data class ReadingNoteRef(
    val sentence: Int,
    val note: Int,
)

/**
 * A reading text of the archive (doc-15 T8): the answer of the service as text in the format of
 * T2.3, never the image or the pasted raw text (T6.3). The words are matched again whenever the text
 * is opened (T4.3), so only the answer and what Person A did with it are stored, not the match.
 *
 * @property id stable id of the reading text, logged with openings, taps and actions (T9.2)
 * @property title the German title of the answer (T2.2)
 * @property source image (photo or screenshot) or pasted text (T4.1)
 * @property answer the answer of the service that passed the check as a whole (T3)
 * @property requestId the request it comes from (T9.1)
 * @property openedAt when the text was shown last; null while it was never opened (T1 step 5)
 * @property reserved entry ids this text put on the waiting list; only these can be taken back (T5.4)
 * @property collected numbers of the glossary words this text collected as lexicon wishes (T5.4)
 * @property ownWords the own word taken over from a word of the text (T5.3), by the normalized form
 *   in the text
 * @property reportedSentences numbers of the reported sentences; they stay with a mark (T9.3)
 * @property reportedNotes reported explanations; they are gone (T9.3)
 */
data class ArchivedReadingText(
    val id: String,
    val language: String,
    val title: String,
    val source: ReadingSource,
    val answer: String,
    val requestId: Long,
    val createdAt: Instant,
    val openedAt: Instant?,
    val reserved: Set<String> = emptySet(),
    val collected: Set<Int> = emptySet(),
    val ownWords: Map<String, String> = emptyMap(),
    val reportedSentences: Set<Int> = emptySet(),
    val reportedNotes: Set<ReadingNoteRef> = emptySet(),
) {
    /** What this text reserved and collected, for the cards of T5.2. */
    val takeovers: ReadingTakeovers get() = ReadingTakeovers(reserved, collected)
}

/** The archive of reading texts in the content database (doc-15 T8, doc-12 I12). */
interface ReadingTextArchiveRepository {
    /** Texts of a language (`es`), opened last first; a text never opened counts from its creation. */
    suspend fun latest(language: String): List<ArchivedReadingText>

    suspend fun text(id: String): ArchivedReadingText?

    /**
     * Stores a new text, not opened yet, and keeps only the latest `readingArchiveSize` texts of its
     * language; returns it with its new id.
     */
    suspend fun add(
        language: String,
        title: String,
        source: ReadingSource,
        answer: String,
        requestId: Long,
        now: Instant,
    ): ArchivedReadingText

    /** The text is shown; it moves to the top of the archive. */
    suspend fun markOpened(
        id: String,
        now: Instant,
    )

    /** Stores what the text reserved and collected after an action of T5.2 or T5.4. */
    suspend fun updateTakeovers(
        id: String,
        takeovers: ReadingTakeovers,
    )

    /** The word with the normalized [form] was taken over as the own word [entryId] (T5.3). */
    suspend fun markOwnWord(
        id: String,
        form: String,
        entryId: String,
    )

    /** Sentence [number] was reported; it stays with a mark (T9.3). */
    suspend fun markSentenceReported(
        id: String,
        number: Int,
    )

    /** The explanation [note] was reported; it is gone (T9.3). */
    suspend fun markNoteReported(
        id: String,
        note: ReadingNoteRef,
    )

    /** Removes a text at once, without effect on reservations, wishes and own words (T8). */
    suspend fun delete(id: String)
}

/**
 * A reading text in the content database (doc-15 T8). Sets and maps are JSON.
 *
 * @property sortAt when the text was opened last or, before that, created; the archive keeps the
 *   latest `readingArchiveSize`
 */
@Entity(tableName = "reading_text", indices = [Index("language", "sort_at")])
internal data class ReadingTextRow(
    @PrimaryKey val id: String,
    val language: String,
    val title: String,
    val source: String,
    val answer: String,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "opened_at") val openedAt: Long?,
    @ColumnInfo(name = "sort_at") val sortAt: Long,
    val reserved: String,
    val collected: String,
    @ColumnInfo(name = "own_words") val ownWords: String,
    @ColumnInfo(name = "reported_sentences") val reportedSentences: String,
    @ColumnInfo(name = "reported_notes") val reportedNotes: String,
)

@Dao
internal interface ReadingTextDao {
    @Insert
    suspend fun insert(row: ReadingTextRow)

    @Query("SELECT * FROM reading_text WHERE language = :language ORDER BY sort_at DESC, rowid DESC")
    suspend fun latest(language: String): List<ReadingTextRow>

    @Query("SELECT * FROM reading_text WHERE id = :id")
    suspend fun byId(id: String): ReadingTextRow?

    @Query("UPDATE reading_text SET opened_at = :openedAt, sort_at = :openedAt WHERE id = :id")
    suspend fun markOpened(
        id: String,
        openedAt: Long,
    )

    @Query("UPDATE reading_text SET reserved = :reserved, collected = :collected WHERE id = :id")
    suspend fun updateTakeovers(
        id: String,
        reserved: String,
        collected: String,
    )

    @Query("UPDATE reading_text SET own_words = :ownWords WHERE id = :id")
    suspend fun updateOwnWords(
        id: String,
        ownWords: String,
    )

    @Query("UPDATE reading_text SET reported_sentences = :sentences, reported_notes = :notes WHERE id = :id")
    suspend fun updateReported(
        id: String,
        sentences: String,
        notes: String,
    )

    @Query("DELETE FROM reading_text WHERE id = :id")
    suspend fun delete(id: String)

    /** Deletes all but the [keep] texts of [language] opened last. */
    @Query(
        "DELETE FROM reading_text WHERE language = :language AND id NOT IN " +
            "(SELECT id FROM reading_text WHERE language = :language ORDER BY sort_at DESC, rowid DESC LIMIT :keep)",
    )
    suspend fun trim(
        language: String,
        keep: Int,
    )

    @Transaction
    suspend fun insertAndTrim(
        row: ReadingTextRow,
        keep: Int,
    ) {
        insert(row)
        trim(row.language, keep)
    }
}

internal class RoomReadingTextArchiveRepository
    @Inject
    constructor(
        database: ContentDatabase,
        private val rules: ReadingRules,
    ) : ReadingTextArchiveRepository {
        private val dao = database.readingTexts()

        override suspend fun latest(language: String): List<ArchivedReadingText> =
            dao.latest(language).map { it.toModel() }

        override suspend fun text(id: String): ArchivedReadingText? = dao.byId(id)?.toModel()

        override suspend fun add(
            language: String,
            title: String,
            source: ReadingSource,
            answer: String,
            requestId: Long,
            now: Instant,
        ): ArchivedReadingText {
            val text =
                ArchivedReadingText(
                    id = UUID.randomUUID().toString(),
                    language = language,
                    title = title,
                    source = source,
                    answer = answer,
                    requestId = requestId,
                    createdAt = now,
                    openedAt = null,
                )
            dao.insertAndTrim(
                ReadingTextRow(
                    id = text.id,
                    language = language,
                    title = title,
                    source = source.name,
                    answer = answer,
                    requestId = requestId,
                    createdAt = now.toEpochMilli(),
                    openedAt = null,
                    sortAt = now.toEpochMilli(),
                    reserved = emptyList<String>().toJson(),
                    collected = numbersJson(emptySet()),
                    ownWords = JSONObject().toString(),
                    reportedSentences = numbersJson(emptySet()),
                    reportedNotes = notesJson(emptySet()),
                ),
                rules.readingArchiveSize,
            )
            return text
        }

        override suspend fun markOpened(
            id: String,
            now: Instant,
        ) = dao.markOpened(id, now.toEpochMilli())

        override suspend fun updateTakeovers(
            id: String,
            takeovers: ReadingTakeovers,
        ) = dao.updateTakeovers(id, takeovers.reserved.sorted().toJson(), numbersJson(takeovers.collected))

        override suspend fun markOwnWord(
            id: String,
            form: String,
            entryId: String,
        ) {
            val text = text(id) ?: return
            dao.updateOwnWords(id, JSONObject((text.ownWords + (form to entryId)).toSortedMap()).toString())
        }

        override suspend fun markSentenceReported(
            id: String,
            number: Int,
        ) {
            val text = text(id) ?: return
            dao.updateReported(id, numbersJson(text.reportedSentences + number), notesJson(text.reportedNotes))
        }

        override suspend fun markNoteReported(
            id: String,
            note: ReadingNoteRef,
        ) {
            val text = text(id) ?: return
            dao.updateReported(id, numbersJson(text.reportedSentences), notesJson(text.reportedNotes + note))
        }

        override suspend fun delete(id: String) = dao.delete(id)

        private fun ReadingTextRow.toModel() =
            ArchivedReadingText(
                id = id,
                language = language,
                title = title,
                source = ReadingSource.valueOf(source),
                answer = answer,
                requestId = requestId,
                createdAt = Instant.ofEpochMilli(createdAt),
                openedAt = openedAt?.let(Instant::ofEpochMilli),
                reserved = reserved.jsonStrings().toSet(),
                collected = collected.jsonStrings().mapTo(mutableSetOf()) { it.toInt() },
                ownWords =
                    JSONObject(ownWords).let { json ->
                        json.keys().asSequence().associateWith { json.getString(it) }
                    },
                reportedSentences = reportedSentences.jsonStrings().mapTo(mutableSetOf()) { it.toInt() },
                reportedNotes =
                    reportedNotes.jsonStrings().mapTo(mutableSetOf()) { ref ->
                        val (sentence, note) = ref.split(NOTE_SEPARATOR).map(String::toInt)
                        ReadingNoteRef(sentence, note)
                    },
            )

        private fun numbersJson(numbers: Set<Int>): String = numbers.sorted().map { it.toString() }.toJson()

        /** Explanations as `sentence:note`, sorted. */
        private fun notesJson(notes: Set<ReadingNoteRef>): String =
            notes
                .sortedWith(compareBy({ it.sentence }, { it.note }))
                .map { "${it.sentence}$NOTE_SEPARATOR${it.note}" }
                .toJson()

        private companion object {
            const val NOTE_SEPARATOR = ":"
        }
    }
