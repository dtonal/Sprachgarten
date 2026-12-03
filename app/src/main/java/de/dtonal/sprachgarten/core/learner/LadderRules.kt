package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.srs.Rating

/**
 * All thresholds of the exercise ladder rules in one place (doc-4 R11). The logic in this package
 * reads only these names, so the rules can be tuned without changing code. Raise [rulesVersion]
 * with every change; it is written to the answer log (doc-4 R12).
 */
data class LadderRules(
    val rulesVersion: Int = 1,
    // R2: ladder
    val minStage: Int = 1,
    val maxStage: Int = 4,
    val stepsUpOnCorrect: Int = 1,
    val stepsUpOnNearMiss: Int = 1,
    val stepsDownOnWrong: Int = 1,
    // R4: "kenne ich schon"
    val knownAlreadyStage: Int = 3,
    // R3: FSRS rating per result
    val ratingCorrect: Rating = Rating.GOOD,
    val ratingNearMiss: Rating = Rating.HARD,
    val ratingWrong: Rating = Rating.AGAIN,
    val ratingKnownAlready: Rating = Rating.EASY,
    // R5: status
    val masteredMinStabilityDays: Double = 21.0,
    // R6.3: tolerance
    val typoShortMaxLength: Int = 4,
    val typoMediumMaxLength: Int = 8,
    val typoMaxDistanceMedium: Int = 1,
    val typoMaxDistanceLong: Int = 2,
    val diacriticIsNearMiss: Boolean = true,
    // R7.2, R8.2
    val articleRequired: Boolean = true,
    val lemmaInsteadOfFormIsNearMiss: Boolean = true,
    // R9: distractors
    val distractorCount: Int = 3,
    val distractorRankWindow: Int = 200,
    val distractorLookalikeMax: Int = 1,
    val distractorLookalikeMaxDistance: Int = 2,
) {
    init {
        require(minStage in 1..maxStage) { "minStage must be between 1 and maxStage." }
        require(knownAlreadyStage in minStage..maxStage) { "knownAlreadyStage must be a valid stage." }
        require(typoShortMaxLength <= typoMediumMaxLength) { "typoShortMaxLength must not exceed typoMediumMaxLength." }
        require(distractorCount >= 0 && distractorRankWindow > 0) { "Distractor settings must not be negative." }
    }

    /** Highest typing error distance tolerated for an expected answer of [length] characters (R6.3). */
    fun maxTypoDistance(length: Int): Int =
        when {
            length <= typoShortMaxLength -> 0
            length <= typoMediumMaxLength -> typoMaxDistanceMedium
            else -> typoMaxDistanceLong
        }

    companion object {
        /** Start values from doc-4 R11. */
        val DEFAULT = LadderRules()
    }
}
