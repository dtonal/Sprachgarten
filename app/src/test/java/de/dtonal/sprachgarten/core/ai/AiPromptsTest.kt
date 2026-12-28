package de.dtonal.sprachgarten.core.ai

import de.dtonal.sprachgarten.core.learner.ReadingPlaceholders
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The working instructions and the schema of gap sentences as assets (doc-12 I5, I6). */
class AiPromptsTest {
    private val assets = AiAssets { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() }
    private val prompts = AiPrompts(assets)

    private val input =
        GapSentenceInput(
            languageTag = "es-ES",
            sentencesPerTarget = 2,
            targets =
                listOf(
                    GapTargetInput.Entry(
                        id = "es-000110",
                        lemma = "casa",
                        partOfSpeech = "noun",
                        genders = listOf("f"),
                        meaning = "das Haus",
                        existingSentences = listOf("Mi casa es pequeña."),
                    ),
                    GapTargetInput.Unit(
                        id = "es.verb.ser-estar-adj",
                        name = "ser oder estar beim Adjektiv",
                        rule = null,
                        contrast = true,
                        forms = listOf(WordForms("ser", listOf("es", "soy")), WordForms("estar", listOf("está"))),
                    ),
                ),
            knownWords = listOf("casa", "ser", "estar", "pequeño"),
            unlockedUnits =
                listOf(
                    UnlockedUnitInput("es.verb.ser", "ser"),
                    UnlockedUnitInput(
                        "es.adj.kongruenz",
                        "Adjektive angleichen",
                        "Das Adjektiv richtet sich nach dem Nomen.",
                    ),
                ),
        )

    @Test
    fun `the request has the instructions with the notes of the language and the schema`() {
        val request = prompts.gapSentences(input)

        assertEquals(AiRequestKind.GAP_SENTENCES, request.kind)
        assertTrue(request.instructions.startsWith("You write short example sentences"))
        assertTrue(request.instructions.contains("Language notes for Spanish"))
        assertEquals(
            File("src/main/assets/ai/v${AiPrompts.PROMPT_VERSION}/gap-sentences.schema.json").readText(),
            request.jsonSchema,
        )
    }

    @Test
    fun `a language without notes gets only the instructions`() {
        val request = prompts.gapSentences(input.copy(languageTag = "sv-SE"))

        assertFalse(request.instructions.contains("Language notes"))
    }

    @Test
    fun `the input has only the data of doc-12 I5`() {
        val json = Json.parseToJsonElement(prompts.gapSentences(input).input).jsonObject

        assertEquals(setOf("language", "sentencesPerTarget", "targets", "knownWords", "unlockedUnits"), json.keys)
        val (entry, unit) = json.getValue("targets").jsonArray.map { it.jsonObject }
        assertEquals(
            setOf("kind", "id", "lemma", "partOfSpeech", "genders", "meaning", "existingSentences"),
            entry.keys,
        )
        assertEquals(
            "Mi casa es pequeña.",
            entry
                .getValue("existingSentences")
                .jsonArray
                .single()
                .jsonPrimitive.content,
        )
        assertEquals(setOf("kind", "id", "name", "contrast", "forms", "existingSentences"), unit.keys)
        val units = json.getValue("unlockedUnits").jsonArray.map { it.jsonObject }
        assertNull(units[0]["rule"])
        assertEquals("Das Adjektiv richtet sich nach dem Nomen.", units[1].getValue("rule").jsonPrimitive.content)
    }

    @Test
    fun `the schema follows the rules of structured outputs and has names`() {
        val schema = Json.parseToJsonElement(prompts.gapSentences(input).jsonSchema!!).jsonObject
        val sentence =
            schema
                .path("properties", "items", "items", "properties", "sentences", "items")
        val properties = sentence.getValue("properties").jsonObject

        assertTrue("names" in properties)
        // Every property is required so no value gets lost; names and otherForms may be empty.
        assertEquals(
            properties.keys,
            sentence
                .getValue("required")
                .jsonArray
                .map { it.jsonPrimitive.content }
                .toSet(),
        )
        assertNoOpenObjects(schema)
    }

    @Test
    fun `the instructions name every field of the schema`() {
        val instructions = prompts.gapSentences(input).instructions
        listOf("contrastForm", "otherForms", "translation", "units", "names", "formatVersion").forEach {
            assertTrue(it, instructions.contains("\"$it\""))
        }
    }

