package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.comparisonKey
import de.dtonal.sprachgarten.lang.api.ArticleSplit
import de.dtonal.sprachgarten.lang.api.LanguageModule
import javax.inject.Inject

/**
 * Result class of an answer and its categories (doc-4 R1, R6.3, doc-11 G14.5): a near miss always
 * has at least one, a wrong answer may have some from `rulesVersion` 3, other results none.
 *
 * @property givenCell the cell of the chosen or typed form, for [AnswerCategory.FORM_CONFUSION],
 *   [AnswerCategory.AGREEMENT_CONFUSION] and [AnswerCategory.OTHER_FORM_OF_WORD]
 */
data class Grade(
    val result: AnswerResult,
    val categories: Set<AnswerCategory> = emptySet(),
    val givenCell: String? = null,
) {
    init {
        require(result != AnswerResult.NEAR_MISS || categories.isNotEmpty()) { "A near miss needs a category." }
        require(categories.isEmpty() || result == AnswerResult.NEAR_MISS || result == AnswerResult.WRONG) {
            "Only near misses and wrong answers have categories: $result $categories"
        }
        require(givenCell == null || categories.any { it in CELL_CATEGORIES }) {
            "A given cell belongs to a form category: $categories"
        }
    }

    companion object {
        val CORRECT = Grade(AnswerResult.CORRECT)
        val WRONG = Grade(AnswerResult.WRONG)
        val OTHER_MATCHING_WORD = Grade(AnswerResult.OTHER_MATCHING_WORD)
        val KNOWN_ALREADY = Grade(AnswerResult.KNOWN_ALREADY)

        private val CELL_CATEGORIES =
            setOf(
                AnswerCategory.FORM_CONFUSION,
                AnswerCategory.AGREEMENT_CONFUSION,
                AnswerCategory.OTHER_FORM_OF_WORD,
            )

        /** Near miss if [nearMiss], otherwise wrong, with the same [categories] (doc-11 G14.5). */
        internal fun nearMissOrWrong(
            nearMiss: Boolean,
            categories: Set<AnswerCategory>,
            givenCell: String? = null,
        ) = Grade(if (nearMiss) AnswerResult.NEAR_MISS else AnswerResult.WRONG, categories, givenCell)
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
        private val tolerance = Tolerance(rules)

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
            val typed = typedRecall(entry, input, language) ?: return Grade.WRONG
            val (given, word, split) = typed
            val accepted = AnswerLexicon.lemmaForms(entry, language)
            val articleCategory = split?.let { articleCategory(entry, it.article, language) }

            // R6.2 step 1
            if (word in accepted && articleCategory == null) return Grade.CORRECT
            // R6.2 step 2 (stage 3 only)
            val matchedIds = matchedOtherEntries(listOf(given, word), accepted, entry, lexicon)
            if (matchedIds.any { it in entry.synonyms || fitsTask(entry, lexicon.entry(it)) }) {
                return Grade.OTHER_MATCHING_WORD
            }
            // R6.2 step 3
            if (matchedIds.isNotEmpty()) return Grade.WRONG
            // R6.2 steps 4 and 5
            val wordCategories = tolerance.closest(word, accepted, language) ?: return Grade.WRONG
            return Grade(AnswerResult.NEAR_MISS, wordCategories + setOfNotNull(articleCategory))
        }

        /**
         * Entries other than [entry] that the stage-3 [input] names by lemma or alternative (R6.2
         * steps 2 and 3), most frequent first; empty if the input is no other word. Used to explain
         * a wrong answer (doc-17 D3); it never changes the grade.
         */
        fun otherEntries(
            entry: LexiconEntry,
            input: String,
            lexicon: AnswerLexicon,
        ): List<LexiconEntry> {
            val language = lexicon.language
            val (given, word) = typedRecall(entry, input, language) ?: return emptyList()
            return matchedOtherEntries(listOf(given, word), AnswerLexicon.lemmaForms(entry, language), entry, lexicon)
                .mapNotNull(lexicon::entry)
                .sortedWith(compareBy({ it.rank }, { it.id }))
        }

        /** A stage-3 answer normalized (R6.1), with a noun's leading article split off (R7.2). */
        private data class TypedRecall(
            val given: String,
            val word: String,
            val split: ArticleSplit?,
        )

        /** [input] as [gradeRecall] and [otherEntries] both read it; null if nothing is left. */
        private fun typedRecall(
            entry: LexiconEntry,
            input: String,
            language: LanguageModule,
        ): TypedRecall? {
            val given = TextNormalizer.normalize(input, language, entry.partOfSpeech)
            if (given.isEmpty()) return null
            val split = if (entry.isNoun) language.splitLeadingArticle(given) else null
            return TypedRecall(given, split?.rest ?: given, split)
        }

        /**
         * Stage 4: the form typed into the gap of [sentence] (R8.2, R10). [wordCells] is the form
         * table of [entry] (doc-11 G15.1), empty if it has none; another form from it is a near miss
         * (doc-11 G14.4).
         */
        fun gradeGap(
            entry: LexiconEntry,
            sentence: ExampleSentence,
            input: String,
            lexicon: AnswerLexicon,
            wordCells: List<FormCell> = emptyList(),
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
            val cellsByForm = cellsByForm(wordCells, language, entry.partOfSpeech)

            // R6.2 step 1; step 2 does not apply, the sentence fixes the word (R8.2)
            if (given in accepted) return Grade.CORRECT
            // R6.2 step 3; forms of the word itself are never another entry
            if (matchedOtherEntries(
                    listOf(given),
                    accepted + lemmaForms + cellsByForm.keys,
                    entry,
                    lexicon,
                ).isNotEmpty()
            ) {
                return Grade.WRONG
            }
            // R6.2 step 4: lemma instead of the form in the sentence. A lemma that is itself an
            // accepted form is no other form; deviations from it are judged by the tolerance below.
            val lemmaCategories =
                (lemmaForms - accepted).mapNotNull { lemmaInsteadOfForm(given, it, language) }.minByOrNull { it.size }
            if (lemmaCategories != null) {
                return Grade.nearMissOrWrong(rules.lemmaInsteadOfFormIsNearMiss, lemmaCategories)
            }
            // doc-11 G14.4: another form of the same word; the word is recalled, the unit checks the form
            val otherCell = cellsByForm[given]
            if (otherCell != null) {
                return Grade.nearMissOrWrong(
                    rules.otherFormOfWordIsNearMiss,
                    setOf(AnswerCategory.OTHER_FORM_OF_WORD),
                    otherCell,
                )
            }
            val formCategories = tolerance.closest(given, accepted, language)
            return if (formCategories == null) Grade.WRONG else Grade(AnswerResult.NEAR_MISS, formCategories)
        }

        /**
         * Whether [other] fits the stage-3 task of [entry] without being its synonym (doc-4 R7.3):
         * it has the asked main meaning among its meanings, and the hints do not tell the two apart.
         * Hints tell them apart only if both entries have one and they differ, e.g. *tener* "Besitz"
         * and *haber* "Hilfsverb"; such a hint stays binding.
         */
        private fun fitsTask(
            entry: LexiconEntry,
            other: LexiconEntry?,
        ): Boolean {
            if (other == null) return false
            val asked = entry.mainMeaning.comparisonKey()
            if (other.meanings.none { it.comparisonKey() == asked }) return false
            val hint = entry.hint?.comparisonKey()
            val otherHint = other.hint?.comparisonKey()
            return hint == null || otherHint == null || hint == otherHint
        }

        /** Article deviation of a noun answer, null if the article is fine or not checked (R7.2). */
        private fun articleCategory(
            entry: LexiconEntry,
            article: String?,
            language: LanguageModule,
        ): AnswerCategory? {
            val acceptedArticles =
                language
                    .acceptedArticles(entry.genders, entry.articles)
                    .map { TextNormalizer.basic(it, language) }
            return when {
                acceptedArticles.isEmpty() -> null
                article == null -> if (rules.articleRequired) AnswerCategory.ARTICLE_MISSING else null
                article in acceptedArticles -> null
                else -> AnswerCategory.ARTICLE_WRONG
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

        /**
         * Categories if [given] is the lemma [lemma] instead of the form in the sentence (R8.2),
         * possibly without its accents; null otherwise.
         */
        private fun lemmaInsteadOfForm(
            given: String,
            lemma: String,
            language: LanguageModule,
        ): Set<AnswerCategory>? =
            when {
                given == lemma -> {
                    setOf(AnswerCategory.LEMMA_INSTEAD_OF_FORM)
                }

                rules.diacriticIsNearMiss && language.foldAccents(given) == language.foldAccents(lemma) -> {
                    setOf(AnswerCategory.LEMMA_INSTEAD_OF_FORM, AnswerCategory.DIACRITIC)
                }

                else -> {
                    null
                }
            }
    }
