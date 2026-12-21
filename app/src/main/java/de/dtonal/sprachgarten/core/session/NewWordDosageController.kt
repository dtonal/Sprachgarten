package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.NewWordDosage
import java.time.Instant
import javax.inject.Inject

/** Accuracy of the recent answers (doc-8 S4.1) and the new-word controller (S4.2). */
class NewWordDosageController
    @Inject
    constructor(
        private val rules: SessionRules,
    ) {
        /**
         * Whether [answer] counts for the accuracy: every answer except the first contact with an
         * entry, "kenne ich schon" and "anderes passendes Wort" (S4.1).
         */
        fun isEvaluable(answer: AnswerRecord): Boolean =
            answer.occasion != ExerciseOccasion.CHECK && answer.stageBefore != null &&
                answer.result != AnswerResult.KNOWN_ALREADY &&
                answer.result != AnswerResult.OTHER_MATCHING_WORD

        fun isHit(answer: AnswerRecord): Boolean =
            answer.result == AnswerResult.CORRECT ||
                (answer.result == AnswerResult.NEAR_MISS && rules.nearMissCountsAsHit)

        /** The evaluable answers among [latestAnswers] (newest first) that make up the accuracy window. */
        fun window(latestAnswers: List<AnswerRecord>): List<AnswerRecord> =
            latestAnswers.filter(::isEvaluable).take(rules.accuracyWindowAnswers)

        /** Share of hits in the accuracy window, or null without evaluable answers. */
        fun accuracy(latestAnswers: List<AnswerRecord>): Double? {
            val window = window(latestAnswers)
            return if (window.isEmpty()) null else window.count(::isHit).toDouble() / window.size
        }

        /**
         * Adjusts the stored controller [current] (null before the first session) once when a session
         * is planned at [now]. [latestAnswers] are the newest answers, newest first, enough to fill
         * the accuracy window if there are that many.
         *
         * The value changes only with at least `accuracyMinAnswers` evaluable answers in the window
         * and at least `minAnswersBetweenAdjustments` of them newer than the last adjustment. An
         * evaluation inside the target band also counts as an adjustment, so several sessions in a row
         * never judge the same answers twice.
         */
        fun adjust(
            current: NewWordDosage?,
            latestAnswers: List<AnswerRecord>,
            now: Instant,
        ): NewWordDosage {
            val base =
                (current ?: NewWordDosage(rules.newWordsPer10MinStart, null, null)).let {
                    it.copy(
                        newWordsPer10Min =
                            it.newWordsPer10Min.coerceIn(
                                rules.newWordsPer10MinMin,
                                rules.newWordsPer10MinMax,
                            ),
                    )
                }
            val window = window(latestAnswers)
            if (window.size < rules.accuracyMinAnswers) return base

            val lastId = base.lastAdjustmentAnswerId
            val newSinceLast = if (lastId == null) window.size else window.count { it.id > lastId }
            if (newSinceLast < rules.minAnswersBetweenAdjustments) return base

            val accuracy = window.count(::isHit).toDouble() / window.size
            val change =
                when {
                    accuracy >= rules.accuracyRaiseThreshold -> rules.newWordsAdjustStep
                    accuracy < rules.accuracyLowerThreshold -> -rules.newWordsAdjustStep
                    else -> 0
                }
            return NewWordDosage(
                newWordsPer10Min =
                    (base.newWordsPer10Min + change).coerceIn(
                        rules.newWordsPer10MinMin,
                        rules.newWordsPer10MinMax,
                    ),
                lastAdjustedAt = now,
                lastAdjustmentAnswerId = window.maxOf { it.id },
            )
        }
    }
