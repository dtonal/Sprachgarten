package de.dtonal.sprachgarten.core.model

import java.text.Normalizer

private val spaces = Regex("[\\s\\p{Z}]+")

private fun String.cleaned() = Normalizer.normalize(trim().replace(spaces, " "), Normalizer.Form.NFC)

internal fun String.comparisonKey() = cleaned().lowercase()

internal data class WordKey(
    val lemma: String,
    val pos: PartOfSpeech?,
    val meaning: String,
)

/** Spanish input without a frequency rank. A null part of speech denotes a fixed phrase.
 * German noun articles are part of the main meaning, as in the bundled lexicon.
 */
data class PersonalWord(
    val lemma: String,
    val partOfSpeech: PartOfSpeech?,
    val meanings: List<String>,
    val gender: Gender? = null,
    val article: String? = null,
    val hint: String? = null,
    val alternatives: List<String> = emptyList(),
    val forms: List<FormCell> = emptyList(),
    val examples: List<ExampleSentence> = emptyList(),
    val germanArticleApplicable: Boolean = true,
) {
    internal fun key() = WordKey(lemma.comparisonKey(), partOfSpeech, meanings.first().comparisonKey())

    fun validated(): PersonalWord {
        val normalized =
            copy(
                lemma = lemma.cleaned(),
                meanings = meanings.map { it.cleaned() },
                article = article?.comparisonKey(),
                hint = hint?.cleaned(),
                alternatives = alternatives.map { it.cleaned() },
                forms = forms.map { it.copy(cell = it.cell.comparisonKey(), form = it.form.cleaned()) },
            )
        with(normalized) {
            require(lemma.isNotEmpty() && meanings.isNotEmpty())
            require(hint == null || hint.isNotEmpty())
            requireUnique(meanings)
            requireUnique(alternatives + lemma)
            requireUnique(forms.map { it.cell })
            require(
                forms.all {
                    validCell(it.cell, partOfSpeech) && it.form.isNotEmpty() &&
                        it.units.none(String::isBlank)
                },
            )
            require(
                examples.all {
                    it.translation.isNotBlank() && it.form.isNotBlank() &&
                        it.units.none(String::isBlank) && it.otherForms.none(String::isBlank)
                },
            )
            if (partOfSpeech == PartOfSpeech.NOUN) {
                val valid =
                    when (gender) {
                        Gender.MASCULINE -> {
                            article in setOf("el", "los")
                        }

                        Gender.FEMININE -> {
                            article in setOf("la", "las") ||
                                (article == "el" && lemma.comparisonKey().matches(Regex("h?[aá].*")))
                        }

                        else -> {
                            false
                        }
                    }
                require(valid)
                if (germanArticleApplicable) {
                    require(meanings.first().comparisonKey().matches(Regex("(der|die|das) .+")))
                }
            } else {
                require(article == null && gender == null && germanArticleApplicable)
            }
        }
        return normalized
    }

    private fun requireUnique(values: List<String>) {
        require(values.none(String::isBlank) && values.map { it.comparisonKey() }.distinct().size == values.size)
    }
}

// Spanish cell names from doc-11 G15.1. Different cells may have the same surface form.
private val verbCell = Regex("""(pres|indef|impf|perf)\.[123](sg|pl)|imp\.[23](sg|pl)|ger|part""")

private fun validCell(
    cell: String,
    pos: PartOfSpeech?,
): Boolean =
    when (pos) {
        PartOfSpeech.NOUN -> cell in setOf("sg", "pl")
        PartOfSpeech.VERB -> verbCell.matches(cell)
        PartOfSpeech.ADJECTIVE, PartOfSpeech.DETERMINER -> cell in setOf("m.sg", "f.sg", "m.pl", "f.pl")
        else -> false
    }
