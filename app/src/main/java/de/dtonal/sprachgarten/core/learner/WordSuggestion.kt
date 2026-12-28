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
 * What the input aid sends with device consent (doc-3 E20): the German input alone or the Spanish lemma and,
 * if the user leaves them in, the part of speech and one German meaning. Nothing else.
 */
data class WordSuggestionQuery(
    val lemma: String,
    val kind: WordKind? = null,
    val meaning: String? = null,
    val fromGerman: Boolean = false,
) {
    init {
        require(!fromGerman || (kind == null && meaning == null))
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
 * One reading of the lemma (SG-105): its German main meaning, translations that mean the same and
 * sentences of this reading. Different readings are different words for the learner (doc-3 E20).
 */
data class WordSuggestionSense(
    val meaning: String,
    val synonyms: List<String> = emptyList(),
    val examples: List<WordSuggestionItem.Example> = emptyList(),
    val translation: String? = null,
    val fields: List<WordSuggestionItem> = emptyList(),
) {
    /** The fields of this reading for the form: main meaning, further meanings, sentences. */
    val items: List<WordSuggestionItem>
        get() =
            listOf(WordSuggestionItem.MainMeaning(meaning)) + synonyms.map(WordSuggestionItem::FurtherMeaning) +
                examples
}

/**
 * Result of the check of an answer.
 *
 * @property items the suggestions that passed, in the order of the form, for taking over one by one
 * @property common the fields that belong to the lemma whatever its reading: part of speech, article
 *   and forms
 * @property senses the readings that passed, the most common first; empty if no meaning passed
 * @property readings the readings the answer gave before the check; more than [senses] means a
 *   reading was dropped, so the one left is not clear
 * @property delivered fields the answer suggested
 * @property rejections one reason per suggested field that did not pass
 */
data class WordSuggestionCheck(
    val items: List<WordSuggestionItem>,
    val common: List<WordSuggestionItem>,
    val senses: List<WordSuggestionSense>,
    val readings: Int,
    val delivered: Int,
    val rejections: List<AiRejectReason>,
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
    private val formatVersion: Int = FORMAT_VERSION,
) {
    constructor(
        index: FormIndex?,
        catalog: List<GrammarUnit>,
        formatVersion: Int = FORMAT_VERSION,
    ) : this(index?.let { PersonalExampleCheck(it, catalog, it.entries.keys) }, formatVersion)

    /** Null if the answer as a whole does not fit the schema. */
    fun check(
        query: WordSuggestionQuery,
        json: String,
    ): WordSuggestionCheck? {
        if (query.fromGerman) return translations(json)
        val answer = parse(json) ?: return null
        val common = mutableListOf<WordSuggestionItem>()
        val rejections = mutableListOf<AiRejectReason>()
        var delivered = 1 + answer.forms.size
        val lemma = query.lemma

        // The part of speech of the request is confirmed already; a different one does not fit.
        val kind = query.kind ?: answer.kind
        when {
            query.kind == null -> common += WordSuggestionItem.Kind(answer.kind)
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
                    common += WordSuggestionItem.Article(gender, article)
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
                else -> common += WordSuggestionItem.Form(FormCell(cell, form, emptySet()))
            }
        }

        val queryMeaning = query.meaning?.cleaned()
        val seenMeanings = listOfNotNull(queryMeaning).mapTo(mutableSetOf()) { it.comparisonKey() }
        val sentences = mutableSetOf<String>()
        val senses = mutableListOf<WordSuggestionSense>()
        // Only one reading can be the one of the meaning of the request; a second one repeats it.
        var queryReadingFound = false

        /** The reason a German meaning does not fit, null if it does; a duplicate is not checked here. */
        fun reject(meaning: String): AiRejectReason? =
            when {
                meaning.isEmpty() -> AiRejectReason.SCHEMA
                !isGerman(meaning) || meaning.comparisonKey() == lemma.comparisonKey() -> AiRejectReason.WRONG_LANGUAGE
                pos == PartOfSpeech.NOUN && !hasGermanArticle(meaning) -> AiRejectReason.FIELD_MISMATCH
                else -> null
            }

        answer.senses.forEach { sense ->
            delivered += 1 + sense.synonyms.size + sense.examples.size
            // Translations of one reading: the first that fits is its meaning, the others mean the same.
            val fitting = mutableListOf<String>()
            (listOf(sense.meaning) + sense.synonyms).forEach { raw ->
                val meaning = raw.cleaned()
                val reason = reject(meaning)
                when {
                    reason != null -> {
                        rejections += reason
                    }

                    fitting.any { it.comparisonKey() == meaning.comparisonKey() } -> {
                        rejections +=
                            AiRejectReason.DUPLICATE
                    }

                    else -> {
                        fitting += meaning
                    }
                }
            }
            val main = fitting.firstOrNull()
            // The meaning of the request is the user's: a reading that repeats it is that reading.
            val repeatsQuery =
                main != null && main.comparisonKey() == queryMeaning?.comparisonKey() && !queryReadingFound
            if (main == null || (!repeatsQuery && main.comparisonKey() in seenMeanings)) {
                // Without a meaning of its own the reading is unclear: a repeated one is dropped with
                // its translations, and its sentences cannot be placed.
                rejections += List(fitting.size) { AiRejectReason.DUPLICATE }
                rejections += List(sense.examples.size) { AiRejectReason.FIELD_MISMATCH }
                return@forEach
            }
            seenMeanings += main.comparisonKey()
            if (repeatsQuery) queryReadingFound = true
            val synonyms =
                fitting.drop(1).filter { synonym ->
                    seenMeanings.add(synonym.comparisonKey()).also { if (!it) rejections += AiRejectReason.DUPLICATE }
                }
            val checked = sense.examples.mapNotNull { example -> checkExample(lemma, example, sentences, rejections) }
            senses += WordSuggestionSense(if (repeatsQuery) queryMeaning else main, synonyms, checked)
        }

        // For taking over one by one: a meaning typed in the request stays the main meaning.
        val meanings =
            senses.flatMap { sense ->
                val main =
                    if (queryMeaning != null) {
                        listOfNotNull(
                            sense.meaning.takeUnless { it == queryMeaning }?.let(WordSuggestionItem::FurtherMeaning),
                        )
                    } else {
                        listOf(WordSuggestionItem.MainMeaning(sense.meaning))
                    }
                main + sense.synonyms.map(WordSuggestionItem::FurtherMeaning)
            }
        val items =
            common.filter { it !is WordSuggestionItem.Form } + meanings +
                common.filterIsInstance<WordSuggestionItem.Form>() +
                senses.flatMap { it.examples }
        return WordSuggestionCheck(items, common, senses, answer.senses.size, delivered, rejections)
    }

    private fun checkExample(
        lemma: String,
        example: Pair<String, String>,
        sentences: MutableSet<String>,
        rejections: MutableList<AiRejectReason>,
    ): WordSuggestionItem.Example? {
        val (text, rawTranslation) = example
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
            return null
        }
        val checked = (result as Checked).sentence
        if (!sentences.add(checked.plainText.comparisonKey())) {
            rejections += AiRejectReason.DUPLICATE
            return null
        }
        return WordSuggestionItem.Example(checked)
    }

    private data class Sense(
        val meaning: String,
        val synonyms: List<String>,
        val examples: List<Pair<String, String>>,
    )

    private data class Answer(
        val kind: WordKind,
        val gender: Gender?,
        val article: String?,
        val senses: List<Sense>,
        val forms: List<Pair<String, String>>,
    )

    // Reject the whole answer if any entry is unclear. Dropping one could silently
    // turn an ambiguous translation into an automatic save.
    private fun translations(json: String): WordSuggestionCheck? {
        val root =
            try {
                Json.parseToJsonElement(json) as? JsonObject
            } catch (_: SerializationException) {
                null
            } ?: return null
        val entries = root["entries"] as? JsonArray ?: return null
        if (entries.size !in 1..3) return null
        val checks =
            entries.map { element ->
                val entry = element as? JsonObject ?: return null
                val lemma = entry.text("lemma")?.trim() ?: return null
                if (!isSpanish(lemma) || lemma.none(Char::isLetter) ||
                    lemma.any { !it.isLetter() && it !in " -¿?¡!" }
                ) {
                    return null
                }
                val checked = check(WordSuggestionQuery(lemma), entry.toString()) ?: return null
                if (checked.readings != 1) return null
                val sense = checked.senses.singleOrNull() ?: return null
                checked.copy(senses = listOf(sense.copy(translation = lemma, fields = checked.common)))
            }
        return WordSuggestionCheck(
            items = checks.flatMap { it.items },
            common = emptyList(),
            senses = checks.flatMap { it.senses },
            readings = checks.size,
            delivered = checks.sumOf { it.delivered },
            rejections = checks.flatMap { it.rejections },
        )
    }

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
        val senses =
            (root["senses"] as? JsonArray)?.map { element ->
                val sense = element as? JsonObject ?: return null
                Sense(
                    meaning = sense.text("meaning") ?: return null,
                    synonyms = sense.strings("synonyms") ?: return null,
                    examples = sense.pairs("examples", "text", "translation") ?: return null,
                )
            } ?: return null
        val forms = root.pairs("forms", "cell", "form") ?: return null
        return Answer(kind, gender, article, senses, forms)
    }

    private fun JsonObject.strings(name: String): List<String>? =
        (get(name) as? JsonArray)?.map {
            (it as? JsonPrimitive)?.takeIf { value -> value.isString }?.content
                ?: return null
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

    companion object {
        /**
         * The only `formatVersion` of an answer of the input aid: 2 since its readings (SG-105), apart
         * from the content of doc-12 I6.
         */
        const val FORMAT_VERSION = 2

        private val spaces = Regex("[\\s\\p{Z}]+")

        /** Letters that Spanish does not use, e.g. *ä* or *ß*. */
        private val nonSpanishLetter = Regex("[\\p{L}&&[^a-zA-ZñÑáéíóúüÁÉÍÓÚÜ]]")

        /** Characters only Spanish uses. */
        private val spanishOnly = Regex("[ñÑ¿¡]")

        private fun String.cleaned(): String = Normalizer.normalize(trim().replace(spaces, " "), Normalizer.Form.NFC)

        private fun isSpanish(text: String) = !nonSpanishLetter.containsMatchIn(text)

        private fun isGerman(text: String) = !spanishOnly.containsMatchIn(text)
    }
}
