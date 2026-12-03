package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.srs.Rating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LadderRulesTest {
    @Test
    fun `defaults are the start values of doc-4 R11`() {
        val rules = LadderRules.DEFAULT

        assertEquals(1, rules.rulesVersion)
        assertEquals(1 to 4, rules.minStage to rules.maxStage)
        assertEquals(listOf(1, 1, 1), listOf(rules.stepsUpOnCorrect, rules.stepsUpOnNearMiss, rules.stepsDownOnWrong))
        assertEquals(3, rules.knownAlreadyStage)
        assertEquals(
            listOf(Rating.GOOD, Rating.HARD, Rating.AGAIN, Rating.EASY),
            listOf(rules.ratingCorrect, rules.ratingNearMiss, rules.ratingWrong, rules.ratingKnownAlready),
        )
        assertEquals(21.0, rules.masteredMinStabilityDays, 0.0)
        assertEquals(
            listOf(4, 8, 1, 2),
            listOf(
                rules.typoShortMaxLength,
                rules.typoMediumMaxLength,
                rules.typoMaxDistanceMedium,
                rules.typoMaxDistanceLong,
            ),
        )
        assertEquals(
            listOf(true, true, true),
            listOf(rules.diacriticIsNearMiss, rules.articleRequired, rules.lemmaInsteadOfFormIsNearMiss),
        )
        assertEquals(
            listOf(3, 200, 1, 2),
            listOf(
                rules.distractorCount,
                rules.distractorRankWindow,
                rules.distractorLookalikeMax,
                rules.distractorLookalikeMaxDistance,
            ),
        )
    }

    @Test
    fun `typo distance depends on the length of the expected answer`() {
        val rules = LadderRules.DEFAULT

        assertEquals(listOf(0, 0, 1, 1, 2, 2), listOf(1, 4, 5, 8, 9, 20).map(rules::maxTypoDistance))
    }

    @Test
    fun `invalid configuration is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { LadderRules(minStage = 5) }
        assertThrows(IllegalArgumentException::class.java) { LadderRules(knownAlreadyStage = 5) }
        assertThrows(IllegalArgumentException::class.java) { LadderRules(typoShortMaxLength = 9) }
    }
}