    private val storyInput =
        StoryInput(
            languageTag = "es-ES",
            sentences = 4..6,
            questions = 2..3,
            minTargetWords = 3,
            maxUnknownWords = 3,
            targetWords =
                listOf(
                    GapTargetInput.Entry("es-000110", "casa", "noun", listOf("f"), "das Haus", listOf("ignoriert")),
                ),
            knownWords = listOf("casa", "ser"),
            unlockedUnits = listOf(UnlockedUnitInput("es.verb.ser", "ser")),
            recentTitles = listOf("Im Café"),
        )

    @Test
    fun `the story request has its instructions with the notes of the language and its schema`() {
        val request = prompts.story(storyInput)

        assertEquals(AiRequestKind.STORY, request.kind)
        assertTrue(request.instructions.startsWith("You write a short story"))
        assertTrue(request.instructions.contains("Language notes for Spanish"))
        assertEquals(
            File("src/main/assets/ai/v${AiPrompts.PROMPT_VERSION}/story.schema.json").readText(),
            request.jsonSchema,
        )
    }

    @Test
    fun `the story input has only the data of doc-12 I5`() {
        val json = Json.parseToJsonElement(prompts.story(storyInput).input).jsonObject

        assertEquals(
            setOf(
                "language",
                "minSentences",
                "maxSentences",
                "minQuestions",
                "maxQuestions",
                "minTargetWords",
                "maxUnknownWords",
                "targetWords",
                "knownWords",
                "unlockedUnits",
                "recentTitles",
            ),
            json.keys,
        )
        assertEquals(
            4,
            json
                .getValue("minSentences")
                .jsonPrimitive.content
                .toInt(),
        )
        assertEquals(
            6,
            json
                .getValue("maxSentences")
                .jsonPrimitive.content
                .toInt(),
        )
        val target =
            json
                .getValue("targetWords")
                .jsonArray
                .single()
                .jsonObject
        // Sentences of the target are for gap sentences only.
        assertEquals(setOf("id", "lemma", "partOfSpeech", "genders", "meaning"), target.keys)
        assertEquals(
            "Im Café",
            json
                .getValue("recentTitles")
                .jsonArray
                .single()
                .jsonPrimitive.content,
        )
    }

    @Test
    fun `the story schema follows the rules of structured outputs`() {
        val schema = Json.parseToJsonElement(prompts.story(storyInput).jsonSchema!!).jsonObject
        val required =
            schema
                .getValue("required")
                .jsonArray
                .map { it.jsonPrimitive.content }
                .toSet()

        assertEquals(schema.getValue("properties").jsonObject.keys, required)
        assertNoOpenObjects(schema)
    }

    @Test
    fun `the story instructions name every field of the schema`() {
        val instructions = prompts.story(storyInput).instructions
        listOf("title", "sentences", "translation", "units", "names", "glossary", "questions", "options", "correct")
            .forEach { assertTrue(it, instructions.contains("\"$it\"")) }
    }

    private fun JsonObject.path(vararg keys: String): JsonObject =
        keys.fold(this) { node, key -> node.getValue(key).jsonObject }

    /** Structured outputs need `additionalProperties: false` on every object. */
    private fun assertNoOpenObjects(node: JsonObject) {
        if ((node["type"] as? JsonPrimitive)?.content == "object") {
            assertEquals(false, node["additionalProperties"]?.jsonPrimitive?.content?.toBoolean())
        }
        node.values.forEach { child ->
            when (child) {
                is JsonObject -> assertNoOpenObjects(child)
                is JsonArray -> child.filterIsInstance<JsonObject>().forEach(::assertNoOpenObjects)
                else -> Unit
            }
        }
    }

