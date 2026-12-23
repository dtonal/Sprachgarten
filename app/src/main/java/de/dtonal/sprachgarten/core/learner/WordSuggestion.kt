package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.comparisonKey
import de.dtonal.sprachgarten.core.model.hasGermanArticle
import de.dtonal.sprachgarten.core.model.validCell
import de.dtonal.sprachgarten.core.model.validNounArticle
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import java.text.Normalizer

/** Part of speech of an own word; a null [partOfSpeech] is a fixed phrase (doc-3 E20). */
data class WordKind(
    val partOfSpeech: PartOfSpeech?,
) {
    /** The name in requests and answers, e.g. `noun` or `phrase`. */
    val json: String get() = partOfSpeech?.name?.lowercase() ?: PHRASE

    companion object {
        private const val PHRASE = "phrase"

        /** All names an answer may use. */
        val names: List<String> = PartOfSpeech.entries.map { it.name.lowercase() } + PHRASE

        fun of(json: String): WordKind? =
            when (json) {
                PHRASE -> WordKind(null)
                else -> PartOfSpeech.entries.find { it.name.lowercase() == json }?.let(::WordKind)
            }
    }
}

/**
 * What the input aid sends after the confirmation of the preview (doc-3 E20): the Spanish lemma and,
 * if the user leaves them in, the part of speech and one German meaning. Nothing else.
 */
data class WordSuggestionQuery(
    val lemma: String,
    val kind: WordKind? = null,
    val meaning: String? = null,
) {
    init {
        require(lemma.isNotBlank()) { "The lemma is required." }
        require(meaning == null || meaning.isNotBlank()) { "Leave out a blank meaning." }
    }
}

/** One suggested field of an own word; the user takes over each one on its own (doc-3 E20). */
sealed interface WordSuggestionItem {
    data class Kind(
        val kind: WordKind,
    ) : WordSuggestionItem

    /** Gender and Spanish article of a noun. */
    data class Article(
        val gender: Gender,
        val article: String,
    ) : WordSuggestionItem

    data class MainMeaning(
        val meaning: String,
    ) : WordSuggestionItem

    data class FurtherMeaning(
        val meaning: String,
    ) : WordSuggestionItem

    data class Form(
        val cell: FormCell,
    ) : WordSuggestionItem

    /** A sentence that passed the check of doc-4 R2, with the units it needs. */
    data class Example(
        val sentence: ExampleSentence,
    ) : WordSuggestionItem
}

/**
 * Result of the check of an answer.
 *
 * @property items the suggestions that passed, in the order of the form
 * @property delivered fields the answer suggested
 * @property rejections one reason per suggested field that did not pass
 */
data class WordSuggestionCheck(
    val items: List<WordSuggestionItem>,
    val delivered: Int,
    val rejections: List<AiRejectReason>,
    val singleMeaning: Boolean,
)

/**
 * Checks an answer of the input aid for own words (doc-3 E20, SG-86) without the network: schema,
 * language of the fields, cells per part of speech, required fields of nouns and every sentence after
 * doc-4 R2 against the bundled lexicon. A field that fails is dropped alone; nothing is stored here.
 *
 * @param examples the check of sentences, built with the bundled lexicon and all its entries as
 *   known; null if no lexicon is at hand, then no sentence can be checked and none is offered
 */
