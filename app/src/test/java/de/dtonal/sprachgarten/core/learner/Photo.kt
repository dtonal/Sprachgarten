package de.dtonal.sprachgarten.core.learner

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Answers to a photo in the format of doc-13 P2.3, for the tests of SG-93. */
internal object Photo {
    fun photoWord(
        lemma: String,
        pos: String = "noun",
        gender: String? = null,
        meaning: String = "Bedeutung",
        form: String = "",
        alternatives: List<String> = emptyList(),
        source: String = if (form.isEmpty()) "image" else "text",
    ): JsonObject =
        buildJsonObject {
            put("form", form)
            put("lemma", lemma)
            put("pos", pos)
            put("gender", gender?.let(::JsonPrimitive) ?: JsonNull)
            put("meaning", meaning)
            put("alternatives", strings(alternatives))
            put("source", source)
        }

    fun text(
        text: String,
        translation: String = "Übersetzung",
    ): JsonObject =
        buildJsonObject {
            put("text", text)
            put("translation", translation)
        }

    fun sentence(
        target: String,
        text: String,
        units: List<String> = listOf(AiEs.BASE),
        otherForms: List<String> = emptyList(),
        fromPhoto: Boolean = false,
    ): JsonObject =
        buildJsonObject {
            put("target", target)
            put("text", text)
            put("translation", "Übersetzung")
            put("otherForms", strings(otherForms))
            put("units", strings(units))
            put("names", strings(emptyList()))
            put("fromPhoto", fromPhoto)
        }

    fun answer(
        words: List<JsonObject>,
        texts: List<JsonObject> = emptyList(),
        sentences: List<JsonObject> = emptyList(),
        status: String = "ok",
        scene: String = "Ein Markt",
        formatVersion: Int = 1,
    ): String =
        buildJsonObject {
            put("formatVersion", formatVersion)
            put("status", status)
            put("scene", scene)
            put("words", JsonArray(words))
            put("texts", JsonArray(texts))
            put("sentences", JsonArray(sentences))
        }.toString()

    fun checker(
        index: FormIndex = AiEs.index,
        learner: AiLearnerState = AiEs.learner,
        preferredOwnWords: Set<String> = emptySet(),
    ) = PhotoLessonChecker(index, AiEs.catalog, learner, preferredOwnWords)

    /** The lesson of an answer that must be accepted. */
    fun lesson(
        json: String,
        checker: PhotoLessonChecker = checker(),
    ): CheckedPhotoLesson {
        val result = checker.check(json)
        return requireNotNull(result.lesson) { "Not accepted: $result" }
    }

    private fun strings(values: List<String>) = JsonArray(values.map(::JsonPrimitive))
}
