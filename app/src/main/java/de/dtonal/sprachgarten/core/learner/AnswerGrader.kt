package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.NearMissCategory
import de.dtonal.sprachgarten.lang.api.LanguageModule
import javax.inject.Inject

/** Result class of an answer and, for a near miss, its deviations (doc-4 R1, R6.3). */
data class Grade(
    val result: AnswerResult,
    val nearMissCategories: Set<NearMissCategory> = emptySet(),
) {
    init {
        require((result == AnswerResult.NEAR_MISS) == nearMissCategories.isNotEmpty()) {
            "Exactly a near miss has categories: $result $nearMissCategories"
        }
    }

    companion object {
        val CORRECT = Grade(AnswerResult.CORRECT)
        val WRONG = Grade(AnswerResult.WRONG)
        val OTHER_MATCHING_WORD = Grade(AnswerResult.OTHER_MATCHING_WORD)
        val KNOWN_ALREADY = Grade(AnswerResult.KNOWN_ALREADY)
    }
}

/**
 * Grades answers automatically (doc-3 E12, doc-4 R6–R8, R10). The core runs the checks and
 * computes distances; everything language-specific comes from the [LanguageModule] (R6.4).
 */
class AnswerGrader
    @Inject
    constructor(
        private val rules: LadderRules,
    ) {
        /** Stages 1 and 2: the chosen German option is correct if it is the main meaning (R9). */
        fun gradeChoice(
            entry: LexiconEntry,
            chosenMeaning: String,
        ): Grade = if (chosenMeaning == entry.mainMeaning) Grade.CORRECT else Grade.WRONG

        /** Stage 3: the lemma typed for the German main meaning (R7, R10). */
        fun gradeRecall(
            entry: LexiconEntry,
            input: String,
            lexicon: AnswerLexicon,
        ): Grade {
            val language = lexicon.language
            val given = TextNormalizer.normalize(input, language, entry.partOfSpeech)
            if (given.isEmpty()) return Grade.WRONG
            val accepted = AnswerLexicon.lemmaForms(entry, language)

            val split = if (entry.isNoun) language.splitLeadingArticle(given) else null
            val word = split?.rest ?: given
            val articleCategory = split?.let { articleCategory(entry, it.article, language) }

            // R6.2 step 1
            if (word in accepted && articleCategory == null) return Grade.CORRECT
            // R6.2 step 2 (stage 3 only)
            val matchedIds = matchedOtherEntries(listOf(given, word), accepted, entry, lexicon)
            if (matchedIds.any { it in entry.synonyms }) return Grade.OTHER_MATCHING_WORD
            // R6.2 step 3
            if (matchedIds.isNotEmpty()) return Grade.WRONG
            // R6.2 steps 4 and 5
            val wordCategories =
                accepted.mapNotNull { tolerance(word, it, language) }.minByOrNull { it.size } ?: return Grade.WRONG
            return Grade(AnswerResult.NEAR_MISS, wordCategories + setOfNotNull(articleCategory))
        }

        /** Stage 4: the form typed into the gap of [sentence] (R8.2, R10). */
        fun gradeGap(
            entry: LexiconEntry,
            sentence: ExampleSentence,
            input: String,
            lexicon: AnswerLexicon,
        ): Grade {
            val language = lexicon.language
            val given = TextNormalizer.normalize(input, language, entry.partOfSpeech)
            if (given.isEmpty()) return Grade.WRONG
            val accepted =
                (listOf(sentence.form) + sentence.otherForms)
                    .map { TextNormalizer.normalize(it, language, entry.partOfSpeech) }
                    .filter { it.isNotEmpty() }
                    .toSet()
            val lemmaForms = AnswerLexicon.lemmaForms(entry, language)

            // R6.2 step 1; step 2 does not apply, the sentence fixes the word (R8.2)
            if (given in accepted) return Grade.CORRECT
            // R6.2 step 3
            if (matchedOtherEntries(
                    listOf(given),
                    accepted + lemmaForms,
                    entry,
                    lexicon,
                ).isNotEmpty()
            ) {
                return Grade.WRONG
            }
            // R6.2 step 4: lemma instead of the form in the sentence. A lemma that is itself an
            // accepted form is no other form; deviations from it are judged by the tolerance below.
            val lemmaCategories =
                (lemmaForms - accepted)
                    .mapNotNull {
                        lemmaInsteadOfForm(
                            given,
                            it,
                            language,
                        )
                    }.minByOrNull { it.size }
            if (lemmaCategories != null) {
                return if (rules.lemmaInsteadOfFormIsNearMiss) {
                    Grade(
                        AnswerResult.NEAR_MISS,
                        lemmaCategories,
                    )
                } else {
                    Grade.WRONG
                }
            }
            val formCategories = accepted.mapNotNull { tolerance(given, it, language) }.minByOrNull { it.size }
            return if (formCategories == null) Grade.WRONG else Grade(AnswerResult.NEAR_MISS, formCategories)
        }

        /** Article deviation of a noun answer, null if the article is fine or not checked (R7.2). */
        private fun articleCategory(
            entry: LexiconEntry,
            article: String?,
            language: LanguageModule,
        ): NearMissCategory? {
            val acceptedArticles =
                language
                    .acceptedArticles(entry.genders, entry.articles)
                    .map { TextNormalizer.basic(it, language) }
            return when {
                acceptedArticles.isEmpty() -> null
                article == null -> if (rules.articleRequired) NearMissCategory.ARTICLE_MISSING else null
                article in acceptedArticles -> null
                else -> NearMissCategory.ARTICLE_WRONG
            }
        }

        /**
         * Entries other than [entry] whose lemma or alternative is one of [forms]. Forms that are
         * themselves accepted for [entry] are skipped, so a homonym never turns a right word wrong.
         */
        private fun matchedOtherEntries(
            forms: List<String>,
            accepted: Set<String>,
            entry: LexiconEntry,
            lexicon: AnswerLexicon,
        ): Set<String> =
            forms
                .filter { it !in accepted }
                .flatMap { lexicon.idsFor(it) }
                .filter { it != entry.id }
                .toSet()

        /** Deviations of [given] from [expected] within the tolerance (R6.3), null if outside. */
        private fun tolerance(
            given: String,
            expected: String,
            language: LanguageModule,
        ): Set<NearMissCategory>? {
            if (given == expected) return emptySet()
            val foldedGiven = language.foldAccents(given)
            val foldedExpected = language.foldAccents(expected)
            if (foldedGiven == foldedExpected) {
                return if (rules.diacriticIsNearMiss) setOf(NearMissCategory.DIACRITIC) else null
            }
            // Measured after folding, so a missing accent does not count as a typo as well (R6.3).
            val distance = damerauLevenshtein(foldedGiven, foldedExpected)
            if (distance > rules.maxTypoDistance(expected.length)) return null
            // Accents differ as well if they add to the distance; all categories are logged (R6.3).
            val accentsDiffer = damerauLevenshtein(given, expected) > distance
            return when {
                !accentsDiffer -> setOf(NearMissCategory.TYPO)
                rules.diacriticIsNearMiss -> setOf(NearMissCategory.TYPO, NearMissCategory.DIACRITIC)
                else -> null
            }
        }

        /**
         * Categories if [given] is the lemma [lemma] instead of the form in the sentence (R8.2),
         * possibly without its accents; null otherwise.
         */
        private fun lemmaInsteadOfForm(
            given: String,
            lemma: String,
            language: LanguageModule,
        ): Set<NearMissCategory>? =
            when {
                given == lemma -> {
                    setOf(NearMissCategory.LEMMA_INSTEAD_OF_FORM)
                }

                rules.diacriticIsNearMiss && language.foldAccents(given) == language.foldAccents(lemma) -> {
                    setOf(NearMissCategory.LEMMA_INSTEAD_OF_FORM, NearMissCategory.DIACRITIC)
                }

                else -> {
                    null
                }
            }
    }
