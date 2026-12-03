// Test cases ported from py-fsrs v6.3.4, tests/test_basic.py
// (https://github.com/open-spaced-repetition/py-fsrs),
// Copyright (c) 2022 Open Spaced Repetition, MIT License. See THIRD_PARTY_NOTICES.md.
package de.dtonal.sprachgarten.core.srs

import de.dtonal.sprachgarten.core.srs.FsrsScheduler.Companion.daysBetween
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Test cases of the reference implementation, one test per Python test of the same name.
 *
 * Differences to the original:
 * - Python uses `datetime.now()`; these tests use the fixed instant [NOW], so they are repeatable.
 * - Python seeds its global random generator; here the scheduler gets the value that Python's
 *   `random()` returns for that seed (seed 42: 0.6394267984578837, seed 12345: 0.41661987254534116).
 * - Python's `Scheduler()` defaults correspond to `FsrsSettings()`, not to [FsrsSettings.APP_DEFAULT].
 *
 * Not ported, because the Kotlin port has no counterpart: serialization to dict/JSON, `repr`,
 * card ids and review logs with card ids, time zone checks (an [Instant] is always UTC),
 * object equality of copies and the lazily loaded optimizer.
 */
class FsrsSchedulerReferenceTest {
    private fun scheduler(
        settings: FsrsSettings = FsrsSettings(),
        random: () -> Double = Random(0)::nextDouble,
    ) = FsrsScheduler(settings, random)

    private fun noFuzz(settings: FsrsSettings = FsrsSettings()) = scheduler(settings.copy(enableFuzzing = false))

    private fun intervalDays(card: FsrsCard) = daysBetween(card.lastReview!!, card.due)

    private fun reviewAtDue(
        scheduler: FsrsScheduler,
        card: FsrsCard,
        rating: Rating,
    ) = scheduler.review(card, rating, card.due)

    private fun assertDurationClose(
        expected: Duration,
        actual: Duration,
    ) = assertTrue("expected $expected, was $actual", abs(actual.minus(expected).seconds) <= 1)

    @Test
    fun test_review_card() {
        val scheduler = noFuzz()
        var card = FsrsCard.new(NOW)
        var reviewedAt = REVIEW_START

        val intervals = mutableListOf<Long>()
        for (rating in TEST_RATINGS_1) {
            card = scheduler.review(card, rating, reviewedAt)
            intervals += intervalDays(card)
            reviewedAt = card.due
        }

        assertEquals(listOf<Long>(0, 2, 11, 46, 163, 498, 0, 0, 2, 4, 7, 12, 21), intervals)
    }

    @Test
    fun test_repeated_correct_reviews() {
        val scheduler = noFuzz()
        var card = FsrsCard.new(NOW)

        for (i in 0 until 10) {
            card = scheduler.review(card, Rating.EASY, REVIEW_START.plusNanos(i * 1000L))
        }

        assertEquals(1.0, card.difficulty!!, 0.0)
    }

    @Test
    fun test_memo_state() {
        val scheduler = scheduler()
        val ratings = listOf(Rating.AGAIN, Rating.GOOD, Rating.GOOD, Rating.GOOD, Rating.GOOD, Rating.GOOD)
        val intervals = listOf(0L, 0L, 1L, 3L, 8L, 21L)

        var card = FsrsCard.new(NOW)
        var reviewedAt = REVIEW_START
        for ((rating, interval) in ratings.zip(intervals)) {
            reviewedAt += Duration.ofDays(interval)
            card = scheduler.review(card, rating, reviewedAt)
        }

        assertEquals(53.62691, card.stability!!, 1e-4)
        assertEquals(6.3574867, card.difficulty!!, 1e-4)
    }

    @Test
    fun test_repeat_default_arg() {
        val card = scheduler().review(FsrsCard.new(NOW), Rating.GOOD, NOW)

        // due in approx. 8-10 minutes
        assertTrue(Duration.between(NOW, card.due).seconds > 500)
    }

    @Test
    fun test_datetime() {
        val newCard = FsrsCard.new(NOW)
        // new cards are due immediately after creation
        assertTrue(!newCard.due.isAfter(NOW))

        val card = scheduler().review(newCard, Rating.GOOD, NOW)
        // the due time is not before the last review
        assertTrue(!card.due.isBefore(card.lastReview))
    }

