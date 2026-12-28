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
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.PhotoLessonStatus
import de.dtonal.sprachgarten.core.learner.PhotoPart
import de.dtonal.sprachgarten.core.learner.PhotoRejection
import de.dtonal.sprachgarten.core.learner.ReadingAnswerCounts
import de.dtonal.sprachgarten.core.learner.ReadingPart
import de.dtonal.sprachgarten.core.learner.ReadingRejection
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingStatus
import java.time.Instant
import javax.inject.Inject

/** Why a request was sent (doc-12 I11.3). */
enum class AiRequestOccasion {
    SESSION_END,
    APP_START,
    ON_DEMAND,
    AUTO_RETRY,
}

/** Result of a request that was sent (doc-12 I11.3, I9). */
enum class AiRequestOutcome {
    SUCCESS,
    NO_NETWORK,
    TIMEOUT,
    KEY_REJECTED,
    RATE_LIMITED,
    SERVICE_ERROR,

    /** Cut off, unreadable or not in the schema as a whole. */
    INVALID_FORMAT,
    ;

    companion object {
        /** The outcome of a failed request; null for errors that stop a request before it is sent. */
        fun of(error: AiError): AiRequestOutcome? =
            when (error) {
                AiError.NO_KEY, AiError.DAILY_LIMIT_REACHED -> null
                AiError.KEY_REJECTED -> KEY_REJECTED
                AiError.NO_NETWORK -> NO_NETWORK
                AiError.TIMEOUT -> TIMEOUT
                AiError.RATE_LIMITED -> RATE_LIMITED
                AiError.SERVICE_ERROR -> SERVICE_ERROR
                AiError.INVALID_RESPONSE -> INVALID_FORMAT
            }
    }
}

/**
 * One rejected piece of content of a request (doc-12 I7, I11.3).
 *
 * @property target the target of a rejected gap sentence, if the answer named one
 * @property text the rejected sentence, to tune the working instructions; not shown anywhere
 */
data class AiRejectionRecord(
    val reason: AiRejectReason,
    val target: AiTarget? = null,
    val text: String? = null,
)

/**
 * What the request log adds for a photo lesson (doc-13 P10.3): counts and reasons only, never text
 * from the photo, because it may contain private details.
 *
 * @property status the status of the answer (P2.2); null without a readable answer
 * @property wordsFromText words the service read on the photo (`source` `text`)
 * @property wordsFromImage things the service named in the image (`source` `image`)
 * @property sentencesFromPhoto delivered sentences taken from the photo (`fromPhoto`)
 * @property foundInLexicon words matched to a lexicon entry (P3.2)
 * @property foundOwnWords words matched to an own word (`personal:es:…`)
 * @property ambiguous words with several readings for Person A to choose from
 * @property notFound words without an entry (P4)
 * @property acceptedSentences sentences that passed the check (P6.3)
 * @property rejections words, texts and sentences dropped one by one, by position and reason
 */
data class AiPhotoRequestDetails(
    val status: PhotoLessonStatus?,
    val wordsFromText: Int = 0,
    val wordsFromImage: Int = 0,
    val texts: Int = 0,
    val sentences: Int = 0,
    val sentencesFromPhoto: Int = 0,
    val foundInLexicon: Int = 0,
    val foundOwnWords: Int = 0,
    val ambiguous: Int = 0,
    val notFound: Int = 0,
    val acceptedSentences: Int = 0,
    val rejections: List<PhotoRejection> = emptyList(),
)

/**
 * What the request log adds for a reading text (doc-15 T9.1): counts, flags and reasons only, never
 * text, because the input may contain private details.
 *
 * @property status the status of the answer (T2.2); null without a readable answer
 * @property truncated the service stopped after the maximum number of sentences
 * @property delivered sentences, explanations and glossary words of the answer before the check
 * @property acceptedSentences sentences that passed the check (T3), likewise [acceptedNotes] and
 *   [acceptedGlossaryWords]
 * @property placeholders placeholders in texts and translations of the answer (T6.2)
 * @property pastedChars characters of the pasted text that was sent; null for an image
 * @property pastedReplacements e-mail addresses and phone numbers replaced before sending; null for
 *   an image
 * @property rejections sentences, explanations and glossary words dropped one by one (T3)
 */
