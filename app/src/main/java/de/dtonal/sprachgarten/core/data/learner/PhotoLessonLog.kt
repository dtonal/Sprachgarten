package de.dtonal.sprachgarten.core.data.learner

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind
import java.time.Instant
import javax.inject.Inject

/**
 * The decision of Person A on one word of a photo lesson when taking it over (doc-13 P1 step 6,
 * P10.4). A word can be collected and taken over as an own word at once (P4.2), so the decisions
 * are flags, not one value.
 *
 * @property number position of the word in the lesson
 * @property entryId the entry the word was matched to (lexicon or `personal:es:…`), null if not found
 * @property practised false for "Nicht üben", also for an ambiguous word without a choice (P3.2)
 * @property reserved put on the waiting list of reservations (P3.3)
 * @property known the word already had progress ("Kennst du schon")
 * @property collected put on the collection list for the lexicon (P4.2)
 * @property ownWord taken over as an own word (P4.3); [entryId] is then the new `personal:es:…` id
 */
data class PhotoWordDecision(
    val number: Int,
    val entryId: String?,
    val practised: Boolean,
    val reserved: Boolean,
    val known: Boolean,
    val collected: Boolean,
    val ownWord: Boolean,
)

/**
 * One taking over of a photo lesson ("Übungen starten", "Später üben" or catching up in the list,
 * doc-13 P1 step 6, P7.3). Catching up adds a further entry; the latest one of a lesson counts.
 *
 * @property lessonId id of the lesson in the content database
 * @property requestId id of the request in the request log that delivered the lesson
 */
data class PhotoLessonTake(
    val id: Long = 0,
    val lessonId: String,
    val requestId: Long,
    val takenAt: Instant,
    val words: List<PhotoWordDecision>,
)

/**
 * One answer in a photo lesson (doc-13 P10.4). Kept apart from the answer log of the training
 * (doc-4 R12), so it changes neither progress nor a later optimization of the FSRS parameters.
 *
 * @property number position of the word in the lesson
 * @property entryId the entry of the word, null for a word not in the lexicon
 * @property responseMillis time from showing the exercise to the answer
 */
data class PhotoLessonAnswer(
    val lessonId: String,
    val number: Int,
    val entryId: String?,
    val kind: PhotoExerciseKind,
    val result: AnswerResult,
    val responseMillis: Long,
    val answeredAt: Instant,
)

/**
 * The log of photo lessons in the learner database (doc-13 P10.4): append only, without any word
 * content or text from the photo. Words not in the lexicon are referred to only by lesson and number.
 */
interface PhotoLessonLogRepository {
    /** Stores a taking over with the decisions on its words; returns it with its id. */
    suspend fun recordTake(take: PhotoLessonTake): PhotoLessonTake

    suspend fun recordAnswer(answer: PhotoLessonAnswer)

    /** All takings over, oldest first, for checks and later evaluation. */
    suspend fun takes(): List<PhotoLessonTake>

    /** The latest taking over of lesson [lessonId], which counts (P7.3); null before the first one. */
    suspend fun latestTake(lessonId: String): PhotoLessonTake?

    /** The answers given in lesson [lessonId], oldest first. */
    suspend fun answers(lessonId: String): List<PhotoLessonAnswer>
}

@Entity(
    tableName = "photo_lesson_take",
    foreignKeys = [
        ForeignKey(
            entity = AiRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["request_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("lesson_id"), Index("request_id")],
)
internal data class PhotoLessonTakeEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "lesson_id") val lessonId: String,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "taken_at") val takenAt: Instant,
)

@Entity(
    tableName = "photo_lesson_word",
    foreignKeys = [
        ForeignKey(
            entity = PhotoLessonTakeEntity::class,
            parentColumns = ["id"],
            childColumns = ["take_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("take_id"), Index("entry_id")],
)
internal data class PhotoLessonWordEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "take_id") val takeId: Long,
    @ColumnInfo(name = "word_number") val number: Int,
    @ColumnInfo(name = "entry_id") val entryId: String?,
    @ColumnInfo(name = "practised") val practised: Boolean,
    @ColumnInfo(name = "reserved") val reserved: Boolean,
    @ColumnInfo(name = "known") val known: Boolean,
    @ColumnInfo(name = "collected") val collected: Boolean,
    @ColumnInfo(name = "own_word") val ownWord: Boolean,
)

@Entity(tableName = "photo_lesson_answer", indices = [Index("lesson_id"), Index("entry_id")])
internal data class PhotoLessonAnswerEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "lesson_id") val lessonId: String,
    @ColumnInfo(name = "word_number") val number: Int,
    @ColumnInfo(name = "entry_id") val entryId: String?,
    @ColumnInfo(name = "exercise_kind") val kind: PhotoExerciseKind,
    @ColumnInfo(name = "result") val result: AnswerResult,
    @ColumnInfo(name = "response_millis") val responseMillis: Long,
    @ColumnInfo(name = "answered_at") val answeredAt: Instant,
)

