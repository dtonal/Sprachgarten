package de.dtonal.sprachgarten.core.srs

import de.dtonal.sprachgarten.core.srs.FsrsScheduler.Companion.daysBetween
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

/** Behavior of [FsrsSettings.APP_DEFAULT]: no learning steps, same-day answers via short-term stability. */
class FsrsSchedulerAppDefaultTest {
    private val scheduler = FsrsScheduler(FsrsSettings.APP_DEFAULT.copy(enableFuzzing = false))

    @Test
    fun appDefaultUsesPublishedParametersWithoutSteps() {
        val settings = FsrsSettings.APP_DEFAULT

        assertEquals(FsrsParameters.DEFAULT, settings.parameters)
        assertEquals(0.9, settings.desiredRetention, 0.0)
        assertTrue(settings.learningSteps.isEmpty())
        assertTrue(settings.relearningSteps.isEmpty())
        assertEquals(FsrsSettings.APP_DEFAULT, FsrsScheduler().settings)
    }

    @Test
    fun firstAnswerMovesNewCardToReviewForEveryRating() {
        for (rating in Rating.entries) {
            val card = scheduler.review(FsrsCard.new(NOW), rating, NOW)

            assertEquals(FsrsState.REVIEW, card.state)
            assertNull(card.step)
            assertTrue(daysBetween(NOW, card.due) >= 1)
            assertEquals(NOW, card.lastReview)
        }
    }

    @Test
    fun betterFirstRatingGivesHigherStabilityAndLowerDifficulty() {
        val cards = Rating.entries.map { scheduler.review(FsrsCard.new(NOW), it, NOW) }

        cards.zipWithNext().forEach { (worse, better) ->
            assertTrue(better.stability!! > worse.stability!!)
            assertTrue(better.difficulty!! <= worse.difficulty!!)
        }
    }

    @Test
    fun sameDayAgainLowersStabilityAndRaisesDifficulty() {
        val first = scheduler.review(FsrsCard.new(NOW), Rating.GOOD, NOW)

        val repeated = scheduler.review(first, Rating.AGAIN, NOW + Duration.ofMinutes(5))

        assertEquals(FsrsState.REVIEW, repeated.state)
        assertTrue(repeated.stability!! < first.stability!!)
        assertTrue(repeated.difficulty!! > first.difficulty!!)
        assertTrue(daysBetween(repeated.lastReview!!, repeated.due) >= 1)
    }

    @Test
    fun sameDayGoodRaisesStability() {
        val wrong = scheduler.review(FsrsCard.new(NOW), Rating.AGAIN, NOW)

        val repeated = scheduler.review(wrong, Rating.GOOD, NOW + Duration.ofMinutes(5))

        assertTrue(repeated.stability!! > wrong.stability!!)
    }

    @Test
    fun answerOnALaterDayUsesLongTermStability() {
        val first = scheduler.review(FsrsCard.new(NOW), Rating.GOOD, NOW)

        val onTime = scheduler.review(first, Rating.GOOD, first.due)
        val sameDay = scheduler.review(first, Rating.GOOD, NOW + Duration.ofHours(1))

        assertTrue(onTime.stability!! > sameDay.stability!!)
    }

    @Test
    fun retrievabilityFallsOverTimeAndIsNearTargetWhenDue() {
        var card = scheduler.review(FsrsCard.new(NOW), Rating.GOOD, NOW)
        card = scheduler.review(card, Rating.GOOD, card.due)

        val atReview = scheduler.retrievability(card, card.lastReview!!)
        val atDue = scheduler.retrievability(card, card.due)
        val muchLater = scheduler.retrievability(card, card.due + Duration.ofDays(365))

        assertEquals(1.0, atReview, 0.0)
        assertTrue(atDue < atReview)
        assertTrue(muchLater < atDue)
        assertEquals(0.9, atDue, 0.02)
    }

    @Test
    fun parametersCanBeReplacedWithoutChangingTheAlgorithm() {
        val weights = FsrsParameters.DEFAULT.weights.toMutableList()
        weights[2] = 5.0 // initial stability for GOOD
        val custom =
            FsrsScheduler(FsrsSettings.APP_DEFAULT.copy(parameters = FsrsParameters(weights), enableFuzzing = false))

        val card = custom.review(FsrsCard.new(NOW), Rating.GOOD, NOW)

        assertEquals(5.0, card.stability!!, 0.0)
        assertEquals(5L, daysBetween(NOW, card.due))
    }

    @Test
    fun settingsRejectInvalidRetentionAndMaximumInterval() {
        for (retention in listOf(0.0, 1.0, -0.5, 1.5)) {
            assertThrows(IllegalArgumentException::class.java) { FsrsSettings(desiredRetention = retention) }
        }
        assertThrows(IllegalArgumentException::class.java) { FsrsSettings(maximumIntervalDays = 0) }
    }

    @Test
    fun inconsistentCardsAreRejected() {
        val reviewWithoutMemory = FsrsCard.new(NOW).copy(state = FsrsState.REVIEW, step = null)
        assertThrows(IllegalStateException::class.java) { scheduler.review(reviewWithoutMemory, Rating.GOOD, NOW) }

        val learningWithoutStep = FsrsCard.new(NOW).copy(step = null)
        assertThrows(IllegalStateException::class.java) { scheduler.review(learningWithoutStep, Rating.GOOD, NOW) }
    }

    @Test
    fun daysBetweenFloorsLikePython() {
        assertEquals(0L, daysBetween(NOW, NOW + Duration.ofHours(23)))
        assertEquals(1L, daysBetween(NOW, NOW + Duration.ofHours(24)))
        assertEquals(-1L, daysBetween(NOW, NOW - Duration.ofMinutes(1)))
    }

    private companion object {
        val NOW: Instant = Instant.parse("2026-12-03T18:00:00Z")
    }
}
