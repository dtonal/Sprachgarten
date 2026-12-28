package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.core.learner.LexiconWish
import de.dtonal.sprachgarten.core.learner.WishExample
import de.dtonal.sprachgarten.core.learner.WordKind
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.Marking
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.comparisonKey
import de.dtonal.sprachgarten.core.model.hasGermanArticle
import de.dtonal.sprachgarten.core.model.validNounArticle

/** A field of the input form the user still has to fill or fix before saving (SG-105). */
internal enum class DraftField {
    KIND,

    /** Gender and Spanish article of a noun. */
    ARTICLE,
    MEANING,

    /** The German main meaning of a noun lacks its article. */
    GERMAN_ARTICLE,

    /** Another own word has the same German main meaning (doc-3 E20). */
    HINT,

    /** Something else does not fit, e.g. a line of the forms. */
    OTHER,
}

/**
 * The input form of an own word as typed, before it is checked and saved (doc-3 E20).
 *
 * @property kind index in the list of parts of speech; [PHRASE] for a fixed phrase, -1 for none yet
 * @property exampleUnits units of example lines taken over from a suggestion, by the line; they stay
 *   with a line only as long as it is unchanged
 */
internal data class WordDraft(
    val lemma: String = "",
    val kind: Int = -1,
    val gender: Gender? = null,
    val article: String = "",
    val noGermanArticle: Boolean = false,
    val meaning: String = "",
    val hint: String = "",
    val meanings: String = "",
    val variants: String = "",
    val forms: String = "",
    val examples: String = "",
    val reserve: Boolean = true,
    val more: Boolean = false,
    val exampleUnits: Map<String, Set<String>> = emptyMap(),
) {
    val partOfSpeech: PartOfSpeech? get() = PartOfSpeech.entries.getOrNull(kind)

    val noun: Boolean get() = partOfSpeech == PartOfSpeech.NOUN

    /** The part of speech chosen so far, null if none. */
    val wordKind: WordKind? get() = if (kind < 0) null else WordKind(partOfSpeech)

    /** The checked word; throws [IllegalArgumentException] if a field is missing or does not fit. */
    fun toWord(): PersonalWord {
        require(kind >= 0)
        return PersonalWord(
            lemma = lemma,
            partOfSpeech = partOfSpeech,
            meanings = listOf(meaning) + meanings.entries(),
            gender = gender.takeIf { noun },
            article = article.takeIf { noun },
            hint = hint.takeIf { it.isNotBlank() },
            alternatives = variants.entries(),
            forms =
                forms.entries().map {
                    val (cell, value) = it.fields()
                    FormCell(cell, value, emptySet())
                },
            examples =
                examples.entries().map {
                    val (text, translation) = it.fields()
                    ExampleSentence(text, translation, units = exampleUnits[it.trim()].orEmpty())
                },
            germanArticleApplicable = !noun || !noGermanArticle,
        ).validated()
    }

    /** The required fields that are still missing or do not fit; empty if the draft can be saved. */
    fun missing(): Set<DraftField> {
        val fields = mutableSetOf<DraftField>()
        if (kind < 0) fields += DraftField.KIND
        if (noun && !validNounArticle(lemma, gender, article)) fields += DraftField.ARTICLE
        if (meaning.isBlank()) {
            fields += DraftField.MEANING
        } else if (noun && !noGermanArticle && !hasGermanArticle(meaning)) {
            fields += DraftField.GERMAN_ARTICLE
        }
        if (fields.isEmpty()) {
            try {
                toWord()
            } catch (_: IllegalArgumentException) {
                fields += DraftField.OTHER
            }
        }
        return fields
    }

    /**
     * Takes over one suggestion only where the form has nothing yet (SG-105): what the user typed
     * stays, and a further meaning that repeats the main meaning is left out.
     */
    fun fill(item: WordSuggestionItem): WordDraft =
        when (item) {
            is WordSuggestionItem.Kind -> {
                if (kind < 0) accept(item) else this
            }

            is WordSuggestionItem.Article -> {
                if (gender == null && article.isBlank()) accept(item) else this
            }

            is WordSuggestionItem.MainMeaning -> {
                if (meaning.isBlank()) accept(item) else this
            }

            is WordSuggestionItem.FurtherMeaning -> {
                val known = (listOf(meaning) + meanings.entries()).map { it.comparisonKey() }
                if (item.meaning.comparisonKey() in known) this else accept(item)
            }

            is WordSuggestionItem.Form -> {
                val cells = forms.entries().map { it.substringBefore('=').trim() }
                if (item.cell.cell in cells) this else accept(item)
            }

            is WordSuggestionItem.Example -> {
                accept(item)
            }
        }

    /** Takes over one suggestion; the other fields stay as they are. */
    fun accept(item: WordSuggestionItem): WordDraft =
        when (item) {
            is WordSuggestionItem.Kind -> {
                copy(kind = item.kind.partOfSpeech?.ordinal ?: PHRASE)
            }

            is WordSuggestionItem.Article -> {
                copy(gender = item.gender, article = item.article, noGermanArticle = false)
            }

            is WordSuggestionItem.MainMeaning -> {
                copy(meaning = item.meaning)
            }

            is WordSuggestionItem.FurtherMeaning -> {
                copy(meanings = meanings.withLine(item.meaning), more = true)
            }

            is WordSuggestionItem.Form -> {
                val cell = item.cell.cell
                val kept = forms.entries().filterNot { it.substringBefore('=').trim() == cell }
                copy(forms = (kept + "$cell = ${item.cell.form}").joinToString("\n"), more = true)
            }

            is WordSuggestionItem.Example -> {
                val line = "${item.sentence.text} = ${item.sentence.translation}"
                copy(
                    examples = examples.withLine(line),
                    exampleUnits = exampleUnits + (line to item.sentence.units),
                    more = true,
                )
            }
        }

    companion object {
        /** Index of "Wendung" after the parts of speech. */
        val PHRASE = PartOfSpeech.entries.size

        /**
         * The form prefilled from a lexicon wish (doc-13 P4.3): lemma, part of speech, gender with the
         * usual article and meaning, for Person A to confirm. The example only when its target is
         * marked, as every example of an own word needs (E20); text from a photo is not.
         */
        fun fromWish(wish: LexiconWish): WordDraft =
            fromFinding(wish.lemma, wish.partOfSpeech, wish.gender, wish.meaning, wish.example)

        /**
         * The form filled from a note of AnkiDroid that matches no entry (SG-81.3): a leading
         * Spanish article makes it a noun with that gender, several German meanings are split at
         * commas, semicolons and slashes. Not reserved here: the takeover reserves the word or
         * gives it its learning state from Anki (doc-4 R2.1).
         */
        fun fromAnki(
            spanish: String,
            german: String,
        ): WordDraft {
            val words = spanish.trim().split(Regex("\\s+"), limit = 2)
            val gender = ANKI_ARTICLES[words.first().lowercase()].takeIf { words.size == 2 }
            val meanings = german.split(',', ';', '/').map { it.trim() }.filter { it.isNotEmpty() }
            return WordDraft(
                lemma = if (gender != null) words[1] else spanish.trim(),
                kind = if (gender != null) PartOfSpeech.NOUN.ordinal else -1,
                gender = gender,
                article = if (gender != null) words.first().lowercase() else "",
                meaning = meanings.firstOrNull().orEmpty(),
                meanings = meanings.drop(1).joinToString("\n"),
                reserve = false,
                more = meanings.size > 1,
            )
        }

        private val ANKI_ARTICLES = mapOf("el" to Gender.MASCULINE, "la" to Gender.FEMININE)

        /**
         * The form filled from a word of a photo lesson that is not in the lexicon (doc-13 P4.3), by
         * the same rules as [fromWish]: the sentence of the lesson comes along with its marked target.
         * Also for a word of a reading text (doc-15 T5.3); without a glossary word [partOfSpeech] is
         * null and only the lemma is filled.
         */
        fun fromFinding(
            lemma: String,
            partOfSpeech: PartOfSpeech?,
            gender: Gender?,
            meaning: String,
            sentence: WishExample?,
        ): WordDraft {
            val noun = partOfSpeech == PartOfSpeech.NOUN
            val nounGender = gender.takeIf { noun }
            val example = sentence?.takeIf { runCatching { Marking.find(it.text) }.getOrNull() != null }
            return WordDraft(
                lemma = lemma,
                kind = partOfSpeech?.ordinal ?: -1,
                gender = nounGender,
                article =
                    when (nounGender) {
                        Gender.MASCULINE -> "el"
                        Gender.FEMININE -> "la"
                        else -> ""
                    },
                meaning = meaning,
                examples = example?.let { "${it.text} = ${it.translation}" }.orEmpty(),
                more = example != null,
            )
        }
    }
}

private fun String.entries() = trim().lines().filter { it.isNotBlank() }

private fun String.withLine(line: String): String {
    val lines = entries()
    return if (lines.any { it.trim() == line }) lines.joinToString("\n") else (lines + line).joinToString("\n")
}

private fun String.fields(): Pair<String, String> {
    require('=' in this)
    return substringBefore('=').trim() to substringAfter('=').trim()
}