data class AiReadingRequestDetails(
    val source: ReadingSource,
    val status: ReadingStatus?,
    val truncated: Boolean = false,
    val delivered: ReadingAnswerCounts = ReadingAnswerCounts(),
    val acceptedSentences: Int = 0,
    val acceptedNotes: Int = 0,
    val acceptedGlossaryWords: Int = 0,
    val placeholders: Int = 0,
    val pastedChars: Int? = null,
    val pastedReplacements: Int? = null,
    val rejections: List<ReadingRejection> = emptyList(),
)

/**
 * One entry of the request log (doc-12 I11.3). Requests stopped before sending (no key, daily limit)
 * are not logged: they reached no service.
 *
 * @property language language of the content, e.g. `es`
 * @property model model and [effort] as the service reported them; null without an answer
 * @property delivered pieces of content the answer had: gap sentences, or 1 for a story
 * @property accepted pieces of content that passed the checks
 * @property photo the details of a photo request (doc-13 P10.3); null for every other kind
 * @property reading the details of a request for a reading text (doc-15 T9.1); null for every other
 *   kind
 */
data class AiRequestRecord(
    val id: Long = 0,
    val requestedAt: Instant,
    val kind: AiRequestKind,
    val occasion: AiRequestOccasion,
    val language: String,
    val model: String?,
    val effort: String?,
    val promptVersion: Int,
    val formatVersion: Int,
    val inputTokens: Long?,
    val outputTokens: Long?,
    val durationMillis: Long?,
    val outcome: AiRequestOutcome,
    val delivered: Int,
    val accepted: Int,
    val rejections: List<AiRejectionRecord> = emptyList(),
    val photo: AiPhotoRequestDetails? = null,
    val reading: AiReadingRequestDetails? = null,
)

/** The request log in the learner database: append only, backed up like the answer log. */
interface AiRequestLogRepository {
    /** Stores a request with its rejections; returns it with its new id. */
    suspend fun record(request: AiRequestRecord): AiRequestRecord

    /** Requests since [from], oldest first, e.g. those of the current learning day. */
    suspend fun since(from: Instant): List<AiRequestRecord>
}

@Entity(tableName = "ai_request", indices = [Index("requested_at")])
internal data class AiRequestEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "requested_at") val requestedAt: Instant,
    @ColumnInfo(name = "kind") val kind: AiRequestKind,
    @ColumnInfo(name = "occasion") val occasion: AiRequestOccasion,
    @ColumnInfo(name = "language") val language: String,
    @ColumnInfo(name = "model") val model: String?,
    @ColumnInfo(name = "effort") val effort: String?,
    @ColumnInfo(name = "prompt_version") val promptVersion: Int,
    @ColumnInfo(name = "format_version") val formatVersion: Int,
    @ColumnInfo(name = "input_tokens") val inputTokens: Long?,
    @ColumnInfo(name = "output_tokens") val outputTokens: Long?,
    @ColumnInfo(name = "duration_millis") val durationMillis: Long?,
    @ColumnInfo(name = "outcome") val outcome: AiRequestOutcome,
    @ColumnInfo(name = "delivered") val delivered: Int,
    @ColumnInfo(name = "accepted") val accepted: Int,
)