    @Test
    fun `the input aid for own words sends only lemma, part of speech and meaning`() {
        val request = prompts.wordSuggestion(WordSuggestionInput("es-ES", "mesa", "noun", "der Tisch"))
        val bare = prompts.wordSuggestion(WordSuggestionInput("es-ES", "mesa", null, null))

        assertEquals(AiRequestKind.WORD_SUGGESTION, request.kind)
        assertEquals(
            mapOf("language" to "es-ES", "lemma" to "mesa", "partOfSpeech" to "noun", "meaning" to "der Tisch"),
            Json.parseToJsonElement(request.input).jsonObject.mapValues { it.value.jsonPrimitive.content },
        )
        assertEquals(setOf("language", "lemma"), Json.parseToJsonElement(bare.input).jsonObject.keys)
        assertTrue(request.instructions.contains("Language notes for Spanish"))
        val schema = Json.parseToJsonElement(request.jsonSchema!!).jsonObject
        assertEquals(
            setOf("formatVersion", "partOfSpeech", "gender", "article", "senses", "forms"),
            schema
                .getValue("required")
                .jsonArray
                .map { it.jsonPrimitive.content }
                .toSet(),
        )
    }

    private val readingInput =
        TextReadingInput(
            languageTag = "es-ES",
            maxSentences = 40,
            maxNotesPerSentence = 2,
            maxNoteChars = 200,
            maxGlossaryWords = 30,
            maxOutputTokens = 8_000,
            unlockedUnits = listOf(UnlockedUnitInput("es.verb.ser", "ser")),
        )

    @Test
    fun `the reading text sends the image or the text with the limits and units of doc-15 T2_1`() {
        val image = AiImage(byteArrayOf(1, 2, 3))
        val fromImage = prompts.textReading(readingInput, TextReadingContent.Image(image))
        val fromText = prompts.textReading(readingInput, TextReadingContent.Text("Hola, [E-Mail]."))

        assertEquals(AiRequestKind.TEXT_READING, fromImage.kind)
        assertEquals(image, fromImage.image)
        assertNull(fromText.image)
        assertEquals(8_000, fromImage.maxOutputTokens)
        val limits = setOf("maxSentences", "maxNotesPerSentence", "maxNoteChars", "maxGlossaryWords")
        val imageInput = Json.parseToJsonElement(fromImage.input).jsonObject
        assertEquals(setOf("language", "source", "unlockedUnits") + limits, imageInput.keys)
        assertEquals("image", imageInput.getValue("source").jsonPrimitive.content)
        assertEquals("40", imageInput.getValue("maxSentences").jsonPrimitive.content)
        val textInput = Json.parseToJsonElement(fromText.input).jsonObject
        assertEquals(imageInput.keys + "text", textInput.keys)
        assertEquals("text", textInput.getValue("source").jsonPrimitive.content)
        assertEquals("Hola, [E-Mail].", textInput.getValue("text").jsonPrimitive.content)
        // No known words, unlike the other kinds: the app matches the words itself (T2.1).
        assertFalse(fromText.input.contains("knownWords"))
        assertEquals(
            File("src/main/assets/ai/v${AiPrompts.PROMPT_VERSION}/text-reading.schema.json").readText(),
            fromImage.jsonSchema,
        )
        assertTrue(fromImage.instructions.contains("Language notes for Spanish"))
    }

    @Test
    fun `the reading schema follows the rules of structured outputs`() {
        val schema =
            Json
                .parseToJsonElement(
                    prompts.textReading(readingInput, TextReadingContent.Text("Hola.")).jsonSchema!!,
                ).jsonObject
        val sentence = schema.path("properties", "paragraphs", "items", "properties", "sentences", "items")
        val glossaryWord = schema.path("properties", "glossary", "items")

        listOf(schema, sentence, glossaryWord).forEach { node ->
            assertEquals(
                node.getValue("properties").jsonObject.keys,
                node
                    .getValue("required")
                    .jsonArray
                    .map { it.jsonPrimitive.content }
                    .toSet(),
            )
        }
        assertNoOpenObjects(schema)
    }

    @Test
    fun `the reading instructions name every field and demand the placeholders of doc-15 T6_2`() {
        val instructions = prompts.textReading(readingInput, TextReadingContent.Text("Hola.")).instructions
        listOf(
            "formatVersion",
            "status",
            "title",
            "truncated",
            "paragraphs",
            "sentences",
            "translation",
            "notes",
            "phrase",
            "explanation",
            "glossary",
            "form",
            "lemma",
            "alternatives",
            "nothing_found",
            "unsuitable",
        ).forEach { assertTrue(it, instructions.contains("\"$it\"")) }
        ReadingPlaceholders.ALL.forEach { assertTrue(it, instructions.contains("\"$it\"")) }
    }
}
