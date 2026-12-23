package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.core.learner.LexiconWish
import de.dtonal.sprachgarten.core.learner.WordKind
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.Marking
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord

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
        fun fromWish(wish: LexiconWish): WordDraft {
            val noun = wish.partOfSpeech == PartOfSpeech.NOUN
            val gender = wish.gender.takeIf { noun }
            val example = wish.example?.takeIf { runCatching { Marking.find(it.text) }.getOrNull() != null }
            return WordDraft(
                lemma = wish.lemma,
                kind = wish.partOfSpeech.ordinal,
                gender = gender,
                article =
                    when (gender) {
                        Gender.MASCULINE -> "el"
                        Gender.FEMININE -> "la"
                        else -> ""
                    },
                meaning = wish.meaning,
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
