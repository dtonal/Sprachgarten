package de.dtonal.sprachgarten.core.data.learner

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import java.time.Instant
import javax.inject.Inject

/** What a report is about (doc-12 I11.1, doc-13 P7.4, doc-15 T9.3). Stored by name, never rename. */
enum class AiReportKind {
    GAP_SENTENCE,
    STORY,

    /** A word of a photo lesson, with its sentence (doc-13 P7.4). */
    PHOTO_WORD,

    /** The sentence of a word of a photo lesson alone. */
    PHOTO_SENTENCE,

    /** A whole photo lesson, "Lektion melden" in the list. */
    PHOTO_LESSON,

    /** One sentence of a reading text, with its translation and explanations (doc-15 T9.3). */
    READING_SENTENCE,

    /** A reading text as a whole, as the checked answer with placeholders (doc-15 T9.3). */
    READING_TEXT,
}

/**
 * Optional reason of a report (doc-12 I8.1, I8.3); the same for sentences and stories. Photo lessons
 * add [WORD_MISRECOGNIZED] (doc-13 P7.4), reading texts [TEXT_MISREAD] and [NOTE_WRONG] (doc-15 T9.3).
 * Stored by name, never rename.
 */
enum class AiReportReason {
    /** "Spanisch falsch": the text in the language learned is wrong. */
    LANGUAGE_WRONG,
    TRANSLATION_WRONG,

    /** The solution of a gap or the correct option of a question is wrong. */
    SOLUTION_WRONG,
    UNKNOWN_GRAMMAR,
    OTHER,

    /** "Wort falsch erkannt": the service read or named a word of the photo wrongly (doc-13 P7.4). */
    WORD_MISRECOGNIZED,

    /** "Text falsch gelesen": the service read the text of the photo wrongly (doc-15 T9.3). */
    TEXT_MISREAD,

    /** "Erklärung falsch": an explanation of a sentence is wrong; the explanations go (doc-15 T9.3). */
    NOTE_WRONG,
    ;

    companion object {
        /** The reasons offered for gap sentences and stories (doc-12 I8.1). */
        val CONTENT = listOf(LANGUAGE_WRONG, TRANSLATION_WRONG, SOLUTION_WRONG, UNKNOWN_GRAMMAR, OTHER)

        /** The reasons offered in a photo lesson (doc-13 P7.4). */
        val PHOTO = listOf(WORD_MISRECOGNIZED, LANGUAGE_WRONG, TRANSLATION_WRONG, SOLUTION_WRONG, OTHER)

        /** The reasons offered for a sentence of a reading text and for the text as a whole (doc-15 T9.3). */
        val READING = listOf(TEXT_MISREAD, TRANSLATION_WRONG, NOTE_WRONG, OTHER)
    }
}

/**
 * A report of AI content (doc-12 I8, I11.1), with the full content because the content database no
 * longer has it.
 *
 * @property contentId id of the content in the content database
 * @property content the full content as JSON (doc-12 I6)
 * @property targetKind kind and [targetId] of the target of a gap sentence; null for a story
 * @property answerId the answer whose rating was taken back (gap sentences, SG-79)
 */
data class AiReport(
    val id: Long = 0,
    val reportedAt: Instant,
    val kind: AiReportKind,
    val contentId: String,
    val requestId: Long,
    val content: String,
    val targetKind: String? = null,
    val targetId: String? = null,
    val reason: AiReportReason? = null,
    val answerId: Long? = null,
)

/**
 * One opening of a story in "Lesen" (doc-12 I11.2). Created when the story is shown and brought up
 * to date while it stays open, so the counts survive the app being closed.
 *
 * @property listenedFirst the story was heard with "Erst hören" (doc-12 I3.8)
 * @property revealedAfterSentences after "Erst hören", the number of different sentences heard when
 *   the text was revealed; null if it was not revealed
 */
data class StoryReading(
    val id: Long = 0,
    val storyId: String,
    val requestId: Long,
    val openedAt: Instant,
    val activeMillis: Long = 0,
    val scrolledToEnd: Boolean = false,
    val translationsShown: Int = 0,
    val readAlouds: Int = 0,
    val listenedFirst: Boolean = false,
    val revealedAfterSentences: Int? = null,
)

/**
 * A tapped word (doc-12 I11.2).
 *
 * @property form the normalized word
 * @property entryId the entry shown, if the word is in the lexicon or an own word (SG-89)
 * @property targetWord the entry is a target word of the story
 * @property glossaryWord the explanation came from the glossary
 */
data class StoryWordTap(
    val readingId: Long,
    val tappedAt: Instant,
    val form: String,
    val entryId: String?,
    val targetWord: Boolean,
    val glossaryWord: Boolean,
)

/**
 * An answered comprehension question (doc-12 I11.2).
 *
 * @property responseMillis time from showing the story or from the previous answer to this one
 */