@Entity(
    tableName = "ai_rejection",
    foreignKeys = [
        ForeignKey(
            entity = AiRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["request_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("request_id")],
)
internal data class AiRejectionEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "reason") val reason: AiRejectReason,
    @ColumnInfo(name = "target_kind") val targetKind: String?,
    @ColumnInfo(name = "target_id") val targetId: String?,
    @ColumnInfo(name = "text") val text: String?,
)

/** Details of a photo request (doc-13 P10.3), one row per request of kind photo. */
@Entity(
    tableName = "ai_photo_request",
    foreignKeys = [
        ForeignKey(
            entity = AiRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["request_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class AiPhotoRequestEntity(
    @PrimaryKey @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "status") val status: PhotoLessonStatus?,
    @ColumnInfo(name = "words_from_text") val wordsFromText: Int,
    @ColumnInfo(name = "words_from_image") val wordsFromImage: Int,
    @ColumnInfo(name = "texts") val texts: Int,
    @ColumnInfo(name = "sentences") val sentences: Int,
    @ColumnInfo(name = "sentences_from_photo") val sentencesFromPhoto: Int,
    @ColumnInfo(name = "found_in_lexicon") val foundInLexicon: Int,
    @ColumnInfo(name = "found_own_words") val foundOwnWords: Int,
    @ColumnInfo(name = "ambiguous") val ambiguous: Int,
    @ColumnInfo(name = "not_found") val notFound: Int,
    @ColumnInfo(name = "accepted_sentences") val acceptedSentences: Int,
)

/** A word, text or sentence of a photo answer dropped by the check, without its text (doc-13 P3.1). */
@Entity(
    tableName = "ai_photo_rejection",
    foreignKeys = [
        ForeignKey(
            entity = AiRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["request_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("request_id")],
)
internal data class AiPhotoRejectionEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "part") val part: PhotoPart,
    @ColumnInfo(name = "number") val number: Int,
    @ColumnInfo(name = "reason") val reason: AiRejectReason,
)

/** Details of a request for a reading text (doc-15 T9.1), one row per such request. */
@Entity(
    tableName = "ai_reading_request",
    foreignKeys = [
        ForeignKey(
            entity = AiRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["request_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class AiReadingRequestEntity(
    @PrimaryKey @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "source") val source: ReadingSource,
    @ColumnInfo(name = "status") val status: ReadingStatus?,
    @ColumnInfo(name = "truncated") val truncated: Boolean,
    @ColumnInfo(name = "sentences") val sentences: Int,
    @ColumnInfo(name = "notes") val notes: Int,
    @ColumnInfo(name = "glossary_words") val glossaryWords: Int,
    @ColumnInfo(name = "accepted_sentences") val acceptedSentences: Int,
    @ColumnInfo(name = "accepted_notes") val acceptedNotes: Int,
    @ColumnInfo(name = "accepted_glossary_words") val acceptedGlossaryWords: Int,
    @ColumnInfo(name = "placeholders") val placeholders: Int,
    @ColumnInfo(name = "pasted_chars") val pastedChars: Int?,
    @ColumnInfo(name = "pasted_replacements") val pastedReplacements: Int?,
)

/** A sentence, explanation or glossary word of a reading answer dropped by the check, without text. */
@Entity(
    tableName = "ai_reading_rejection",
    foreignKeys = [
        ForeignKey(
            entity = AiRequestEntity::class,
            parentColumns = ["id"],
            childColumns = ["request_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("request_id")],
)
internal data class AiReadingRejectionEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "request_id") val requestId: Long,
    @ColumnInfo(name = "part") val part: ReadingPart,
    @ColumnInfo(name = "number") val number: Int,
    @ColumnInfo(name = "sentence") val sentence: Int?,
    @ColumnInfo(name = "reason") val reason: AiRejectReason,
)

/** The details of a photo or reading request with their rejections, stored with the request. */
internal sealed interface AiRequestDetailRows {
    data class Photo(
        val details: AiPhotoRequestEntity,
        val rejections: List<AiPhotoRejectionEntity>,
    ) : AiRequestDetailRows

    data class Reading(
        val details: AiReadingRequestEntity,
        val rejections: List<AiReadingRejectionEntity>,
    ) : AiRequestDetailRows
}

@Dao
internal interface AiRequestLogDao {
    @Insert
    suspend fun insert(request: AiRequestEntity): Long

    @Insert
    suspend fun insert(rejections: List<AiRejectionEntity>)

    @Insert
    suspend fun insert(photo: AiPhotoRequestEntity)

    @Insert
    suspend fun insertPhotoRejections(rejections: List<AiPhotoRejectionEntity>)

    @Insert
    suspend fun insert(reading: AiReadingRequestEntity)

    @Insert
    suspend fun insertReadingRejections(rejections: List<AiReadingRejectionEntity>)

    @Transaction
    suspend fun insert(
        request: AiRequestEntity,
        rejections: (Long) -> List<AiRejectionEntity>,
        details: (Long) -> List<AiRequestDetailRows> = { emptyList() },
    ): Long {
        val id = insert(request)
        insert(rejections(id))
        details(id).forEach {
            when (it) {
                is AiRequestDetailRows.Photo -> {
                    insert(it.details)
                    insertPhotoRejections(it.rejections)
                }

                is AiRequestDetailRows.Reading -> {
                    insert(it.details)
                    insertReadingRejections(it.rejections)
                }
            }
        }
        return id
    }

    @Query("SELECT * FROM ai_request WHERE requested_at >= :from ORDER BY id")
    suspend fun since(from: Instant): List<AiRequestEntity>

    @Query("SELECT * FROM ai_rejection WHERE request_id IN (:requestIds) ORDER BY id")
    suspend fun rejections(requestIds: List<Long>): List<AiRejectionEntity>

    @Query("SELECT * FROM ai_photo_request WHERE request_id IN (:requestIds)")
    suspend fun photoDetails(requestIds: List<Long>): List<AiPhotoRequestEntity>

    @Query("SELECT * FROM ai_photo_rejection WHERE request_id IN (:requestIds) ORDER BY id")
    suspend fun photoRejections(requestIds: List<Long>): List<AiPhotoRejectionEntity>

    @Query("SELECT * FROM ai_reading_request WHERE request_id IN (:requestIds)")
    suspend fun readingDetails(requestIds: List<Long>): List<AiReadingRequestEntity>

    @Query("SELECT * FROM ai_reading_rejection WHERE request_id IN (:requestIds) ORDER BY id")
    suspend fun readingRejections(requestIds: List<Long>): List<AiReadingRejectionEntity>
}

internal class RoomAiRequestLogRepository
    @Inject
    constructor(
        database: LearnerDatabase,
    ) : AiRequestLogRepository {
        private val dao = database.aiRequestLogDao()

        override suspend fun record(request: AiRequestRecord): AiRequestRecord {
            require(request.photo == null || request.kind == AiRequestKind.PHOTO_LESSON) {
                "Photo details belong to photo requests only"
            }
            require(request.reading == null || request.kind == AiRequestKind.TEXT_READING) {
                "Reading details belong to requests for reading texts only"
            }
            require(request.photo == null || request.reading == null) {
                "A request is either a photo lesson or a reading text"
            }
            val id =
                dao.insert(
                    request.toEntity(),
                    rejections = { id ->
                        request.rejections.map {
                            AiRejectionEntity(0, id, it.reason, it.target?.kind?.json, it.target?.id, it.text)
                        }
                    },
                    details = { id ->
                        listOfNotNull(
                            request.photo?.let { AiRequestDetailRows.Photo(it.toEntity(id), it.rejectionEntities(id)) },
                            request.reading?.let {
                                AiRequestDetailRows.Reading(it.toEntity(id), it.rejectionEntities(id))
                            },
                        )
                    },
                )
            return request.copy(id = id)
        }

        override suspend fun since(from: Instant): List<AiRequestRecord> {
            val requests = dao.since(from)
            val chunks = requests.map { it.id }.chunked(MAX_IDS_PER_QUERY)
            val rejections = chunks.flatMap { dao.rejections(it) }.groupBy { it.requestId }
            val photos = chunks.flatMap { dao.photoDetails(it) }.associateBy { it.requestId }
            val photoRejections = chunks.flatMap { dao.photoRejections(it) }.groupBy { it.requestId }
            val readings = chunks.flatMap { dao.readingDetails(it) }.associateBy { it.requestId }
            val readingRejections = chunks.flatMap { dao.readingRejections(it) }.groupBy { it.requestId }
            return requests.map { request ->
                request.toModel(
                    rejections = rejections[request.id].orEmpty(),
                    photo = photos[request.id]?.toModel(photoRejections[request.id].orEmpty()),
                    reading = readings[request.id]?.toModel(readingRejections[request.id].orEmpty()),
                )
            }
        }

        private fun AiReadingRequestDetails.toEntity(requestId: Long) =
            AiReadingRequestEntity(
                requestId = requestId,
                source = source,
                status = status,
                truncated = truncated,
                sentences = delivered.sentences,
                notes = delivered.notes,
                glossaryWords = delivered.glossaryWords,
                acceptedSentences = acceptedSentences,
                acceptedNotes = acceptedNotes,
                acceptedGlossaryWords = acceptedGlossaryWords,
                placeholders = placeholders,
                pastedChars = pastedChars,
                pastedReplacements = pastedReplacements,
            )

        private fun AiReadingRequestDetails.rejectionEntities(requestId: Long) =
            rejections.map { AiReadingRejectionEntity(0, requestId, it.part, it.number, it.sentence, it.reason) }

        private fun AiReadingRequestEntity.toModel(rejections: List<AiReadingRejectionEntity>) =
            AiReadingRequestDetails(
                source = source,
                status = status,
                truncated = truncated,
                delivered = ReadingAnswerCounts(sentences, notes, glossaryWords),
                acceptedSentences = acceptedSentences,
                acceptedNotes = acceptedNotes,
                acceptedGlossaryWords = acceptedGlossaryWords,
                placeholders = placeholders,
                pastedChars = pastedChars,
                pastedReplacements = pastedReplacements,
                rejections = rejections.map { ReadingRejection(it.part, it.number, it.reason, it.sentence) },
            )

        private fun AiPhotoRequestDetails.toEntity(requestId: Long) =
            AiPhotoRequestEntity(
                requestId = requestId,
                status = status,
                wordsFromText = wordsFromText,
                wordsFromImage = wordsFromImage,
                texts = texts,
                sentences = sentences,
                sentencesFromPhoto = sentencesFromPhoto,
                foundInLexicon = foundInLexicon,
                foundOwnWords = foundOwnWords,
                ambiguous = ambiguous,
                notFound = notFound,
                acceptedSentences = acceptedSentences,
            )

        private fun AiPhotoRequestDetails.rejectionEntities(requestId: Long) =
            rejections.map { AiPhotoRejectionEntity(0, requestId, it.part, it.number, it.reason) }

        private fun AiPhotoRequestEntity.toModel(rejections: List<AiPhotoRejectionEntity>) =
            AiPhotoRequestDetails(
                status = status,
                wordsFromText = wordsFromText,
                wordsFromImage = wordsFromImage,
                texts = texts,
                sentences = sentences,
                sentencesFromPhoto = sentencesFromPhoto,
                foundInLexicon = foundInLexicon,
                foundOwnWords = foundOwnWords,
                ambiguous = ambiguous,
                notFound = notFound,
                acceptedSentences = acceptedSentences,
                rejections = rejections.map { PhotoRejection(it.part, it.number, it.reason) },
            )

        private fun AiRequestRecord.toEntity() =
            AiRequestEntity(
                id = 0,
                requestedAt = requestedAt,
                kind = kind,
                occasion = occasion,
                language = language,
                model = model,
                effort = effort,
                promptVersion = promptVersion,
                formatVersion = formatVersion,
                inputTokens = inputTokens,
                outputTokens = outputTokens,
                durationMillis = durationMillis,
                outcome = outcome,
                delivered = delivered,
                accepted = accepted,
            )

        private fun AiRequestEntity.toModel(
            rejections: List<AiRejectionEntity>,
            photo: AiPhotoRequestDetails?,
            reading: AiReadingRequestDetails?,
        ) = AiRequestRecord(
            id = id,
            requestedAt = requestedAt,
            kind = kind,
            occasion = occasion,
            language = language,
            model = model,
            effort = effort,
            promptVersion = promptVersion,
            formatVersion = formatVersion,
            inputTokens = inputTokens,
            outputTokens = outputTokens,
            durationMillis = durationMillis,
            outcome = outcome,
            delivered = delivered,
            accepted = accepted,
            rejections =
                rejections.map { row ->
                    val kind = AiTargetKind.entries.find { it.json == row.targetKind }
                    AiRejectionRecord(
                        reason = row.reason,
                        target = if (kind != null && row.targetId != null) AiTarget(kind, row.targetId) else null,
                        text = row.text,
                    )
                },
            photo = photo,
            reading = reading,
        )

        private companion object {
            const val MAX_IDS_PER_QUERY = 500
        }
    }
