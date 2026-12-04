package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.Rating
import java.time.Instant
import javax.inject.Inject

/**
 * What one graded answer does to the progress of an entry (doc-4 R2–R5): ladder stage, FSRS rating
 * and state, and status. Pure logic without storage; [AnswerRecorder] stores the result.
 */
class LadderPolicy
    @Inject
    constructor(
        private val rules: LadderRules,
        private val scheduler: FsrsScheduler,
    ) {
        /** Result of applying one answer. [rating] is null when FSRS was not updated (R3). */
        data class Update(
            val progress: EntryProgress,
            val rating: Rating?,
        )

        /**
         * Applies [result] to [progress] (null on first contact, status "unknown") of entry [entryId]
         * whose final stage is [finalStage] (R2, see [ExerciseRules.finalStage]).
         */
        fun apply(
            entryId: String,
            progress: EntryProgress?,
            result: AnswerResult,
            finalStage: Int,
            answeredAt: Instant,
        ): Update {
            require(finalStage in rules.minStage..rules.maxStage) { "finalStage $finalStage is not a valid stage." }
            require(
                progress == null || progress.entryId == entryId,
            ) { "Progress of ${progress?.entryId}, not $entryId." }
            when (result) {
                AnswerResult.KNOWN_ALREADY -> {
                    require(progress == null) { "\"Known already\" is only offered on first contact (R4)." }
                }

                AnswerResult.OTHER_MATCHING_WORD -> {
                    requireNotNull(progress) { "Another matching word comes from stage 3, so progress exists." }
                }

                else -> {
                    Unit
                }
            }

            // A lexicon update can lower the final stage (no usable sentence left); never stay above it.
            val stageBefore = progress?.stage?.coerceIn(rules.minStage, finalStage) ?: rules.minStage
            val stage =
                when (result) {
                    AnswerResult.CORRECT -> stageBefore + rules.stepsUpOnCorrect
                    AnswerResult.NEAR_MISS -> stageBefore + rules.stepsUpOnNearMiss
                    AnswerResult.WRONG -> stageBefore - rules.stepsDownOnWrong
                    AnswerResult.OTHER_MATCHING_WORD -> stageBefore
                    AnswerResult.KNOWN_ALREADY -> rules.knownAlreadyStage
                }.coerceIn(rules.minStage, finalStage)

            val rating = rating(result)
            val cardBefore = progress?.card ?: FsrsCard.new(answeredAt)
            val card = if (rating == null) cardBefore else scheduler.review(cardBefore, rating, answeredAt)

            val stable = (card.stability ?: 0.0) >= rules.masteredMinStabilityDays
            val status =
                when {
                    progress?.status == LearningStatus.IGNORED -> LearningStatus.IGNORED
                    stage == finalStage && stable -> LearningStatus.MASTERED
                    else -> LearningStatus.IN_TRAINING
                }

            val updated = EntryProgress(entryId = entryId, stage = stage, status = status, card = card)
            return Update(updated, rating)
        }

        /** FSRS rating for [result] (R3); null for another matching word, which leaves FSRS unchanged. */
        fun rating(result: AnswerResult): Rating? =
            when (result) {
                AnswerResult.CORRECT -> rules.ratingCorrect
                AnswerResult.NEAR_MISS -> rules.ratingNearMiss
                AnswerResult.WRONG -> rules.ratingWrong
                AnswerResult.KNOWN_ALREADY -> rules.ratingKnownAlready
                AnswerResult.OTHER_MATCHING_WORD -> null
            }
    }
