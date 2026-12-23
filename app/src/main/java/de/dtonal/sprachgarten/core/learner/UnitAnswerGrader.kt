package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.LexiconEntry
import javax.inject.Inject

/**
 * A form asked for in an exercise of a grammar unit (doc-11 G9.1, G14.2).
 *
 * @property expectedForm the form of the expected cell, or the marked form of the sentence
 * @property otherForms further forms that fit the sentence and count as correct (doc-7 F6)
 * @property expectedCell the expected cell, e.g. `indef.1sg`, if the form comes from a form table
 * @property entry the word the form belongs to, if known; its lemma is no accepted answer
 * @property wordCells the form table of [entry] (doc-11 G15.1), empty if unknown
 * @property agreement true for agreement units: a confusion is [AnswerCategory.AGREEMENT_CONFUSION]
 */
data class FormTask(
    val expectedForm: String,
    val otherForms: List<String> = emptyList(),
    val expectedCell: String? = null,
    val entry: LexiconEntry? = null,
    val wordCells: List<FormCell> = emptyList(),
    val agreement: Boolean = false,
)

/**
 * Grades the exercises of grammar units (doc-11 G14.2, G14.3). Every answer counts only for the
 * unit, never for the word given as a hint (doc-11 G14.1). Choice and puzzle know no near miss.
 */
class UnitAnswerGrader
    @Inject
    constructor(
        private val rules: LadderRules,
    ) {
        private val tolerance = Tolerance(rules)

        /** A typed form, in order of doc-11 G14.2 steps 1 to 6. */
        fun gradeTypedForm(
            task: FormTask,
            input: String,
            lexicon: AnswerLexicon,
        ): Grade {
            val language = lexicon.language
            val partOfSpeech = task.entry?.partOfSpeech
            val given = TextNormalizer.normalize(input, language, partOfSpeech)
            if (given.isEmpty()) return Grade.WRONG
            val accepted =
                (listOf(task.expectedForm) + task.otherForms)
                    .map { TextNormalizer.normalize(it, language, partOfSpeech) }
                    .filter { it.isNotEmpty() }
                    .toSet()
            val cellsByForm = cellsByForm(task.wordCells, language, partOfSpeech)
            val lemmaForms = task.entry?.let { AnswerLexicon.lemmaForms(it, language) }.orEmpty()

            // Step 1
            if (given in accepted) return Grade.CORRECT
            // Step 2: before the tolerance, so an accent that marks the tense is a form error (hablo, habló)
            val otherCell = cellsByForm[given]
            if (otherCell != null) return Grade(AnswerResult.WRONG, setOf(confusion(task)), otherCell)
            // Step 3
            if (given in lemmaForms) {
                return Grade.nearMissOrWrong(
                    rules.lemmaInsteadOfFormInUnitIsNearMiss,
                    setOf(AnswerCategory.LEMMA_INSTEAD_OF_FORM),
                )
            }
            // Step 4
            if (lexicon.idsFor(given).any { it != task.entry?.id }) return Grade.WRONG
            // Steps 5 and 6
            val categories = tolerance.closest(given, accepted, language)
            return if (categories == null) Grade.WRONG else Grade(AnswerResult.NEAR_MISS, categories)
        }

        /**
         * A chosen form option (doc-11 G14.3): form, contrast and agreement ladders. [chosen] and
         * the options are the texts as shown; the confusion names the chosen cell if it is in
         * [FormTask.wordCells] (a contrast form has no cell).
         */
        fun gradeFormChoice(
            task: FormTask,
            chosen: String,
        ): Grade {
            if (chosen == task.expectedForm) return Grade.CORRECT
            val chosenCell = task.wordCells.firstOrNull { it.form == chosen }?.cell
            return Grade(AnswerResult.WRONG, setOf(confusion(task)), chosenCell)
        }

        /** A chosen sentence of the syntax ladder (doc-11 G14.3): a wrong variant has no category. */
        fun gradeSentenceChoice(
            correctSentence: String,
            chosen: String,
        ): Grade = if (chosen == correctSentence) Grade.CORRECT else Grade.WRONG

        /**
         * A sentence puzzle (doc-11 G9.1, G14.3). [orders] holds the tiles of the sentence in its
         * order and in every allowed other order, [given] the tiles as the learner placed them. The
         * tiles come from the language module and are compared as they are.
         */
        fun gradePuzzle(
            orders: List<List<String>>,
            given: List<String>,
        ): Grade {
            require(orders.isNotEmpty()) { "A puzzle needs at least one correct order." }
            if (orders.any { it == given }) return Grade.CORRECT
            val sentenceTiles = orders.first().groupingBy { it }.eachCount()
            val givenTiles = given.groupingBy { it }.eachCount()
            val usesDistractor = givenTiles.any { (tile, count) -> count > (sentenceTiles[tile] ?: 0) }
            if (!usesDistractor && given.size < orders.first().size) return Grade.WRONG
            val category = if (usesDistractor) AnswerCategory.DISTRACTOR_TILE else AnswerCategory.WORD_ORDER
            return Grade(AnswerResult.WRONG, setOf(category))
        }

        private fun confusion(task: FormTask) =
            if (task.agreement) AnswerCategory.AGREEMENT_CONFUSION else AnswerCategory.FORM_CONFUSION
    }
