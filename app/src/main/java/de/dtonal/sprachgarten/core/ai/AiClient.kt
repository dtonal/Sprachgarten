package de.dtonal.sprachgarten.core.ai

/**
 * What a request is for. The request log (doc-12 I11.3) and the fake tell requests apart by it.
 */
enum class AiRequestKind {
    /** Gap sentences for the sentence pool (doc-12 I2, I4.1). */
    GAP_SENTENCES,

    /** Mini story for "Lesen" (doc-12 I3). */
    STORY,

    /** Short request from the settings that checks key and connection (SG-74). */
    CONNECTION_TEST,

    /** Suggestions for an own word in the input form, only after confirmation (doc-3 E20, SG-86). */
    WORD_SUGGESTION,

    /** Words, texts and sentences from a photo, on demand (doc-13 P2); sends an image. */
    PHOTO_LESSON,

    /**
     * A Spanish text to read with translation, explanations and glossary, on demand (doc-15 T2):
     * from a photo or screenshot as an image, or pasted or shared text without an image.
     */
    TEXT_READING,
}

/** Media types of an image a request can carry. Prepared photos are always JPEG (doc-13 P2.1, doc-15 T2.1). */
enum class AiImageMediaType(
    val mimeType: String,
) {
    JPEG("image/jpeg"),
}

/**
 * An image sent with a request (doc-13 P2.1), as encoded bytes. The caller prepares it before: turned,
 * scaled down and encoded again without metadata (doc-13 P9.1), so only the picture leaves the device.
 */
class AiImage(
    val data: ByteArray,
    val mediaType: AiImageMediaType = AiImageMediaType.JPEG,
) {
    init {
        require(data.isNotEmpty()) { "An image needs data." }
    }

    override fun equals(other: Any?): Boolean =
        other is AiImage && mediaType == other.mediaType && data.contentEquals(other.data)

    override fun hashCode(): Int = 31 * data.contentHashCode() + mediaType.hashCode()

    override fun toString(): String = "AiImage(${mediaType.mimeType}, ${data.size} bytes)"
}

/**
 * One request to the AI service, independent of the provider (doc-3 E16).
 *
 * @property instructions the working instructions (system prompt), versioned with the app (doc-12 I5)
 * @property input the request data for this request (doc-12 I5)
 * @property jsonSchema JSON schema of the answer as JSON text; the service is asked to answer
 *   exactly in it (doc-12 I6). Null for free text.
 * @property maxOutputTokens upper bound for the answer
 * @property image an image the service looks at together with [input], e.g. the photo of a photo
 *   lesson (doc-13 P2.1) or of a reading text (doc-15 T2.1). Null for requests with text only.
 */
data class AiRequest(
    val kind: AiRequestKind,
    val instructions: String,
    val input: String,
    val jsonSchema: String? = null,
    val maxOutputTokens: Int = DEFAULT_MAX_OUTPUT_TOKENS,
    val image: AiImage? = null,
) {
    init {
        require(maxOutputTokens > 0) { "maxOutputTokens must be positive." }
    }

    companion object {
        /** Enough for a story with glossary and questions (doc-3 E16: about 740 tokens). */
        const val DEFAULT_MAX_OUTPUT_TOKENS = 8_000
    }
}

/**
 * Answer of the service, for the request log (doc-12 I11.3).
 *
 * @property text the answer as text; JSON if the request had a schema. Not checked here: the
 *   checks of doc-12 I7 decide whether the content is usable.
 * @property model model that answered
 * @property effort effort setting the request used
 */
data class AiResponse(
    val text: String,
    val model: String,
    val effort: String,
    val inputTokens: Long,
    val outputTokens: Long,
    val durationMillis: Long,
)

/** Who answers the requests, so the app can name the provider before sending (doc-3 E20). */
enum class AiProvider {
    /** The Claude API of Anthropic. */
    ANTHROPIC,

    /** The fake of the debug build and the tests; nothing leaves the device. */
    FAKE,
}

/** Why a request brought no answer (doc-12 I9). */
enum class AiError {
    /** No key is set on this device; no request was sent. */
    NO_KEY,

    /** The service rejected the key (HTTP 401), or it was rejected before. */
    KEY_REJECTED,

    /** The daily limit of requests is reached (doc-3 E16); no request was sent. */
    DAILY_LIMIT_REACHED,

    /** The service could not be reached. */
    NO_NETWORK,

    /**
     * No answer within the time limit (doc-12 I13, `aiRequestTimeoutSeconds`; for a photo lesson
     * `photoRequestTimeoutSeconds`, doc-13 P12; for a reading text `readingRequestTimeoutSeconds`,
     * doc-15 T2.3).
     */
    TIMEOUT,

    /** Too many requests (HTTP 429), e.g. the rate limit of the workspace. */
    RATE_LIMITED,

    /** Any other error of the service, e.g. HTTP 5xx, overloaded or the monthly limit. */
    SERVICE_ERROR,

    /** An answer came, but without usable text: cut off, refused or unreadable. */
    INVALID_RESPONSE,
}

/** Result of a request: the answer or why there is none. */
sealed interface AiResult {
    data class Success(
        val response: AiResponse,
    ) : AiResult

    data class Failure(
        val error: AiError,
    ) : AiResult
}

/**
 * Sends a request to an AI service (doc-3 E16). Implementations: the real one for the Claude API
 * and a fake for tests and the debug build. The rest of the app goes through [AiService], which
 * adds the key and the daily limit; only `di` picks the implementation.
 *
 * Never throws for errors of the service or the network: they come back as [AiResult.Failure].
 * A client only returns [AiError.KEY_REJECTED] and the errors from [AiError.NO_NETWORK] on.
 */
interface AiClient {
    val provider: AiProvider

    suspend fun send(
        request: AiRequest,
        apiKey: String,
    ): AiResult
}
