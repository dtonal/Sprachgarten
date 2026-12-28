package de.dtonal.sprachgarten.core.data.content

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import org.json.JSONObject
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * A photo lesson of the archive (doc-13 P11): the answer as text in the format of P2.3, never the
 * photo (P9.2). The words are matched again with the lexicon whenever the lesson is opened (P3.2),
 * so only the answer and the choices of Person A are stored, not the match itself.
 *
 * @property id stable id of the lesson, logged with takes and answers (P10.4)
 * @property scene the title of the lesson (P2.2)
 * @property answer the answer of the service that passed the check as a whole
 * @property choices the entry Person A picked for an ambiguous word, by word number (P3.2)
 * @property excluded numbers of the words Person A deselected ("Nicht üben", P1 step 6, P7.3)
 * @property ownWords numbers of the words Person A took over as an own word (P4.3); [choices]
 *   holds the id of the own word for them
 * @property reserved numbers of the words this lesson put on the waiting list (P3.3); a report takes
 *   their reservation back if they have no learning progress yet (P7.4)
 * @property reportedWords numbers of the words reported in an exercise; they are gone with their
 *   sentence from the lesson (P7.4)
 * @property reportedSentences numbers of the words whose sentence alone was reported (P7.4)
 * @property requestId the request it comes from (P10.3)
 * @property openedAt when the lesson was shown last; null while it was never opened (P1 step 5)
 */
data class ArchivedPhotoLesson(
    val id: String,
    val language: String,
    val scene: String,
    val answer: String,
    val choices: Map<Int, String>,
    val excluded: Set<Int>,
    val requestId: Long,
    val createdAt: Instant,
    val openedAt: Instant?,
    val ownWords: Set<Int> = emptySet(),
    val reserved: Set<Int> = emptySet(),
    val reportedWords: Set<Int> = emptySet(),
    val reportedSentences: Set<Int> = emptySet(),
)

/** The archive of photo lessons in the content database (doc-13 P11, doc-12 I12). */
interface PhotoLessonArchiveRepository {
    /** Lessons of a language (`es`), opened last first; a lesson never opened counts from its creation. */
    suspend fun latest(language: String): List<ArchivedPhotoLesson>

    suspend fun lesson(id: String): ArchivedPhotoLesson?

    /**
     * Stores a new lesson, not opened yet, and keeps only the latest `photoLessonArchiveSize`
     * lessons of its language; returns it with its new id.
     */
    suspend fun add(
        language: String,
        scene: String,
        answer: String,
        requestId: Long,
        now: Instant,
    ): ArchivedPhotoLesson

    /** The lesson is shown; it moves to the top of the archive. */
    suspend fun markOpened(
        id: String,
        now: Instant,
    )

    /** Stores the picks for ambiguous words and the deselected words of a lesson. */
    suspend fun updateSelection(
        id: String,
        choices: Map<Int, String>,
        excluded: Set<Int>,
    )

    /** Word [number] of the lesson was taken over as the own word [entryId] (P4.3); it is found from now on. */
    suspend fun markOwnWord(
        id: String,
        number: Int,
        entryId: String,
    )

    /** The words [numbers] of the lesson were put on the waiting list by it (P3.3). */
    suspend fun markReserved(
        id: String,
        numbers: Set<Int>,
    )

    /** Word [number] was reported; it is gone with its sentence from the lesson (P7.4). */
    suspend fun markWordReported(
        id: String,
        number: Int,
    )

    /** The sentence of word [number] was reported; it is gone alone (P7.4). */
    suspend fun markSentenceReported(
        id: String,
        number: Int,
    )

    /** Removes a lesson, e.g. after it was reported (P7.4). */
    suspend fun delete(id: String)
}

/**
 * A photo lesson in the content database (doc-13 P11). Choices and deselected words are JSON.
 *
 * @property openedAt null while the lesson was never opened
 * @property sortAt when the lesson was opened last or, before that, created; the archive keeps the
 *   latest `photoLessonArchiveSize`
 */
@Entity(tableName = "photo_lesson", indices = [Index("language", "sort_at")])
internal data class PhotoLessonRow(
    @PrimaryKey val id: String,
    val language: String,
    val scene: String,
    val answer: String,
    val choices: String,
    val excluded: String,
    @ColumnInfo(name = "own_words") val ownWords: String,
    val reserved: String,
    @ColumnInfo(name = "reported_words") val reportedWords: String,
    @ColumnInfo(name = "reported_sentences") val reportedSentences: String,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "opened_at") val openedAt: Long?,
    @ColumnInfo(name = "sort_at") val sortAt: Long,
)

@Dao
internal interface PhotoLessonDao {
    @Insert
    suspend fun insert(row: PhotoLessonRow)

    @Query("SELECT * FROM photo_lesson WHERE language = :language ORDER BY sort_at DESC, rowid DESC")
    suspend fun latest(language: String): List<PhotoLessonRow>

    @Query("SELECT * FROM photo_lesson WHERE id = :id")
    suspend fun byId(id: String): PhotoLessonRow?

    @Query("UPDATE photo_lesson SET opened_at = :openedAt, sort_at = :openedAt WHERE id = :id")
    suspend fun markOpened(
        id: String,
        openedAt: Long,
    )

    @Query("UPDATE photo_lesson SET choices = :choices, excluded = :excluded WHERE id = :id")
    suspend fun updateSelection(
        id: String,
        choices: String,
        excluded: String,
    )

