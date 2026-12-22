package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.model.AiSentenceRef
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.ExerciseKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.SentenceSource
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import java.time.Instant
import javax.inject.Inject

/**
 * One graded answer to an exercise of a grammar unit, as the exercise screens report it
 * (doc-11 G14.5).
 *
 * @property exerciseStage stage the exercise was graded as (doc-11 G9.2: shown like the stage below
 *   if the stage has no material)
 * @property entryId the word that was practised, if any; the answer never changes its progress
 *   (doc-11 G14.1)
 * @property sentenceIndex index of the sentence in [sentenceSource], null without sentence
 * @property contact number of the contact for [ExerciseOccasion.NEW_UNIT], from 1
 */
data class GivenUnitAnswer(
    val unitId: String,
    val ladder: UnitLadder,
    val exerciseStage: Int,
    val exerciseKind: ExerciseKind,
    val entryId: String?,
    val sentenceSource: SentenceSource?,
    val sentenceIndex: Int?,
    val expectedCell: String?,
    val input: String,
    val grade: Grade,
    val responseTimeMillis: Long,
    val answeredAt: Instant,
    val sessionId: Long?,
    val occasion: ExerciseOccasion,
    val contact: Int?,
    val aiSentence: AiSentenceRef? = null,
) {
    init {
        require((sentenceSource == SentenceSource.AI_SENTENCE) == (aiSentence != null))
        require((sentenceSource != null && aiSentence == null) == (sentenceIndex != null))
        require((occasion == ExerciseOccasion.NEW_UNIT) == (contact != null)) {
            "Exactly new units carry a contact number: $occasion $contact"
        }
    }
}

/**
 * Processes the intro card, answers and checks of grammar units: applies [UnitLadderPolicy] and
 * stores the new progress together with the answer log in one transaction (doc-11 G8, G10, G14).
 * Every answer changes exactly the progress of its unit (doc-11 G14.1).
 */
class UnitAnswerRecorder
    @Inject
    constructor(
        private val repository: UnitProgressRepository,
        private val policy: UnitLadderPolicy,
        private val rules: LadderRules,
    ) {
        /** "Verstanden, üben" on the intro card of [unitId] (doc-11 G10.1). */
        suspend fun unlock(
            unitId: String,
            at: Instant,
        ): UnitProgress = policy.unlock(unitId, at).also { repository.unlock(it) }

        /**
         * Records [answer] to an unlocked unit. [isLaterLearningDay] tells whether the answer lies on
         * a later learning day than the unlock (doc-11 G8); `core.session` decides it with
         * `unitSettledMinLearningDays`.
         */
        suspend fun record(
            answer: GivenUnitAnswer,
            isLaterLearningDay: (unlockedAt: Instant, answeredAt: Instant) -> Boolean,
        ): Pair<AnswerRecord, UnitProgress> {
            require(answer.occasion != ExerciseOccasion.CHECK) { "Checks are recorded with recordCheck." }
            val before = checkNotNull(repository.progress(answer.unitId)) { "Unit ${answer.unitId} is not unlocked." }
            val update =
                policy.apply(
                    progress = before,
                    ladder = answer.ladder,
                    result = answer.grade.result,
                    answeredAt = answer.answeredAt,
                    onLaterLearningDay = isLaterLearningDay(before.unlockedAt, answer.answeredAt),
                )
            val record = answer.toRecord(update, stageBefore = before.stage, decides = true)
            return repository.recordAnswers(update.progress, listOf(record)).single() to update.progress
        }

        /**
         * Records a decided check of "kenne ich schon" (doc-11 G10.2) for a unit that is not unlocked:
         * one answer per stage, all right or nearly right (passed), or ending with the first wrong one
         * (failed). Only the last answer, which decides the check, carries the FSRS rating; every
         * answer carries the resulting stage.
         */
        suspend fun recordCheck(answers: List<GivenUnitAnswer>): Pair<List<AnswerRecord>, UnitProgress> {
            require(answers.isNotEmpty()) { "A check has at least one answer." }
            val first = answers.first()
            require(answers.all { it.unitId == first.unitId && it.ladder == first.ladder }) { "Answers of one unit." }
            require(answers.all { it.occasion == ExerciseOccasion.CHECK }) { "Check answers have occasion CHECK." }
            check(repository.progress(first.unitId) == null) { "Unit ${first.unitId} is already unlocked." }
            val wrong = answers.indexOfFirst { it.grade.result !in PASSING }
            val passed = wrong < 0
            require(if (passed) answers.size == policy.checkLength(first.ladder) else wrong == answers.lastIndex) {
                "A check is decided by all its exercises or by its first wrong answer."
            }
            val update = policy.applyCheck(first.unitId, first.ladder, passed, answers.last().answeredAt)
            val records =
                answers.mapIndexed { index, answer ->
                    answer.toRecord(update, stageBefore = null, decides = index == answers.lastIndex)
                }
            return repository.recordAnswers(update.progress, records) to update.progress
        }

        private fun GivenUnitAnswer.toRecord(
            update: UnitLadderPolicy.Update,
            stageBefore: Int?,
            decides: Boolean,
        ) = AnswerRecord(
            entryId = entryId,
            sessionId = sessionId,
            answeredAt = answeredAt,
            exerciseStage = exerciseStage,
            sentenceIndex = sentenceIndex,
            input = input,
            result = grade.result,
            categories = grade.categories,
            responseTimeMillis = responseTimeMillis,
            rating = update.rating.takeIf { decides },
            stageBefore = stageBefore,
            stageAfter = update.progress.stage,
            stabilityAfter =
                update.progress.card.stability
                    .takeIf { decides },
            rulesVersion = rules.rulesVersion,
            occasion = occasion,
            contact = contact,
            listeningMode = null,
            unitId = unitId,
            exerciseKind = exerciseKind,
            sentenceSource = sentenceSource,
            aiSentence = aiSentence,
            expectedCell = expectedCell,
            givenCell = grade.givenCell,
        )

        private companion object {
            val PASSING = setOf(AnswerResult.CORRECT, AnswerResult.NEAR_MISS)
        }
    }
