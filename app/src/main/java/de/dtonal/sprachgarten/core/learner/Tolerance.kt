package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.lang.api.LanguageModule

/** The tolerance of typed answers (doc-4 R6.3), shared by the word ladder and the units (doc-11 G14.2). */
internal class Tolerance(
    private val rules: LadderRules,
) {
    /** Deviations of [given] from [expected] within the tolerance, null if outside. */
    fun categories(
        given: String,
        expected: String,
        language: LanguageModule,
    ): Set<AnswerCategory>? {
        if (given == expected) return emptySet()
        val foldedGiven = language.foldAccents(given)
        val foldedExpected = language.foldAccents(expected)
        if (foldedGiven == foldedExpected) {
            return if (rules.diacriticIsNearMiss) setOf(AnswerCategory.DIACRITIC) else null
        }
        // Measured after folding, so a missing accent does not count as a typo as well (R6.3).
        val distance = damerauLevenshtein(foldedGiven, foldedExpected)
        if (distance > rules.maxTypoDistance(expected.length)) return null
        // Accents differ as well if they add to the distance; all categories are logged (R6.3).
        val accentsDiffer = damerauLevenshtein(given, expected) > distance
        return when {
            !accentsDiffer -> setOf(AnswerCategory.TYPO)
            rules.diacriticIsNearMiss -> setOf(AnswerCategory.TYPO, AnswerCategory.DIACRITIC)
            else -> null
        }
    }

    /** The smallest set of deviations of [given] from any of [expected], null if all are outside. */
    fun closest(
        given: String,
        expected: Collection<String>,
        language: LanguageModule,
    ): Set<AnswerCategory>? = expected.mapNotNull { categories(given, it, language) }.minByOrNull { it.size }
}
