package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Builders for answers to reading texts in the format of doc-15 T2.3. */
internal object ReadingAnswers {
    fun note(
        phrase: String,
        explanation: String = "Erklärung",
    ): JsonObject =
        buildJsonObject {
            put("phrase", phrase)
            put("explanation", explanation)
        }

    fun sentence(
        text: String,
        translation: String = "Übersetzung",
        notes: List<JsonElement> = emptyList(),
    ): JsonObject =
        buildJsonObject {
            put("text", text)
            put("translation", translation)
            put("notes", JsonArray(notes))
        }

    fun paragraph(vararg sentences: JsonElement): JsonObject =
        buildJsonObject {
            put("sentences", JsonArray(sentences.toList()))
        }

    fun glossaryWord(
        form: String,
        lemma: String = form,
        pos: String = "noun",
        gender: String? = "m",
        meaning: String = "die Bedeutung",
        alternatives: List<String> = emptyList(),
    ): JsonObject =
        buildJsonObject {
            put("form", form)
            put("lemma", lemma)
            put("pos", pos)
            put("gender", gender?.let(::JsonPrimitive) ?: JsonNull)
            put("meaning", meaning)
            put("alternatives", JsonArray(alternatives.map(::JsonPrimitive)))
        }

    fun answer(
        paragraphs: List<JsonElement>,
        glossary: List<JsonElement> = emptyList(),
        title: String = "Speisekarte",
        truncated: Boolean = false,
        status: String = "ok",
        formatVersion: Int = 1,
    ): String =
        buildJsonObject {
            put("formatVersion", formatVersion)
            put("status", status)
            put("title", title)
            put("truncated", truncated)
            put("paragraphs", JsonArray(paragraphs))
            put("glossary", JsonArray(glossary))
        }.toString()

    val checker = ReadingTextChecker(SpanishLanguageModule)

    /** The checked text of [json]; fails if the answer is not accepted. */
    fun text(json: String): CheckedReadingText = checker.check(json).text ?: error("Answer not accepted: $json")
}