    @Test
    fun test_custom_scheduler_args() {
        val scheduler = noFuzz(FsrsSettings(desiredRetention = 0.9, maximumIntervalDays = 36500))
        var card = FsrsCard.new(NOW)
        var now = REVIEW_START

        val intervals = mutableListOf<Long>()
        for (rating in TEST_RATINGS_1) {
            card = scheduler.review(card, rating, now)
            intervals += intervalDays(card)
            now = card.due
        }
        assertEquals(listOf<Long>(0, 2, 11, 46, 163, 498, 0, 0, 2, 4, 7, 12, 21), intervals)

        // a second scheduler keeps its custom settings
        val parameters2 =
            FsrsParameters(
                listOf(
                    0.1456,
                    0.4186,
                    1.1104,
                    4.1315,
                    5.2417,
                    1.3098,
                    0.8975,
                    0.0010,
                    1.5674,
                    0.0567,
                    0.9661,
                    2.0275,
                    0.1592,
                    0.2446,
                    1.5071,
                    0.2272,
                    2.8755,
                    1.234,
                    0.56789,
                    0.1437,
                    0.2,
                ),
            )
        val scheduler2 =
            FsrsScheduler(FsrsSettings(parameters = parameters2, desiredRetention = 0.85, maximumIntervalDays = 3650))

        assertEquals(parameters2, scheduler2.settings.parameters)
        assertEquals(0.85, scheduler2.settings.desiredRetention, 0.0)
        assertEquals(3650, scheduler2.settings.maximumIntervalDays)
    }

    @Test
    fun test_retrievability() {
        val scheduler = scheduler()
        var card = FsrsCard.new(NOW)

        // retrievability of a new card
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(0.0, scheduler.retrievability(card, NOW), 0.0)

        // retrievability of a learning card
        card = scheduler.review(card, Rating.GOOD, NOW)
        assertEquals(FsrsState.LEARNING, card.state)
        assertTrue(scheduler.retrievability(card, NOW) in 0.0..1.0)

        // retrievability of a review card
        card = scheduler.review(card, Rating.GOOD, NOW)
        assertEquals(FsrsState.REVIEW, card.state)
        assertTrue(scheduler.retrievability(card, NOW) in 0.0..1.0)

        // retrievability of a relearning card
        card = scheduler.review(card, Rating.AGAIN, NOW)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertTrue(scheduler.retrievability(card, NOW) in 0.0..1.0)
    }