    @Query("UPDATE photo_lesson SET choices = :choices, own_words = :ownWords WHERE id = :id")
    suspend fun updateOwnWords(
        id: String,
        choices: String,
        ownWords: String,
    )

    @Query("UPDATE photo_lesson SET reserved = :reserved WHERE id = :id")
    suspend fun updateReserved(
        id: String,
        reserved: String,
    )

    @Query("UPDATE photo_lesson SET reported_words = :words, reported_sentences = :sentences WHERE id = :id")
    suspend fun updateReported(
        id: String,
        words: String,
        sentences: String,
    )

    @Query("DELETE FROM photo_lesson WHERE id = :id")
    suspend fun delete(id: String)

    /** Deletes all but the [keep] lessons of [language] opened last. */
    @Query(
        "DELETE FROM photo_lesson WHERE language = :language AND id NOT IN " +
            "(SELECT id FROM photo_lesson WHERE language = :language ORDER BY sort_at DESC, rowid DESC LIMIT :keep)",
    )
    suspend fun trim(
        language: String,
        keep: Int,
    )

    @Transaction
    suspend fun insertAndTrim(
        row: PhotoLessonRow,
        keep: Int,
    ) {
        insert(row)
        trim(row.language, keep)
    }
}

internal class RoomPhotoLessonArchiveRepository
    @Inject
    constructor(
        database: ContentDatabase,
        private val rules: PhotoLessonRules,
    ) : PhotoLessonArchiveRepository {
        private val dao = database.photoLessons()

        override suspend fun latest(language: String): List<ArchivedPhotoLesson> =
            dao.latest(language).map { it.toModel() }

        override suspend fun lesson(id: String): ArchivedPhotoLesson? = dao.byId(id)?.toModel()

        override suspend fun add(
            language: String,
            scene: String,
            answer: String,
            requestId: Long,
            now: Instant,
        ): ArchivedPhotoLesson {
            val lesson =
                ArchivedPhotoLesson(
                    id = UUID.randomUUID().toString(),
                    language = language,
                    scene = scene,
                    answer = answer,
                    choices = emptyMap(),
                    excluded = emptySet(),
                    requestId = requestId,
                    createdAt = now,
                    openedAt = null,
                )
            dao.insertAndTrim(
                PhotoLessonRow(
                    id = lesson.id,
                    language = language,
                    scene = scene,
                    answer = answer,
                    choices = choicesJson(lesson.choices),
                    excluded = numbersJson(lesson.excluded),
                    ownWords = numbersJson(emptySet()),
                    reserved = numbersJson(emptySet()),
                    reportedWords = numbersJson(emptySet()),
                    reportedSentences = numbersJson(emptySet()),
                    requestId = requestId,
                    createdAt = now.toEpochMilli(),
                    openedAt = null,
                    sortAt = now.toEpochMilli(),
                ),
                rules.photoLessonArchiveSize,
            )
            return lesson
        }

        override suspend fun markOpened(
            id: String,
            now: Instant,
        ) = dao.markOpened(id, now.toEpochMilli())

        override suspend fun updateSelection(
            id: String,
            choices: Map<Int, String>,
            excluded: Set<Int>,
        ) = dao.updateSelection(id, choicesJson(choices), numbersJson(excluded))

        override suspend fun markOwnWord(
            id: String,
            number: Int,
            entryId: String,
        ) {
            val lesson = lesson(id) ?: return
            dao.updateOwnWords(
                id,
                choicesJson(lesson.choices + (number to entryId)),
                numbersJson(lesson.ownWords + number),
            )
        }

        override suspend fun markReserved(
            id: String,
            numbers: Set<Int>,
        ) {
            val lesson = lesson(id) ?: return
            dao.updateReserved(id, numbersJson(lesson.reserved + numbers))
        }

        override suspend fun markWordReported(
            id: String,
            number: Int,
        ) {
            val lesson = lesson(id) ?: return
            dao.updateReported(id, numbersJson(lesson.reportedWords + number), numbersJson(lesson.reportedSentences))
        }

        override suspend fun markSentenceReported(
            id: String,
            number: Int,
        ) {
            val lesson = lesson(id) ?: return
            dao.updateReported(id, numbersJson(lesson.reportedWords), numbersJson(lesson.reportedSentences + number))
        }

        override suspend fun delete(id: String) = dao.delete(id)

        private fun PhotoLessonRow.toModel() =
            ArchivedPhotoLesson(
                id = id,
                language = language,
                scene = scene,
                answer = answer,
                choices =
                    JSONObject(choices).let { json ->
                        json.keys().asSequence().associate {
                            it.toInt() to
                                json.getString(it)
                        }
                    },
                excluded = excluded.jsonStrings().mapTo(mutableSetOf()) { it.toInt() },
                requestId = requestId,
                createdAt = Instant.ofEpochMilli(createdAt),
                openedAt = openedAt?.let(Instant::ofEpochMilli),
                ownWords = ownWords.numbers(),
                reserved = reserved.numbers(),
                reportedWords = reportedWords.numbers(),
                reportedSentences = reportedSentences.numbers(),
            )

        private fun String.numbers(): Set<Int> = jsonStrings().mapTo(mutableSetOf()) { it.toInt() }

        private fun choicesJson(choices: Map<Int, String>): String =
            JSONObject(choices.toSortedMap().mapKeys { it.key.toString() }).toString()

        /** A set of word numbers as JSON: deselected, own, reserved and reported words. */
        private fun numbersJson(numbers: Set<Int>): String = numbers.sorted().map { it.toString() }.toJson()
    }
