// Ported from py-fsrs v6.3.4 (https://github.com/open-spaced-repetition/py-fsrs),
// Copyright (c) 2022 Open Spaced Repetition, MIT License. See THIRD_PARTY_NOTICES.md.
package de.dtonal.sprachgarten.core.srs

import java.time.Duration

/**
 * Configuration of [FsrsScheduler]. The defaults match the defaults of py-fsrs v6.3.4.
 *
 * @property desiredRetention target probability of recalling a card when it is due
 * @property learningSteps fixed short intervals for new cards; empty means none
 * @property relearningSteps fixed short intervals after a lapse; empty means none
 * @property maximumIntervalDays upper limit for the interval of a card in review
 * @property enableFuzzing spread review intervals of 3 days and more by a few days
 */
data class FsrsSettings(
    val parameters: FsrsParameters = FsrsParameters.DEFAULT,
    val desiredRetention: Double = 0.9,
    val learningSteps: List<Duration> = listOf(Duration.ofMinutes(1), Duration.ofMinutes(10)),
    val relearningSteps: List<Duration> = listOf(Duration.ofMinutes(10)),
    val maximumIntervalDays: Int = 36500,
    val enableFuzzing: Boolean = true,
) {
    init {
        require(desiredRetention > 0.0 && desiredRetention < 1.0) { "desiredRetention must be in (0, 1)." }
        require(maximumIntervalDays >= 1) { "maximumIntervalDays must be at least 1." }
    }

    companion object {
        /**
         * Settings used by the app: default weights and retention, but no learning or relearning
         * steps. Repeating an entry within a session is planned by core.session (doc-8 S5.5); FSRS
         * handles those same-day answers through short-term stability.
         */
        val APP_DEFAULT = FsrsSettings(learningSteps = emptyList(), relearningSteps = emptyList())
    }
}