    @Test
    fun test_good_learning_steps() {
        val scheduler = scheduler()
        val createdAt = NOW
        var card = FsrsCard.new(NOW)
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(0, card.step)

        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(1, card.step)
        // due in approx. 10 minutes (600 seconds)
        assertEquals(6L, (Duration.between(createdAt, card.due).seconds / 100.0).roundToLong())

        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.REVIEW, card.state)
        assertNull(card.step)
        // due in over a day
        assertTrue((Duration.between(createdAt, card.due).seconds / 3600.0).roundToLong() >= 24)
    }

    @Test
    fun test_again_learning_steps() {
        val card = reviewAtDue(scheduler(), FsrsCard.new(NOW), Rating.AGAIN)

        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(0, card.step)
        // due in approx. 1 minute (60 seconds)
        assertEquals(6L, (Duration.between(NOW, card.due).seconds / 10.0).roundToLong())
    }

    @Test
    fun test_hard_learning_steps() {
        val card = reviewAtDue(scheduler(), FsrsCard.new(NOW), Rating.HARD)

        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(0, card.step)
        // due in approx. 5.5 minutes (330 seconds)
        assertEquals(33L, (Duration.between(NOW, card.due).seconds / 10.0).roundToLong())
    }

    @Test
    fun test_easy_learning_steps() {
        val card = reviewAtDue(scheduler(), FsrsCard.new(NOW), Rating.EASY)

        assertEquals(FsrsState.REVIEW, card.state)
        assertNull(card.step)
        // due in at least 1 full day
        assertTrue((Duration.between(NOW, card.due).seconds / 86400.0).roundToLong() >= 1)
    }

    @Test
    fun test_review_state() {
        val scheduler = noFuzz()
        var card = FsrsCard.new(NOW)
        card = reviewAtDue(scheduler, card, Rating.GOOD)
        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.REVIEW, card.state)
        assertNull(card.step)

        var prevDue = card.due
        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.REVIEW, card.state)
        // due in at least 1 full day
        assertTrue((Duration.between(prevDue, card.due).seconds / 3600.0).roundToLong() >= 24)

        prevDue = card.due
        card = reviewAtDue(scheduler, card, Rating.AGAIN)
        assertEquals(FsrsState.RELEARNING, card.state)
        // due in 10 minutes
        assertEquals(10L, (Duration.between(prevDue, card.due).seconds / 60.0).roundToLong())
    }

    @Test
    fun test_relearning() {
        val scheduler = noFuzz()
        var card = FsrsCard.new(NOW)
        card = reviewAtDue(scheduler, card, Rating.GOOD)
        card = reviewAtDue(scheduler, card, Rating.GOOD)
        card = reviewAtDue(scheduler, card, Rating.GOOD)

        var prevDue = card.due
        card = reviewAtDue(scheduler, card, Rating.AGAIN)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)
        assertEquals(10L, (Duration.between(prevDue, card.due).seconds / 60.0).roundToLong())

        prevDue = card.due
        card = reviewAtDue(scheduler, card, Rating.AGAIN)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)
        assertEquals(10L, (Duration.between(prevDue, card.due).seconds / 60.0).roundToLong())

        prevDue = card.due
        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.REVIEW, card.state)
        assertNull(card.step)
        assertTrue((Duration.between(prevDue, card.due).seconds / 3600.0).roundToLong() >= 24)
    }

    @Test
    fun test_fuzz() {
        fun thirdInterval(randomValue: Double): Long {
            val scheduler = scheduler(random = { randomValue })
            var card = scheduler.review(FsrsCard.new(NOW), Rating.GOOD, NOW)
            card = reviewAtDue(scheduler, card, Rating.GOOD)
            val prevDue = card.due
            card = reviewAtDue(scheduler, card, Rating.GOOD)
            return daysBetween(prevDue, card.due)
        }

        // Python: random.seed(42)
        assertEquals(12L, thirdInterval(0.6394267984578837))
        // Python: random.seed(12345)
        assertEquals(11L, thirdInterval(0.41661987254534116))
    }

    @Test
    fun test_fuzzed_interval_edges() {
        // a 10-day interval has a fuzz range of 8 to 12 days, five days with equal chances
        for ((randomValue, expectedDays) in listOf(
            0.0 to 8,
            0.1999 to 8,
            0.2 to 9,
            0.7999 to 11,
            0.8 to 12,
            0.9999999 to 12,
        )) {
            assertEquals(expectedDays, scheduler(random = { randomValue }).fuzzedIntervalDays(10))
        }
    }

    @Test
    fun test_fuzzed_interval_stays_in_fuzz_range() {
        val scheduler = scheduler(random = Random(42)::nextDouble)

        // (interval, minIvl, maxIvl), as computed by the fuzz ranges
        for ((interval, minIvl, maxIvl) in listOf(
            Triple(3, 2, 4),
            Triple(10, 8, 12),
            Triple(30, 27, 33),
            Triple(100, 93, 107),
        )) {
            val fuzzedDays = (0 until 2000).map { scheduler.fuzzedIntervalDays(interval) }.toSet()
            assertEquals((minIvl..maxIvl).toSet(), fuzzedDays)
        }
    }

    @Test
    fun test_no_learning_steps() {
        val scheduler = scheduler(FsrsSettings(learningSteps = emptyList()))
        assertEquals(0, scheduler.settings.learningSteps.size)

        val card = scheduler.review(FsrsCard.new(NOW), Rating.AGAIN, NOW)

        assertEquals(FsrsState.REVIEW, card.state)
        assertTrue(intervalDays(card) >= 1)
    }

    @Test
    fun test_no_relearning_steps() {
        val scheduler = scheduler(FsrsSettings(relearningSteps = emptyList()))
        assertEquals(0, scheduler.settings.relearningSteps.size)

        var card = scheduler.review(FsrsCard.new(NOW), Rating.GOOD, NOW)
        assertEquals(FsrsState.LEARNING, card.state)
        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.REVIEW, card.state)
        card = reviewAtDue(scheduler, card, Rating.AGAIN)
        assertEquals(FsrsState.REVIEW, card.state)

        assertTrue(intervalDays(card) >= 1)
    }

    @Test
    fun test_one_card_multiple_schedulers() {
        val twoLearningSteps =
            scheduler(FsrsSettings(learningSteps = listOf(Duration.ofMinutes(1), Duration.ofMinutes(10))))
        val oneLearningStep = scheduler(FsrsSettings(learningSteps = listOf(Duration.ofMinutes(1))))
        val noLearningSteps = scheduler(FsrsSettings(learningSteps = emptyList()))
        val twoRelearningSteps =
            scheduler(FsrsSettings(relearningSteps = listOf(Duration.ofMinutes(1), Duration.ofMinutes(10))))
        val oneRelearningStep = scheduler(FsrsSettings(relearningSteps = listOf(Duration.ofMinutes(1))))
        val noRelearningSteps = scheduler(FsrsSettings(relearningSteps = emptyList()))

        var card = FsrsCard.new(NOW)

        // learning state
        card = twoLearningSteps.review(card, Rating.GOOD, NOW)
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(1, card.step)

        card = oneLearningStep.review(card, Rating.AGAIN, NOW)
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(0, card.step)

        card = noLearningSteps.review(card, Rating.HARD, NOW)
        assertEquals(FsrsState.REVIEW, card.state)
        assertNull(card.step)

        // relearning state
        card = twoRelearningSteps.review(card, Rating.AGAIN, NOW)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)

        card = twoRelearningSteps.review(card, Rating.GOOD, NOW)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(1, card.step)

        card = oneRelearningStep.review(card, Rating.AGAIN, NOW)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)

        card = noRelearningSteps.review(card, Rating.HARD, NOW)
        assertEquals(FsrsState.REVIEW, card.state)
        assertNull(card.step)
    }

    @Test
    fun test_maximum_interval() {
        val scheduler = scheduler(FsrsSettings(maximumIntervalDays = 100))
        var card = FsrsCard.new(NOW)

        for (rating in listOf(Rating.EASY, Rating.GOOD, Rating.EASY, Rating.GOOD)) {
            card = reviewAtDue(scheduler, card, rating)
            assertTrue(intervalDays(card) <= scheduler.settings.maximumIntervalDays)
        }
    }

    @Test
    fun test_stability_lower_bound() {
        val scheduler = scheduler()
        var card = FsrsCard.new(NOW)

        repeat(1000) {
            card = scheduler.review(card, Rating.AGAIN, card.due + Duration.ofDays(1))
            assertTrue(card.stability!! >= FsrsParameters.STABILITY_MIN)
        }
    }

    @Test
    fun test_same_day_hard_review_does_not_decrease_stability() {
        val scheduler = scheduler(FsrsSettings(learningSteps = emptyList()))
        val reviewedAt = Instant.parse("2026-01-01T00:00:00Z")
        var card = scheduler.review(FsrsCard.new(reviewedAt), Rating.GOOD, reviewedAt)
        val previousStability = card.stability

        card = scheduler.review(card, Rating.HARD, reviewedAt + Duration.ofMinutes(1))

        assertEquals(previousStability, card.stability)
    }

    @Test
    fun test_scheduler_parameter_validation() {
        val defaults = FsrsParameters.DEFAULT.weights

        // valid parameters work
        FsrsParameters(defaults)

        fun withChanges(vararg changes: Pair<Int, Double>) =
            defaults.toMutableList().apply {
                changes.forEach { (i, v) ->
                    this[i] =
                        v
                }
            }

        assertThrows(IllegalArgumentException::class.java) { FsrsParameters(withChanges(6 to 100.0)) }
        assertThrows(IllegalArgumentException::class.java) { FsrsParameters(withChanges(10 to -42.0)) }
        assertThrows(IllegalArgumentException::class.java) { FsrsParameters(withChanges(0 to 0.0, 3 to 101.0)) }
        assertThrows(IllegalArgumentException::class.java) { FsrsParameters(emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { FsrsParameters(defaults.dropLast(1)) }
        assertThrows(IllegalArgumentException::class.java) { FsrsParameters(defaults + listOf(1.0, 2.0, 3.0)) }
    }

    @Test
    fun test_learning_card_rate_hard_one_learning_step() {
        val firstStep = Duration.ofMinutes(10)
        val scheduler = scheduler(FsrsSettings(learningSteps = listOf(firstStep)))
        val card = FsrsCard.new(NOW)
        val initialDue = card.due

        val reviewed = reviewAtDue(scheduler, card, Rating.HARD)

        assertEquals(FsrsState.LEARNING, reviewed.state)
        assertDurationClose(firstStep.multipliedBy(3).dividedBy(2), Duration.between(initialDue, reviewed.due))
    }

    @Test
    fun test_learning_card_rate_hard_second_learning_step() {
        val firstStep = Duration.ofMinutes(1)
        val secondStep = Duration.ofMinutes(10)
        val scheduler = scheduler(FsrsSettings(learningSteps = listOf(firstStep, secondStep)))
        var card = FsrsCard.new(NOW)
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(0, card.step)

        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(1, card.step)
        val dueAfterFirstReview = card.due

        card = scheduler.review(card, Rating.HARD, dueAfterFirstReview)
        assertEquals(FsrsState.LEARNING, card.state)
        assertEquals(1, card.step)
        assertDurationClose(secondStep, Duration.between(dueAfterFirstReview, card.due))
    }

    @Test
    fun test_long_term_stability_learning_state() {
        val scheduler = scheduler()
        var card = FsrsCard.new(NOW)
        assertEquals(FsrsState.LEARNING, card.state)

        card = reviewAtDue(scheduler, card, Rating.EASY)
        assertEquals(FsrsState.REVIEW, card.state)

        card = reviewAtDue(scheduler, card, Rating.AGAIN)
        assertEquals(FsrsState.RELEARNING, card.state)

        // a full day after its next due date
        card = scheduler.review(card, Rating.GOOD, card.due + Duration.ofDays(1))
        assertEquals(FsrsState.REVIEW, card.state)
    }

    @Test
    fun test_relearning_card_rate_hard_one_relearning_step() {
        val firstStep = Duration.ofMinutes(10)
        val scheduler = scheduler(FsrsSettings(relearningSteps = listOf(firstStep)))
        var card = reviewAtDue(scheduler, FsrsCard.new(NOW), Rating.EASY)
        assertEquals(FsrsState.REVIEW, card.state)

        card = reviewAtDue(scheduler, card, Rating.AGAIN)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)

        val prevDue = card.due
        card = scheduler.review(card, Rating.HARD, prevDue)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)
        assertDurationClose(firstStep.multipliedBy(3).dividedBy(2), Duration.between(prevDue, card.due))
    }

    @Test
    fun test_relearning_card_rate_hard_two_relearning_steps() {
        val firstStep = Duration.ofMinutes(1)
        val secondStep = Duration.ofMinutes(10)
        val scheduler = scheduler(FsrsSettings(relearningSteps = listOf(firstStep, secondStep)))
        var card = reviewAtDue(scheduler, FsrsCard.new(NOW), Rating.EASY)
        assertEquals(FsrsState.REVIEW, card.state)

        card = reviewAtDue(scheduler, card, Rating.AGAIN)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)

        var prevDue = card.due
        card = scheduler.review(card, Rating.HARD, prevDue)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(0, card.step)
        assertDurationClose((firstStep + secondStep).dividedBy(2), Duration.between(prevDue, card.due))

        card = reviewAtDue(scheduler, card, Rating.GOOD)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(1, card.step)

        prevDue = card.due
        card = scheduler.review(card, Rating.HARD, prevDue)
        assertEquals(FsrsState.RELEARNING, card.state)
        assertEquals(1, card.step)
        assertDurationClose(secondStep, Duration.between(prevDue, card.due))

        card = scheduler.review(card, Rating.EASY, prevDue)
        assertEquals(FsrsState.REVIEW, card.state)
        assertNull(card.step)
    }

    private fun reviewHistory(scheduler: FsrsScheduler): Pair<FsrsCard, List<FsrsReview>> {
        var card = FsrsCard.new(NOW)
        val reviews = mutableListOf<FsrsReview>()
        for (rating in TEST_RATINGS_1) {
            val reviewedAt = card.due
            card = scheduler.review(card, rating, reviewedAt)
            reviews += FsrsReview(rating, reviewedAt)
        }
        return card to reviews
    }

    @Test
    fun test_reschedule_card_same_scheduler() {
        val scheduler = noFuzz()
        val (card, reviews) = reviewHistory(scheduler)

        // the order of the reviews does not matter
        val rescheduled = scheduler.reschedule(card, reviews.reversed())

        assertEquals(card, rescheduled)
    }

    @Test
    fun test_reschedule_card_different_parameters() {
        val (card, reviews) = reviewHistory(noFuzz())
        val differentParameters =
            FsrsParameters(
                listOf(
                    0.12340357383516173,
                    1.2931,
                    2.397673571899466,
                    8.2956,
                    6.686820427099132,
                    0.45021679958387956,
                    3.077875127553957,
                    0.053520395733247045,
                    1.6539992229052127,
                    0.1466206769107436,
                    0.6300772488850335,
                    1.611965002575047,
                    0.012840136810798864,
                    0.34853762746216305,
                    1.8878958285806287,
                    0.8546376191171063,
                    1.8729,
                    0.6748536823468675,
                    0.20451266082721842,
                    0.22622814695113844,
                    0.46030603398979064,
                ),
            )
        assertNotEquals(FsrsParameters.DEFAULT, differentParameters)

        val rescheduled = scheduler(FsrsSettings(parameters = differentParameters)).reschedule(card, reviews)

        assertEquals(card.state, rescheduled.state)
        assertEquals(card.step, rescheduled.step)
        assertNotEquals(card.stability, rescheduled.stability)
        assertNotEquals(card.difficulty, rescheduled.difficulty)
        assertEquals(card.lastReview, rescheduled.lastReview)
        assertNotEquals(card.due, rescheduled.due)
    }

    @Test
    fun test_reschedule_card_different_desired_retention() {
        val (card, reviews) = reviewHistory(noFuzz())

        val rescheduled = scheduler(FsrsSettings(desiredRetention = 0.8)).reschedule(card, reviews)

        assertEquals(card.state, rescheduled.state)
        assertEquals(card.step, rescheduled.step)
        assertEquals(card.stability, rescheduled.stability)
        assertEquals(card.difficulty, rescheduled.difficulty)
        assertEquals(card.lastReview, rescheduled.lastReview)
        assertTrue(card.due.isBefore(rescheduled.due))
    }

    @Test
    fun test_reschedule_card_different_learning_steps() {
        val (card, reviews) = reviewHistory(noFuzz())
        val differentSteps = List(reviews.size) { Duration.ofMinutes(1) }

        val rescheduled = scheduler(FsrsSettings(learningSteps = differentSteps)).reschedule(card, reviews)

        assertNotEquals(card.state, rescheduled.state)
        assertNotEquals(card.step, rescheduled.step)
        assertEquals(card.stability, rescheduled.stability)
        assertEquals(card.difficulty, rescheduled.difficulty)
        assertEquals(card.lastReview, rescheduled.lastReview)
        assertTrue(card.due.isAfter(rescheduled.due))
    }

    private companion object {
        val NOW: Instant = Instant.parse("2026-12-03T10:00:00Z")
        val REVIEW_START: Instant = Instant.parse("2022-11-29T12:30:00Z")

        val TEST_RATINGS_1 =
            listOf(
                Rating.GOOD,
                Rating.GOOD,
                Rating.GOOD,
                Rating.GOOD,
                Rating.GOOD,
                Rating.GOOD,
                Rating.AGAIN,
                Rating.AGAIN,
                Rating.GOOD,
                Rating.GOOD,
                Rating.GOOD,
                Rating.GOOD,
                Rating.GOOD,
            )
    }
}