class WordSuggestionChecker internal constructor(
    private val examples: PersonalExampleCheck?,
    private val formatVersion: Int = AiContentRules.DEFAULT.aiFormatVersion,
) {
    constructor(
        index: FormIndex?,
        catalog: List<GrammarUnit>,
        formatVersion: Int = AiContentRules.DEFAULT.aiFormatVersion,
    ) : this(index?.let { PersonalExampleCheck(it, catalog, it.entries.keys) }, formatVersion)

    /** Null if the answer as a whole does not fit the schema. */
    fun check(
        query: WordSuggestionQuery,
        json: String,
    ): WordSuggestionCheck? {
        val answer = parse(json) ?: return null
        val items = mutableListOf<WordSuggestionItem>()
        val rejections = mutableListOf<AiRejectReason>()
        var delivered = 1 + answer.meanings.size + answer.forms.size + answer.examples.size
        val lemma = query.lemma

        // The part of speech of the request is confirmed already; a different one does not fit.
        val kind = query.kind ?: answer.kind
        when {
            query.kind == null -> items += WordSuggestionItem.Kind(answer.kind)
            answer.kind != query.kind -> rejections += AiRejectReason.FIELD_MISMATCH
        }
        val pos = kind.partOfSpeech

        if (answer.gender != null || answer.article != null) {
            delivered++
            val gender = answer.gender
            val article = answer.article?.comparisonKey()
            when {
                pos != PartOfSpeech.NOUN || gender == null || article == null -> {
                    rejections += AiRejectReason.FIELD_MISMATCH
                }

                !validNounArticle(lemma, gender, article) -> {
                    rejections += AiRejectReason.FIELD_MISMATCH
                }

                else -> {
                    items += WordSuggestionItem.Article(gender, article)
                }
            }
        }

        val seenMeanings = listOfNotNull(query.meaning).mapTo(mutableSetOf()) { it.comparisonKey() }
        var mainOffered = query.meaning != null
        answer.meanings.forEach { raw ->
            val meaning = raw.cleaned()
            when {
                meaning.isEmpty() -> {
                    rejections += AiRejectReason.SCHEMA
                }

                !isGerman(meaning) || meaning.comparisonKey() == lemma.comparisonKey() -> {
                    rejections += AiRejectReason.WRONG_LANGUAGE
                }

                pos == PartOfSpeech.NOUN && !hasGermanArticle(meaning) -> {
                    rejections += AiRejectReason.FIELD_MISMATCH
                }

                !seenMeanings.add(meaning.comparisonKey()) -> {
                    rejections += AiRejectReason.DUPLICATE
                }

                !mainOffered -> {
                    mainOffered = true
                    items += WordSuggestionItem.MainMeaning(meaning)
                }

                else -> {
                    items += WordSuggestionItem.FurtherMeaning(meaning)
                }
            }
        }

        val cells = mutableSetOf<String>()
        answer.forms.forEach { (rawCell, rawForm) ->
            val cell = rawCell.comparisonKey()
            val form = rawForm.cleaned()
            when {
                form.isEmpty() -> rejections += AiRejectReason.SCHEMA
                !validCell(cell, pos) -> rejections += AiRejectReason.FIELD_MISMATCH
                !isSpanish(form) -> rejections += AiRejectReason.WRONG_LANGUAGE
                !cells.add(cell) -> rejections += AiRejectReason.DUPLICATE
                else -> items += WordSuggestionItem.Form(FormCell(cell, form, emptySet()))
            }
        }

        val sentences = mutableSetOf<String>()
        answer.examples.forEach { (text, rawTranslation) ->
            val translation = rawTranslation.cleaned()
            val sentence =
                try {
                    ExampleSentence(text.cleaned(), translation)
                } catch (_: IllegalArgumentException) {
                    null
                }
            val result =
                when {
                    sentence == null || translation.isEmpty() -> {
                        Unusable(AiRejectReason.SCHEMA)
                    }

                    !isSpanish(sentence.plainText) || !isGerman(translation) ||
                        translation.comparisonKey() == sentence.plainText.comparisonKey() -> {
                        Unusable(AiRejectReason.WRONG_LANGUAGE)
                    }

                    examples == null -> {
                        Unusable(AiRejectReason.UNKNOWN_WORD)
                    }

                    else -> {
                        examples.check(lemma, sentence)
                    }
                }
            if (result is Unusable) {
                rejections += result.reason
                return@forEach
            }
            val checked = (result as Checked).sentence
            if (sentences.add(checked.plainText.comparisonKey())) {
                items += WordSuggestionItem.Example(checked)
            } else {
                rejections += AiRejectReason.DUPLICATE
            }
        }
        return WordSuggestionCheck(items, delivered, rejections, answer.meanings.size == 1)
    }

    private data class Answer(
        val kind: WordKind,
        val gender: Gender?,
        val article: String?,
        val meanings: List<String>,
        val forms: List<Pair<String, String>>,
        val examples: List<Pair<String, String>>,
    )

    private fun parse(json: String): Answer? {
        val root =
            try {
                Json.parseToJsonElement(json) as? JsonObject
            } catch (_: SerializationException) {
                null
            } ?: return null
        val version = (root["formatVersion"] as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull
        if (version != formatVersion) return null
        val kind = root.text("partOfSpeech")?.let(WordKind::of) ?: return null
        if (!root.isTextOrNull("gender") || !root.isTextOrNull("article")) return null
        val gender =
            when (root.text("gender")) {
                null -> null
                "masculine" -> Gender.MASCULINE
                "feminine" -> Gender.FEMININE
                else -> return null
            }
        val article = root.text("article")
        val meanings =
            (root["meanings"] as? JsonArray)?.map {
                (it as? JsonPrimitive)?.takeIf { value -> value.isString }?.content ?: return null
            } ?: return null
        val forms = root.pairs("forms", "cell", "form") ?: return null
        val examples = root.pairs("examples", "text", "translation") ?: return null
        return Answer(kind, gender, article, meanings, forms, examples)
    }

    private fun JsonObject.text(name: String): String? = (get(name) as? JsonPrimitive)?.takeIf { it.isString }?.content

    /** Whether the field is there and holds a text or null. */
    private fun JsonObject.isTextOrNull(name: String): Boolean =
        when (val value = get(name)) {
            JsonNull -> true
            is JsonPrimitive -> value.isString
            else -> false
        }

    private fun JsonObject.pairs(
        name: String,
        first: String,
        second: String,
    ): List<Pair<String, String>>? =
        (get(name) as? JsonArray)?.map { element ->
            val item = element as? JsonObject ?: return null
            (item.text(first) ?: return null) to (item.text(second) ?: return null)
        }

    private companion object {
        private val spaces = Regex("[\\s\\p{Z}]+")

        /** Letters that Spanish does not use, e.g. *ä* or *ß*. */
        private val nonSpanishLetter = Regex("[\\p{L}&&[^a-zA-ZñÑáéíóúüÁÉÍÓÚÜ]]")

        /** Characters only Spanish uses. */
        private val spanishOnly = Regex("[ñÑ¿¡]")

        fun String.cleaned(): String = Normalizer.normalize(trim().replace(spaces, " "), Normalizer.Form.NFC)

        fun isSpanish(text: String) = !nonSpanishLetter.containsMatchIn(text)

        fun isGerman(text: String) = !spanishOnly.containsMatchIn(text)
    }
}
