package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.Rating
import java.time.Instant
import javax.inject.Inject

/**
 * What the intro card, an answer or a check does to the progress of a grammar unit (doc-11 G8,
 * G9.1, G10). Pure logic without storage; [UnitAnswerRecorder] stores the result.
 */
class UnitLadderPolicy
    @Inject
    constructor(
        private val rules: LadderRules,
        private val scheduler: FsrsScheduler,
    ) {
        /** Result of an answer or a check. [rating] is the FSRS rating that was applied. */
        data class Update(
            val progress: UnitProgress,
            val rating: Rating,
        )

        /** Final stage of the [ladder] (doc-11 G9.1): 2 for contrast, 3 otherwise. */
        fun finalStage(ladder: UnitLadder): Int =
            if (ladder == UnitLadder.CONTRAST) rules.unitFinalStageContrast else rules.unitFinalStage

        /**
         * Progress after "Verstanden, üben" on the intro card (doc-11 G10.1): stage 1, in training,
         * FSRS without a rating until the first answer.
         */
        fun unlock(
            unitId: String,
            at: Instant,
        ): UnitProgress =
            UnitProgress(
                unitId = unitId,
                stage = rules.minStage,
                status = LearningStatus.IN_TRAINING,
                card = FsrsCard.new(at),
                unlockedAt = at,
            )

        /**
         * Applies [result] of an exercise of the unlocked unit to [progress] (doc-11 G9.1, doc-4 R2, R3,
         * R5). [onLaterLearningDay] says whether [answeredAt] lies on a later learning day than the
         * unlock, as `core.session` counts it (`unitSettledMinLearningDays`); a correct answer there
         * on the final stage lets the unit arrive (doc-11 G8).
         */
        fun apply(
            progress: UnitProgress,
            ladder: UnitLadder,
            result: AnswerResult,
            answeredAt: Instant,
            onLaterLearningDay: Boolean,
        ): Update {
            val finalStage = finalStage(ladder)
            val stageBefore = rules.effectiveStage(progress.stage, finalStage)
            val (stage, rating) =
                when (result) {
                    AnswerResult.CORRECT -> {
                        stageBefore + rules.stepsUpOnCorrect to rules.ratingCorrect
                    }

                    AnswerResult.NEAR_MISS -> {
                        stageBefore + rules.stepsUpOnNearMiss to rules.ratingNearMiss
                    }

                    AnswerResult.WRONG -> {
                        stageBefore - rules.stepsDownOnWrong to rules.ratingWrong
                    }

                    AnswerResult.OTHER_MATCHING_WORD, AnswerResult.KNOWN_ALREADY -> {
                        throw IllegalArgumentException("$result does not occur in a unit (doc-11 G14).")
                    }
                }
            val newStage = stage.coerceIn(rules.minStage, finalStage)
            val arrives = result == AnswerResult.CORRECT && newStage == finalStage && onLaterLearningDay
            return update(
                progress = progress,
                stage = newStage,
                finalStage = finalStage,
                rating = rating,
                answeredAt = answeredAt,
                settledAt = progress.settledAt ?: answeredAt.takeIf { arrives },
            )
        }

        /**
         * Progress after the check of "kenne ich schon" (doc-11 G10.2), decided by its last answer at
         * [answeredAt]. Passed: final stage, Easy, arrived at once. Failed: stage 1, Again.
         */
        fun applyCheck(
            unitId: String,
            ladder: UnitLadder,
            passed: Boolean,
            answeredAt: Instant,
        ): Update {
            val finalStage = finalStage(ladder)
            val unlocked = unlock(unitId, answeredAt)
            return if (passed) {
                update(unlocked, finalStage, finalStage, rules.unitRatingKnownAlready, answeredAt, answeredAt)
            } else {
                update(unlocked, rules.minStage, finalStage, rules.unitRatingCheckFailed, answeredAt, null)
            }
        }

        /** Number of exercises in a check: one per stage of the [ladder] (doc-11 G10.2). */
        fun checkLength(ladder: UnitLadder): Int = finalStage(ladder) - rules.minStage + 1

        private fun update(
            progress: UnitProgress,
            stage: Int,
            finalStage: Int,
            rating: Rating,
            answeredAt: Instant,
            settledAt: Instant?,
        ): Update {
            val card = scheduler.review(progress.card, rating, answeredAt)
            val stable = (card.stability ?: 0.0) >= rules.masteredMinStabilityDays
            val status =
                when {
                    progress.status == LearningStatus.IGNORED -> LearningStatus.IGNORED
                    stage == finalStage && stable -> LearningStatus.MASTERED
                    else -> LearningStatus.IN_TRAINING
                }
            return Update(progress.copy(stage = stage, status = status, card = card, settledAt = settledAt), rating)
        }
    }
