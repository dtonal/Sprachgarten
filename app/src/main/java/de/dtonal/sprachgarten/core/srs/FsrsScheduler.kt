// Ported from py-fsrs v6.3.4 (https://github.com/open-spaced-repetition/py-fsrs),
// Copyright (c) 2022 Open Spaced Repetition, MIT License. See THIRD_PARTY_NOTICES.md.
package de.dtonal.sprachgarten.core.srs

import java.time.Duration
import java.time.Instant
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

/**
 * FSRS-6 scheduler (doc-3 E10), a port of `fsrs.scheduler.Scheduler` from py-fsrs v6.3.4.
 *
 * Reviews on the same day as the previous review update the card through short-term stability
 * (w17..w19), so repeated answers within one session are graded normally (doc-8 S5.5).
 *
 * Rounding follows Python: `round()` rounds half to even (kotlin.math.round) and `timedelta.days` floors.
 *
 * @param random source of uniformly distributed values in [0, 1) for interval fuzzing
 */
class FsrsScheduler(
    val settings: FsrsSettings = FsrsSettings.APP_DEFAULT,
    private val random: () -> Double = { kotlin.random.Random.nextDouble() },
) {
    private val w = settings.parameters
    private val decay = -w[20]
    private val factor = 0.9.pow(1 / decay) - 1

    /** Probability of recalling [card] at [now]; 0 for a card that was never reviewed. */
    fun retrievability(
        card: FsrsCard,
        now: Instant,
    ): Double {
        val lastReview = card.lastReview ?: return 0.0
        val stability = card.stability ?: return 0.0
        val elapsedDays = max(0L, daysBetween(lastReview, now))
        return (1 + factor * elapsedDays / stability).pow(decay)
    }

    /** Applies one answer with [rating] at [reviewedAt] and returns the updated card. */
    fun review(
        card: FsrsCard,
        rating: Rating,
        reviewedAt: Instant,
    ): FsrsCard {
        val daysSinceLastReview = card.lastReview?.let { daysBetween(it, reviewedAt) }
        val stability = card.stability
        val difficulty = card.difficulty

        val newStability: Double
        val newDifficulty: Double
        if (stability == null || difficulty == null) {
            check(card.state == FsrsState.LEARNING) { "A card in ${card.state} needs stability and difficulty." }
            newStability = initialStability(rating)
            newDifficulty = initialDifficulty(rating, clamp = true)
        } else {
            newStability =
                if (daysSinceLastReview != null && daysSinceLastReview < 1) {
                    shortTermStability(stability, rating)
                } else {
                    nextStability(difficulty, stability, retrievability(card, reviewedAt), rating)
                }
            newDifficulty = nextDifficulty(difficulty, rating)
        }

        val next =
            when (card.state) {
                FsrsState.LEARNING -> {
                    stepTransition(FsrsState.LEARNING, settings.learningSteps, card, rating, newStability)
                }

                FsrsState.RELEARNING -> {
                    stepTransition(FsrsState.RELEARNING, settings.relearningSteps, card, rating, newStability)
                }

                FsrsState.REVIEW -> {
                    reviewTransition(rating, newStability)
                }
            }

        val interval =
            if (settings.enableFuzzing && next.state == FsrsState.REVIEW) {
                Duration.ofDays(fuzzedIntervalDays(next.interval.toDays().toInt()).toLong())
            } else {
                next.interval
            }

        return FsrsCard(
            state = next.state,
            step = next.step,
            stability = newStability,
            difficulty = newDifficulty,
            due = reviewedAt + interval,
            lastReview = reviewedAt,
        )
    }

    /**
     * Recomputes [card] from its full answer history with these settings, e.g. after the
     * parameters were optimized. The order of [reviews] does not matter.
     */
    fun reschedule(
        card: FsrsCard,
        reviews: List<FsrsReview>,
    ): FsrsCard =
        reviews
            .sortedBy { it.reviewedAt }
            .fold(FsrsCard.new(card.due)) { current, review -> review(current, review.rating, review.reviewedAt) }

    /**
     * A card in review whose memory state comes from another app (SG-81.2, doc-4 R2.1): due one
     * interval after [lastReview], without fuzzing, or at [dueAt] if given.
     */
    fun takenOver(
        stability: Double,
        difficulty: Double,
        lastReview: Instant,
        dueAt: Instant? = null,
    ): FsrsCard {
        val clamped = clampStability(stability)
        return FsrsCard(
            state = FsrsState.REVIEW,
            step = null,
            stability = clamped,
            difficulty = clampDifficulty(difficulty),
            due = dueAt ?: lastReview.plus(Duration.ofDays(nextIntervalDays(clamped).toLong())),
            lastReview = lastReview,
        )
    }

    /**
     * Estimated memory state of a card scheduled with SM-2 (doc-4 R2.1), as `memory_state_from_sm2`
     * in the FSRS reference implementation fsrs-rs: the stability follows from the interval at which
     * SM-2 expects [sm2Retention], the difficulty from the ease factor. Lapses are not counted on
     * their own, because SM-2 already lowered the ease with each of them.
     *
     * @param easeFactor SM-2 ease as a factor, e.g. 2.5 for 250 %
     * @return stability in days and difficulty between 1 and 10
     */
    fun memoryStateFromSm2(
        easeFactor: Double,
        intervalDays: Double,
        sm2Retention: Double = SM2_RETENTION,
    ): Pair<Double, Double> {
        val stability = max(intervalDays, FsrsParameters.STABILITY_MIN) * factor / (sm2Retention.pow(1 / decay) - 1)
        val difficulty =
            11 - (easeFactor - 1) / (exp(w[8]) * stability.pow(-w[9]) * (exp((1 - sm2Retention) * w[10]) - 1))
        return stability to clampDifficulty(difficulty)
    }

    private data class Transition(
        val state: FsrsState,
        val step: Int?,
        val interval: Duration,
    )

    private fun toReview(stability: Double) =
        Transition(FsrsState.REVIEW, null, Duration.ofDays(nextIntervalDays(stability).toLong()))

    private fun stepTransition(
        state: FsrsState,
        steps: List<Duration>,
        card: FsrsCard,
        rating: Rating,
        stability: Double,
    ): Transition {
        val step = checkNotNull(card.step) { "A card in $state needs a step." }
        // The first case also covers a card scheduled earlier with more steps than [steps] has now.
        if (steps.isEmpty() || (step >= steps.size && rating != Rating.AGAIN)) {
            return toReview(stability)
        }
        return when (rating) {
            Rating.AGAIN -> {
                Transition(state, 0, steps[0])
            }

            Rating.HARD -> {
                val interval =
                    when {
                        step == 0 && steps.size == 1 -> steps[0].multipliedBy(3).dividedBy(2)
                        step == 0 -> (steps[0] + steps[1]).dividedBy(2)
                        else -> steps[step]
                    }
                Transition(state, step, interval)
            }

            Rating.GOOD -> {
                if (step + 1 ==
                    steps.size
                ) {
                    toReview(stability)
                } else {
                    Transition(state, step + 1, steps[step + 1])
                }
            }

            Rating.EASY -> {
                toReview(stability)
            }
        }
    }

    private fun reviewTransition(
        rating: Rating,
        stability: Double,
    ): Transition =
        if (rating == Rating.AGAIN && settings.relearningSteps.isNotEmpty()) {
            Transition(FsrsState.RELEARNING, 0, settings.relearningSteps[0])
        } else {
            toReview(stability)
        }

    private fun clampDifficulty(difficulty: Double) = difficulty.coerceIn(MIN_DIFFICULTY, MAX_DIFFICULTY)

    private fun clampStability(stability: Double) = max(stability, FsrsParameters.STABILITY_MIN)

    private fun initialStability(rating: Rating) = clampStability(w[rating.value - 1])

    private fun initialDifficulty(
        rating: Rating,
        clamp: Boolean,
    ): Double {
        val difficulty = w[4] - exp(w[5] * (rating.value - 1)) + 1
        return if (clamp) clampDifficulty(difficulty) else difficulty
    }

    private fun nextIntervalDays(stability: Double): Int {
        val interval = (stability / factor) * (settings.desiredRetention.pow(1 / decay) - 1)
        return round(interval).toInt().coerceIn(1, settings.maximumIntervalDays)
    }

    private fun shortTermStability(
        stability: Double,
        rating: Rating,
    ): Double {
        var increase = exp(w[17] * (rating.value - 3 + w[18])) * stability.pow(-w[19])
        if (rating != Rating.AGAIN) {
            increase = max(increase, 1.0)
        }
        return clampStability(stability * increase)
    }

    private fun nextDifficulty(
        difficulty: Double,
        rating: Rating,
    ): Double {
        val deltaDifficulty = -(w[6] * (rating.value - 3))
        val dampedDifficulty = difficulty + (10.0 - difficulty) * deltaDifficulty / 9.0
        val meanReverted = w[7] * initialDifficulty(Rating.EASY, clamp = false) + (1 - w[7]) * dampedDifficulty
        return clampDifficulty(meanReverted)
    }

    private fun nextStability(
        difficulty: Double,
        stability: Double,
        retrievability: Double,
        rating: Rating,
    ): Double {
        val next =
            if (rating == Rating.AGAIN) {
                nextForgetStability(difficulty, stability, retrievability)
            } else {
                nextRecallStability(difficulty, stability, retrievability, rating)
            }
        return clampStability(next)
    }

    private fun nextForgetStability(
        difficulty: Double,
        stability: Double,
        retrievability: Double,
    ): Double {
        val longTerm =
            w[11] * difficulty.pow(-w[12]) * ((stability + 1).pow(w[13]) - 1) * exp((1 - retrievability) * w[14])
        val shortTerm = stability / exp(w[17] * w[18])
        return min(longTerm, shortTerm)
    }

    private fun nextRecallStability(
        difficulty: Double,
        stability: Double,
        retrievability: Double,
        rating: Rating,
    ): Double {
        val hardPenalty = if (rating == Rating.HARD) w[15] else 1.0
        val easyBonus = if (rating == Rating.EASY) w[16] else 1.0
        return stability *
            (
                1 +
                    exp(w[8]) *
                    (11 - difficulty) *
                    stability.pow(-w[9]) *
                    (exp((1 - retrievability) * w[10]) - 1) *
                    hardPenalty *
                    easyBonus
            )
    }

    /** Spreads an interval of 3 days or more randomly over a few days around it. */
    internal fun fuzzedIntervalDays(intervalDays: Int): Int {
        if (intervalDays < 2.5) return intervalDays

        var delta = 1.0
        for (range in FUZZ_RANGES) {
            delta += range.factor * max(min(intervalDays.toDouble(), range.end) - range.start, 0.0)
        }
        var minIvl = round(intervalDays - delta).toInt()
        var maxIvl = round(intervalDays + delta).toInt()
        minIvl = max(2, minIvl)
        maxIvl = min(maxIvl, settings.maximumIntervalDays)
        minIvl = min(minIvl, maxIvl)

        // random() is in [0, 1), so flooring gives each day from minIvl to maxIvl the same chance.
        val fuzzed = floor(random() * (maxIvl - minIvl + 1) + minIvl).toInt()
        return min(fuzzed, settings.maximumIntervalDays)
    }

    private data class FuzzRange(
        val start: Double,
        val end: Double,
        val factor: Double,
    )

    companion object {
        /** Retention SM-2 is assumed to reach at the end of an interval (fsrs-rs, `memory_state_from_sm2`). */
        const val SM2_RETENTION = 0.9

        const val MIN_DIFFICULTY = 1.0
        const val MAX_DIFFICULTY = 10.0

        private val FUZZ_RANGES =
            listOf(
                FuzzRange(2.5, 7.0, 0.15),
                FuzzRange(7.0, 20.0, 0.1),
                FuzzRange(20.0, Double.POSITIVE_INFINITY, 0.05),
            )

        private const val SECONDS_PER_DAY = 86_400L

        /** Whole days from [from] to [to], floored like Python's `timedelta.days`. */
        internal fun daysBetween(
            from: Instant,
            to: Instant,
        ): Long = Math.floorDiv(Duration.between(from, to).seconds, SECONDS_PER_DAY)
    }
}