/** All takings over with their words, read together. */
internal data class PhotoLessonTakeRows(
    val takes: List<PhotoLessonTakeEntity>,
    val words: List<PhotoLessonWordEntity>,
)

@Dao
internal interface PhotoLessonLogDao {
    @Insert
    suspend fun insert(take: PhotoLessonTakeEntity): Long

    @Insert
    suspend fun insert(words: List<PhotoLessonWordEntity>)

    @Transaction
    suspend fun insert(
        take: PhotoLessonTakeEntity,
        words: (Long) -> List<PhotoLessonWordEntity>,
    ): Long {
        val id = insert(take)
        insert(words(id))
        return id
    }

    @Insert
    suspend fun insert(answer: PhotoLessonAnswerEntity)

    @Query("SELECT * FROM photo_lesson_take ORDER BY id")
    suspend fun takes(): List<PhotoLessonTakeEntity>

    @Query("SELECT * FROM photo_lesson_word ORDER BY take_id, word_number")
    suspend fun words(): List<PhotoLessonWordEntity>

    /** Reads takings over and words in one transaction, so a taking over never lacks its words. */
    @Transaction
    suspend fun takesWithWords(): PhotoLessonTakeRows = PhotoLessonTakeRows(takes(), words())

    @Query("SELECT * FROM photo_lesson_answer WHERE lesson_id = :lessonId ORDER BY id")
    suspend fun answers(lessonId: String): List<PhotoLessonAnswerEntity>

    @Query("SELECT * FROM photo_lesson_take WHERE lesson_id = :lessonId ORDER BY id DESC LIMIT 1")
    suspend fun latestTake(lessonId: String): PhotoLessonTakeEntity?

    @Query("SELECT * FROM photo_lesson_word WHERE take_id = :takeId ORDER BY word_number")
    suspend fun words(takeId: Long): List<PhotoLessonWordEntity>

    /** The latest taking over of a lesson with its words, read together (indexed by `lesson_id`). */
    @Transaction
    suspend fun latestTakeWithWords(lessonId: String): PhotoLessonTakeRows? {
        val take = latestTake(lessonId) ?: return null
        return PhotoLessonTakeRows(listOf(take), words(take.id))
    }
}

internal class RoomPhotoLessonLogRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : PhotoLessonLogRepository {
        private val dao = database.photoLessonLogDao()

        override suspend fun recordTake(take: PhotoLessonTake): PhotoLessonTake {
            val id =
                dao.insert(PhotoLessonTakeEntity(0, take.lessonId, take.requestId, take.takenAt)) { id ->
                    take.words.map {
                        PhotoLessonWordEntity(
                            id = 0,
                            takeId = id,
                            number = it.number,
                            entryId = it.entryId,
                            practised = it.practised,
                            reserved = it.reserved,
                            known = it.known,
                            collected = it.collected,
                            ownWord = it.ownWord,
                        )
                    }
                }
            return take.copy(id = id)
        }

        override suspend fun recordAnswer(answer: PhotoLessonAnswer) =
            dao.insert(
                PhotoLessonAnswerEntity(
                    id = 0,
                    lessonId = answer.lessonId,
                    number = answer.number,
                    entryId = answer.entryId,
                    kind = answer.kind,
                    result = answer.result,
                    responseMillis = answer.responseMillis,
                    answeredAt = answer.answeredAt,
                ),
            )

        override suspend fun takes(): List<PhotoLessonTake> = dao.takesWithWords().takes()

        override suspend fun latestTake(lessonId: String): PhotoLessonTake? =
            dao.latestTakeWithWords(lessonId)?.takes()?.single()

        private fun PhotoLessonTakeRows.takes(): List<PhotoLessonTake> {
            val rows = this
            val words = rows.words.groupBy { it.takeId }
            return rows.takes.map { take ->
                PhotoLessonTake(
                    id = take.id,
                    lessonId = take.lessonId,
                    requestId = take.requestId,
                    takenAt = take.takenAt,
                    words =
                        words[take.id].orEmpty().map {
                            PhotoWordDecision(
                                it.number,
                                it.entryId,
                                it.practised,
                                it.reserved,
                                it.known,
                                it.collected,
                                it.ownWord,
                            )
                        },
                )
            }
        }

        override suspend fun answers(lessonId: String): List<PhotoLessonAnswer> =
            dao.answers(lessonId).map {
                PhotoLessonAnswer(
                    it.lessonId,
                    it.number,
                    it.entryId,
                    it.kind,
                    it.result,
                    it.responseMillis,
                    it.answeredAt,
                )
            }
    }
