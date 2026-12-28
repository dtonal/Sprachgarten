package de.dtonal.sprachgarten.core.ai

import java.time.Duration

/**
 * Settings of the Claude implementation behind `core.ai` (doc-3 E16). Model and effort can change
 * without changing the concept.
 *
 * @property model model id of the Claude API
 * @property effort effort level of the request (`output_config.effort`)
 * @property requestTimeout time limit of one request (doc-12 I13, `aiRequestTimeoutSeconds`)
 * @property photoRequestTimeout time limit of a photo lesson, longer because image and answer are
 *   larger (doc-13 P8, P12, `photoRequestTimeoutSeconds`)
 * @property readingRequestTimeout time limit of a reading text, longer still because the answer can
 *   hold a whole page with translation (doc-15 T2.3, T11, `readingRequestTimeoutSeconds`)
 */
data class ClaudeSettings(
    val model: String = "claude-sonnet-5-5",
    val effort: String = "low",
    val requestTimeout: Duration = Duration.ofSeconds(30),
    val photoRequestTimeout: Duration = Duration.ofSeconds(45),
    val readingRequestTimeout: Duration = Duration.ofSeconds(90),
) {
    /** The time limit for a request of [kind]. */
    fun timeoutFor(kind: AiRequestKind): Duration =
        when (kind) {
            AiRequestKind.PHOTO_LESSON -> photoRequestTimeout

            AiRequestKind.TEXT_READING -> readingRequestTimeout

            AiRequestKind.GAP_SENTENCES,
            AiRequestKind.STORY,
            AiRequestKind.CONNECTION_TEST,
            AiRequestKind.WORD_SUGGESTION,
            -> requestTimeout
        }
}

/**
 * Limits of the app for AI requests (doc-3 E16, Kostenbremse).
 *
 * @property dailyRequestLimit learning content and connection tests per device and learning day, failed ones included (doc-12 I9)
 */
data class AiLimits(
    val dailyRequestLimit: Int = 20,
    val wordRequestLimit: Int = 100,
) {
    init {
        require(wordRequestLimit >= 0)
        require(dailyRequestLimit >= 0) { "dailyRequestLimit must not be negative." }
    }
}
