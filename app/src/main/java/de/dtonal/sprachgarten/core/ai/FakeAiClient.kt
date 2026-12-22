package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.delay

/**
 * Fake behind [AiClient] for unit tests, the emulator and the debug build (doc-3 E16): never
 * calls a service, so no real key is needed or used.
 *
 * Without further setup it answers each kind with fixed, valid sample content in the format of
 * doc-12 I6. The error cases come from the key, so they can be tried in the emulator through the
 * settings: a key from [FAILURE_KEYS] (e.g. `fake-401`) fails with that error, any other key
 * succeeds. [ERROR_INVALID_JSON] answers with text that is not JSON.
 *
 * @param content answer text per request; tests pass their own to script answers
 * @param delayMillis simulated duration of a request, e.g. to see the waiting state
 */
class FakeAiClient(
    private val content: (AiRequest) -> String = ::sampleContent,
    private val delayMillis: Long = 0,
) : AiClient {
    /** Requests received, oldest first. */
    val requests: List<AiRequest> get() = mutableRequests.toList()

    private val mutableRequests = mutableListOf<AiRequest>()

    override suspend fun send(
        request: AiRequest,
        apiKey: String,
    ): AiResult {
        synchronized(mutableRequests) { mutableRequests += request }
        if (delayMillis > 0) delay(delayMillis)
        FAILURE_KEYS[apiKey]?.let { return AiResult.Failure(it) }
        val text = if (apiKey == ERROR_INVALID_JSON) INVALID_JSON_TEXT else content(request)
        return AiResult.Success(
            AiResponse(
                text = text,
                model = MODEL,
                effort = EFFORT,
                inputTokens = (request.instructions.length + request.input.length) / CHARS_PER_TOKEN + 1L,
                outputTokens = text.length / CHARS_PER_TOKEN + 1L,
                durationMillis = delayMillis,
            ),
        )
    }

    companion object {
        const val MODEL = "fake"
        const val EFFORT = "none"

        /** Key that makes the fake answer with text that is not JSON (doc-12 I9). */
        const val ERROR_INVALID_JSON = "fake-invalid-json"

        /** Keys that make the fake fail with the error, for tests and the emulator. */
        val FAILURE_KEYS: Map<String, AiError> =
            mapOf(
                "fake-401" to AiError.KEY_REJECTED,
                "fake-offline" to AiError.NO_NETWORK,
                "fake-timeout" to AiError.TIMEOUT,
                "fake-429" to AiError.RATE_LIMITED,
                "fake-500" to AiError.SERVICE_ERROR,
                "fake-cut-off" to AiError.INVALID_RESPONSE,
            )

        const val INVALID_JSON_TEXT = "Hier ist deine Geschichte: Ana entra en un café."

        private const val CHARS_PER_TOKEN = 4

        /** Fixed, valid sample content per kind in the format of doc-12 I6. */
        fun sampleContent(request: AiRequest): String =
            when (request.kind) {
                AiRequestKind.GAP_SENTENCES -> SAMPLE_GAP_SENTENCES
                AiRequestKind.STORY -> SAMPLE_STORY
                AiRequestKind.CONNECTION_TEST -> SAMPLE_CONNECTION_TEST
            }

        const val SAMPLE_CONNECTION_TEST = "listo"

        val SAMPLE_GAP_SENTENCES =
            """
            {
              "formatVersion": 1,
              "items": [
                {
                  "target": { "kind": "entry", "id": "es-casa" },
                  "sentences": [
                    {
                      "text": "Mi [[casa]] es pequeña.",
                      "translation": "Mein Haus ist klein.",
                      "otherForms": [],
                      "units": ["es.satz.aussage"]
                    },
                    {
                      "text": "La [[casa]] tiene un jardín.",
                      "translation": "Das Haus hat einen Garten.",
                      "otherForms": [],
                      "units": ["es.satz.aussage", "es.nomen.genus-artikel"]
                    }
                  ]
                }
              ]
            }
            """.trimIndent()

        val SAMPLE_STORY =
            """
            {
              "formatVersion": 1,
              "title": "Im Café",
              "sentences": [
                { "text": "Ana entra en un café.", "translation": "Ana geht in ein Café." },
                { "text": "El café es pequeño.", "translation": "Das Café ist klein." },
                { "text": "Ana habla con el camarero.", "translation": "Ana spricht mit dem Kellner." },
                { "text": "El camarero es simpático.", "translation": "Der Kellner ist nett." }
              ],
              "units": ["es.satz.aussage", "es.nomen.genus-artikel", "es.praes.ar", "es.verb.ser"],
              "names": ["Ana"],
              "glossary": [
                { "form": "camarero", "lemma": "camarero", "meaning": "der Kellner" }
              ],
              "questions": [
                {
                  "question": "Wo ist Ana?",
                  "options": ["im Café", "zu Hause", "im Bus", "im Park"],
                  "correct": 0
                },
                {
                  "question": "Mit wem spricht Ana?",
                  "options": ["mit dem Kellner", "mit ihrer Mutter", "mit einem Kind", "mit niemandem"],
                  "correct": 0
                }
              ]
            }
            """.trimIndent()
    }
}