data class StoryQuestionAnswer(
    val readingId: Long,
    val answeredAt: Instant,
    val questionIndex: Int,
    val chosenOption: Int,
    val correct: Boolean,
    val responseMillis: Long,
)

/**
 * Reading data, the unlocking of "Lesen" and reports of AI content in the learner database (doc-12
 * I3.6, I11). Append only, except the counts of a reading that is still open.
 */
interface ReadingLogRepository {
    /** When "Lesen" was unlocked for [language] (`es`), or null if not yet (I3.6). */
    suspend fun unlockedAt(language: String): Instant?

    /** Stores the unlocking once; a later call keeps the first time. */
    suspend fun unlock(
        language: String,
        at: Instant,
    )

    /** Stores a new opening; returns it with its id. */
    suspend fun openReading(reading: StoryReading): StoryReading

    /** Brings the counts of an opening up to date. */
    suspend fun updateReading(reading: StoryReading)

    suspend fun recordTap(tap: StoryWordTap)

    suspend fun recordAnswer(answer: StoryQuestionAnswer)

    suspend fun report(report: AiReport): AiReport

    /** All openings, oldest first, for checks and later evaluation. */
    suspend fun readings(): List<StoryReading>

    suspend fun taps(readingId: Long): List<StoryWordTap>

    suspend fun answers(readingId: Long): List<StoryQuestionAnswer>

    suspend fun reports(): List<AiReport>
}

@Entity(tableName = "reading_unlock")
internal data class ReadingUnlockEntity(
    @PrimaryKey @ColumnInfo(name = "language") val language: String,
    @ColumnInfo(name = "unlocked_at") val unlockedAt: Instant,
)

@Entity(tableName = "story_reading", indices = [Index("story_id")])
internal data class StoryReadingEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "story_id") val storyId: String,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "opened_at") val openedAt: Instant,
    @ColumnInfo(name = "active_millis") val activeMillis: Long,
    @ColumnInfo(name = "scrolled_to_end") val scrolledToEnd: Boolean,
    @ColumnInfo(name = "translations_shown") val translationsShown: Int,
    @ColumnInfo(name = "read_alouds") val readAlouds: Int,
    @ColumnInfo(name = "listened_first", defaultValue = "0") val listenedFirst: Boolean,
    @ColumnInfo(name = "revealed_after_sentences") val revealedAfterSentences: Int?,
)

@Entity(
    tableName = "story_word_tap",
    foreignKeys = [
        ForeignKey(
            entity = StoryReadingEntity::class,
            parentColumns = ["id"],
            childColumns = ["reading_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("reading_id")],
)
internal data class StoryWordTapEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "reading_id") val readingId: Long,
    @ColumnInfo(name = "tapped_at") val tappedAt: Instant,
    @ColumnInfo(name = "form") val form: String,
    @ColumnInfo(name = "entry_id") val entryId: String?,
    @ColumnInfo(name = "target_word") val targetWord: Boolean,
    @ColumnInfo(name = "glossary_word") val glossaryWord: Boolean,
)

@Entity(
    tableName = "story_answer",
    foreignKeys = [
        ForeignKey(
            entity = StoryReadingEntity::class,
            parentColumns = ["id"],
            childColumns = ["reading_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("reading_id")],
)
internal data class StoryAnswerEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "reading_id") val readingId: Long,
    @ColumnInfo(name = "answered_at") val answeredAt: Instant,
    @ColumnInfo(name = "question_index") val questionIndex: Int,
    @ColumnInfo(name = "chosen_option") val chosenOption: Int,
    @ColumnInfo(name = "correct") val correct: Boolean,
    @ColumnInfo(name = "response_millis") val responseMillis: Long,
)

@Entity(tableName = "ai_report", indices = [Index("reported_at")])
internal data class AiReportEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "reported_at") val reportedAt: Instant,
    @ColumnInfo(name = "kind") val kind: AiReportKind,
    @ColumnInfo(name = "content_id") val contentId: String,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "content") val content: String,
    @ColumnInfo(name = "target_kind") val targetKind: String?,
    @ColumnInfo(name = "target_id") val targetId: String?,
    @ColumnInfo(name = "reason") val reason: AiReportReason?,
    @ColumnInfo(name = "answer_id") val answerId: Long?,
)

@Dao
internal interface ReadingLogDao {
    @Query("SELECT unlocked_at FROM reading_unlock WHERE language = :language")
    suspend fun unlockedAt(language: String): Instant?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(unlock: ReadingUnlockEntity)

    @Insert
    suspend fun insert(reading: StoryReadingEntity): Long

    @Query(
        "UPDATE story_reading SET active_millis = :activeMillis, scrolled_to_end = :scrolledToEnd, " +
            "translations_shown = :translationsShown, read_alouds = :readAlouds, " +
            "listened_first = :listenedFirst, revealed_after_sentences = :revealedAfterSentences WHERE id = :id",
    )
    suspend fun update(
        id: Long,
        activeMillis: Long,
        scrolledToEnd: Boolean,
        translationsShown: Int,
        readAlouds: Int,
        listenedFirst: Boolean,
        revealedAfterSentences: Int?,
    )

