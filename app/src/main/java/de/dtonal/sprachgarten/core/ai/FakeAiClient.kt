package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/**
 * Fake behind [AiClient] for unit tests, the emulator and the debug build (doc-3 E16): never
 * calls a service, so no real key is needed or used.
 *
 * Without further setup it answers each kind with valid sample content in the format of doc-12 I6.
 * Gap sentences and stories come from the request (see [echoGapSentences], [echoStory]), so the
 * debug build fills the sentence pool and shows stories in the emulator. A photo lesson gets the
 * fixed [SAMPLE_PHOTO_LESSON], whatever the image shows. The error cases come from the key, so they
 * can be tried in the emulator through the settings: a key from [FAILURE_KEYS] (e.g. `fake-401`)
 * fails with that error, any other key succeeds. [ERROR_INVALID_JSON] answers with text that is not
 * JSON. For a photo lesson, [PHOTO_STATUS_KEYS] answer with `nothing_found` or `unsuitable`
 * (doc-13 P8); other kinds answer normally with them.
 *
 * @param content answer text per request; tests pass their own to script answers
 * @param delayMillis simulated duration of a request, e.g. to see the waiting state
 */
class FakeAiClient(
    private val content: (AiRequest) -> String = ::sampleContent,
    private val delayMillis: Long = 0,
) : AiClient {
    override val provider = AiProvider.FAKE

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
        val photoStatus = PHOTO_STATUS_KEYS[apiKey]?.takeIf { request.kind == AiRequestKind.PHOTO_LESSON }
        val text =
            when {
                apiKey == ERROR_INVALID_JSON -> INVALID_JSON_TEXT
                photoStatus != null -> photoStatusAnswer(photoStatus)
                else -> content(request)
            }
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

        /** Keys that make the fake answer a photo with this status (doc-13 P2.2), by key. */
        val PHOTO_STATUS_KEYS: Map<String, String> =
            mapOf(
                "fake-photo-nothing" to "nothing_found",
                "fake-photo-unsuitable" to "unsuitable",
            )

        /** An answer to a photo with [status] and nothing else, as the schema wants it. */
        fun photoStatusAnswer(status: String): String =
            """{"formatVersion":1,"status":"$status","scene":"","words":[],"texts":[],"sentences":[]}"""

        private const val CHARS_PER_TOKEN = 4

        /** Fixed, valid sample content per kind in the format of doc-12 I6. */
        fun sampleContent(request: AiRequest): String =
            when (request.kind) {
                AiRequestKind.GAP_SENTENCES -> echoGapSentences(request.input) ?: SAMPLE_GAP_SENTENCES
                AiRequestKind.STORY -> echoStory(request.input) ?: SAMPLE_STORY
                AiRequestKind.CONNECTION_TEST -> SAMPLE_CONNECTION_TEST
                AiRequestKind.WORD_SUGGESTION -> echoWordSuggestion(request.input) ?: SAMPLE_WORD_SUGGESTION
                AiRequestKind.PHOTO_LESSON -> SAMPLE_PHOTO_LESSON
            }

        const val SAMPLE_CONNECTION_TEST = "listo"

        /**
         * Suggestions for an own word built from the request input of `AiPrompts.wordSuggestion`:
         * the part of speech of the request (else noun), gender and article from the last letter, two
         * meanings (one if the request has a meaning), one form and two sentences. The first sentence, *Hablo en [[casa]].*, uses only
         * words of the test lexicon; the second has an unknown word, so the check drops it. Not good
         * Spanish, but it shows every kind of field in the emulator. Null if the input is no such
         * request.
         */
        fun echoWordSuggestion(input: String): String? {
            val root = runCatching { Json.parseToJsonElement(input).jsonObject }.getOrNull() ?: return null
            val lemma = (root["lemma"] as? JsonPrimitive)?.content ?: return null
            val meaning = (root["meaning"] as? JsonPrimitive)?.content
            val kind = (root["partOfSpeech"] as? JsonPrimitive)?.content ?: "noun"
            val noun = kind == "noun"
            val feminine = lemma.endsWith("a")
            val forms =
                when (kind) {
                    "noun" -> listOf("pl" to "${lemma}s")
                    "verb" -> listOf("pres.1sg" to "${lemma.dropLast(2)}o")
                    "adjective" -> listOf("m.pl" to "${lemma}s")
                    else -> emptyList()
                }
            return buildJsonObject {
                put("formatVersion", 1)
                put("partOfSpeech", kind)
                if (noun) put("gender", if (feminine) "feminine" else "masculine") else put("gender", JsonNull)
                if (noun) put("article", if (feminine) "la" else "el") else put("article", JsonNull)
                put(
                    "meanings",
                    buildJsonArray {
                        // The meaning of the request is the user's; it is not repeated.
                        // Single reading for exercising quick entry in the debug build.
                        if (lemma == "tetera" && noun && meaning == null) {
                            add(JsonPrimitive("die Teekanne"))
                        } else {
                            if (meaning == null) add(JsonPrimitive(if (noun) "das Beispiel" else "Beispiel"))
                            add(JsonPrimitive(if (noun) "die Probe" else "Probe"))
                        }
                    },
                )
                put(
                    "forms",
                    buildJsonArray {
                        forms.forEach { (cell, form) ->
                            add(
                                buildJsonObject {
                                    put("cell", cell)
                                    put("form", form)
                                },
                            )
                        }
                    },
                )
                put(
                    "examples",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("text", "Hablo en [[$lemma]].")
                                put("translation", "Ich spreche darüber.")
                            },
                        )
                        add(
                            buildJsonObject {
                                put("text", "Mi [[$lemma]] es nuevo.")
                                put("translation", "Das ist neu.")
                            },
                        )
                    },
                )
            }.toString()
        }

        /** Answer for a word suggestion request without readable input. */
        const val SAMPLE_WORD_SUGGESTION =
            """{"formatVersion":1,"partOfSpeech":"noun","gender":"feminine","article":"la",""" +
                """"meanings":["das Haus"],"forms":[{"cell":"pl","form":"casas"}],""" +
                """"examples":[{"text":"Hablo en [[casa]].","translation":"Ich spreche darüber."}]}"""

        /**
         * Gap sentences built from the request input of `AiPrompts`: for every entry target with an
         * existing sentence one new sentence, that sentence with a known word put in front, e.g.
         * *Sol, la [[casa]] es pequeña.* Not good Spanish, but every word is known, so the checks of
         * doc-12 I7 can accept it. Null if the input is not such a request.
         */
        fun echoGapSentences(input: String): String? {
            val root = runCatching { Json.parseToJsonElement(input).jsonObject }.getOrNull() ?: return null
            val targets = (root["targets"] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: return null
            val words = (root["knownWords"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.content }.orEmpty()
            val unit =
                (root["unlockedUnits"] as? JsonArray)
                    ?.firstNotNullOfOrNull { ((it as? JsonObject)?.get("id") as? JsonPrimitive)?.content }
                    ?: return null
            val items =
                targets.mapNotNull { target ->
                    val kind = (target["kind"] as? JsonPrimitive)?.content
                    val lemma = (target["lemma"] as? JsonPrimitive)?.content
                    val existing = (target["existingSentences"] as? JsonArray)?.firstOrNull() as? JsonPrimitive
                    val word = words.firstOrNull { it != lemma && ' ' !in it }
                    if (kind != "entry" || existing == null || word == null) return@mapNotNull null
                    val sentence = existing.content.replaceFirstChar { it.lowercase() }
                    buildJsonObject {
                        put(
                            "target",
                            buildJsonObject {
                                put("kind", "entry")
                                put("id", target.getValue("id"))
                            },
                        )
                        put(
                            "sentences",
                            buildJsonArray {
                                add(
                                    buildJsonObject {
                                        put("text", "${word.replaceFirstChar { it.uppercase() }}, $sentence")
                                        put("translation", "Beispielsatz des Fakes")
                                        put("otherForms", JsonArray(emptyList()))
                                        put("contrastForm", JsonNull)
                                        put("units", buildJsonArray { add(JsonPrimitive(unit)) })
                                        put("names", JsonArray(emptyList()))
                                    },
                                )
                            },
                        )
                    }
                }
            if (items.isEmpty()) return null
            return buildJsonObject {
                put("formatVersion", 1)
                put("items", JsonArray(items))
            }.toString()
        }

        /**
         * A story built from the request input of `AiPrompts.story`: the fewest sentences allowed, each
         * of three words, from the target words first and then the known words, all as lemmas, e.g.
         * *Casa ser pequeño.* Not good Spanish, but every word is known, so the checks of doc-12 I7
         * can accept it in the emulator. Null if the input is not such a request.
         */
        fun echoStory(input: String): String? {
            val root = runCatching { Json.parseToJsonElement(input).jsonObject }.getOrNull() ?: return null
            val sentences = (root["minSentences"] as? JsonPrimitive)?.content?.toIntOrNull() ?: return null
            val questions = (root["minQuestions"] as? JsonPrimitive)?.content?.toIntOrNull() ?: return null
            val targets =
                (root["targetWords"] as? JsonArray)
                    ?.mapNotNull { ((it as? JsonObject)?.get("lemma") as? JsonPrimitive)?.content }
                    .orEmpty()
            val known = (root["knownWords"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.content }.orEmpty()
            val units =
                (root["unlockedUnits"] as? JsonArray)
                    ?.mapNotNull { ((it as? JsonObject)?.get("id") as? JsonPrimitive)?.content }
                    .orEmpty()
            val words = (targets + known).filter { ' ' !in it }.distinct()
            if (words.isEmpty() || units.isEmpty()) return null
            return buildJsonObject {
                put("formatVersion", 1)
                put("title", "Geschichte des Fakes ${words.first()}")
                put(
                    "sentences",
                    buildJsonArray {
                        repeat(sentences) { i ->
                            val text =
                                List(WORDS_PER_FAKE_SENTENCE) { words[(i * WORDS_PER_FAKE_SENTENCE + it) % words.size] }
                                    .joinToString(" ")
                                    .replaceFirstChar { it.uppercase() }
                            add(
                                buildJsonObject {
                                    put("text", "$text.")
                                    put("translation", "Satz ${i + 1} des Fakes")
                                },
                            )
                        }
                    },
                )
                put("units", buildJsonArray { units.forEach { add(JsonPrimitive(it)) } })
                put("names", JsonArray(emptyList()))
                put("glossary", JsonArray(emptyList()))
                put(
                    "questions",
                    buildJsonArray {
                        repeat(questions) { i ->
                            add(
                                buildJsonObject {
                                    put("question", "Frage ${i + 1} des Fakes?")
                                    put(
                                        "options",
                                        buildJsonArray {
                                            listOf(
                                                "A",
                                                "B",
                                                "C",
                                                "D",
                                            ).forEach { add(JsonPrimitive(it)) }
                                        },
                                    )
                                    put("correct", i % FAKE_OPTIONS)
                                },
                            )
                        }
                    },
                )
            }.toString()
        }

        private const val WORDS_PER_FAKE_SENTENCE = 3
        private const val FAKE_OPTIONS = 4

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

        /**
         * A photo lesson in the format of doc-13 P2.3: a book stall in front of a café. The words come
         * from the text (`libros`, `agua`, `grande`) and from the image (`coche`, `mesa`); all but
         * `mesa` are in the test lexicon, so the emulator shows found and missing words. The sentences
         * use only units of the test lexicon.
         */
        val SAMPLE_PHOTO_LESSON =
            """
            {
              "formatVersion": 1,
              "status": "ok",
              "scene": "Bücherstand vor einem Café",
              "words": [
                {
                  "form": "libros",
                  "lemma": "libro",
                  "pos": "noun",
                  "gender": "m",
                  "meaning": "das Buch",
                  "alternatives": [],
                  "source": "text"
                },
                {
                  "form": "agua",
                  "lemma": "agua",
                  "pos": "noun",
                  "gender": "f",
                  "meaning": "das Wasser",
                  "alternatives": [],
                  "source": "text"
                },
                {
                  "form": "grande",
                  "lemma": "grande",
                  "pos": "adjective",
                  "gender": null,
                  "meaning": "groß",
                  "alternatives": [],
                  "source": "text"
                },
                {
                  "form": "",
                  "lemma": "coche",
                  "pos": "noun",
                  "gender": "m",
                  "meaning": "das Auto",
                  "alternatives": [],
                  "source": "image"
                },
                {
                  "form": "",
                  "lemma": "mesa",
                  "pos": "noun",
                  "gender": "f",
                  "meaning": "der Tisch",
                  "alternatives": [],
                  "source": "image"
                }
              ],
              "texts": [
                { "text": "Libros usados", "translation": "Gebrauchte Bücher" },
                { "text": "Café grande y agua", "translation": "Großer Kaffee und Wasser" }
              ],
              "sentences": [
                {
                  "target": "libro",
                  "text": "El [[libro]] es grande.",
                  "translation": "Das Buch ist groß.",
                  "otherForms": [],
                  "units": ["es.satz.aussage", "es.nomen.genus-artikel"],
                  "names": [],
                  "fromPhoto": false
                },
                {
                  "target": "mesa",
                  "text": "La [[mesa]] es grande.",
                  "translation": "Der Tisch ist groß.",
                  "otherForms": [],
                  "units": ["es.satz.aussage", "es.nomen.genus-artikel"],
                  "names": [],
                  "fromPhoto": false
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