    @Insert
    suspend fun insert(tap: StoryWordTapEntity)

    @Insert
    suspend fun insert(answer: StoryAnswerEntity)

    @Insert
    suspend fun insert(report: AiReportEntity): Long

    @Query("SELECT * FROM story_reading ORDER BY id")
    suspend fun readings(): List<StoryReadingEntity>

    @Query("SELECT * FROM story_word_tap WHERE reading_id = :readingId ORDER BY id")
    suspend fun taps(readingId: Long): List<StoryWordTapEntity>

    @Query("SELECT * FROM story_answer WHERE reading_id = :readingId ORDER BY id")
    suspend fun answers(readingId: Long): List<StoryAnswerEntity>

    @Query("SELECT content FROM ai_report WHERE target_kind = :kind AND target_id = :target")
    suspend fun reportedSentences(
        kind: String,
        target: String,
    ): List<String>

    @Query("SELECT * FROM ai_report ORDER BY id")
    suspend fun reports(): List<AiReportEntity>
}

internal class RoomReadingLogRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : ReadingLogRepository {
        private val dao = database.readingLogDao()

        override suspend fun unlockedAt(language: String): Instant? = dao.unlockedAt(language)

        override suspend fun unlock(
            language: String,
            at: Instant,
        ) = dao.insert(ReadingUnlockEntity(language, at))

        override suspend fun openReading(reading: StoryReading): StoryReading {
            val id =
                dao.insert(
                    StoryReadingEntity(
                        id = 0,
                        storyId = reading.storyId,
                        requestId = reading.requestId,
                        openedAt = reading.openedAt,
                        activeMillis = reading.activeMillis,
                        scrolledToEnd = reading.scrolledToEnd,
                        translationsShown = reading.translationsShown,
                        readAlouds = reading.readAlouds,
                        listenedFirst = reading.listenedFirst,
                        revealedAfterSentences = reading.revealedAfterSentences,
                    ),
                )
            return reading.copy(id = id)
        }

        override suspend fun updateReading(reading: StoryReading) =
            dao.update(
                reading.id,
                reading.activeMillis,
                reading.scrolledToEnd,
                reading.translationsShown,
                reading.readAlouds,
                reading.listenedFirst,
                reading.revealedAfterSentences,
            )

        override suspend fun recordTap(tap: StoryWordTap) =
            dao.insert(
                StoryWordTapEntity(
                    0,
                    tap.readingId,
                    tap.tappedAt,
                    tap.form,
                    tap.entryId,
                    tap.targetWord,
                    tap.glossaryWord,
                ),
            )

        override suspend fun recordAnswer(answer: StoryQuestionAnswer) =
            dao.insert(
                StoryAnswerEntity(
                    0,
                    answer.readingId,
                    answer.answeredAt,
                    answer.questionIndex,
                    answer.chosenOption,
                    answer.correct,
                    answer.responseMillis,
                ),
            )

        override suspend fun report(report: AiReport): AiReport {
            val id =
                dao.insert(
                    AiReportEntity(
                        id = 0,
                        reportedAt = report.reportedAt,
                        kind = report.kind,
                        contentId = report.contentId,
                        requestId = report.requestId,
                        content = report.content,
                        targetKind = report.targetKind,
                        targetId = report.targetId,
                        reason = report.reason,
                        answerId = report.answerId,
                    ),
                )
            return report.copy(id = id)
        }

        override suspend fun readings(): List<StoryReading> =
            dao.readings().map {
                StoryReading(
                    id = it.id,
                    storyId = it.storyId,
                    requestId = it.requestId,
                    openedAt = it.openedAt,
                    activeMillis = it.activeMillis,
                    scrolledToEnd = it.scrolledToEnd,
                    translationsShown = it.translationsShown,
                    readAlouds = it.readAlouds,
                    listenedFirst = it.listenedFirst,
                    revealedAfterSentences = it.revealedAfterSentences,
                )
            }

        override suspend fun taps(readingId: Long): List<StoryWordTap> =
            dao.taps(readingId).map {
                StoryWordTap(it.readingId, it.tappedAt, it.form, it.entryId, it.targetWord, it.glossaryWord)
            }

        override suspend fun answers(readingId: Long): List<StoryQuestionAnswer> =
            dao.answers(readingId).map {
                StoryQuestionAnswer(
                    it.readingId,
                    it.answeredAt,
                    it.questionIndex,
                    it.chosenOption,
                    it.correct,
                    it.responseMillis,
                )
            }

        override suspend fun reports(): List<AiReport> =
            dao.reports().map {
                AiReport(
                    it.id,
                    it.reportedAt,
                    it.kind,
                    it.contentId,
                    it.requestId,
                    it.content,
                    it.targetKind,
                    it.targetId,
                    it.reason,
                    it.answerId,
                )
            }
    }
