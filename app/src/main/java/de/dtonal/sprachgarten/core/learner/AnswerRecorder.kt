package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.model.AiSentenceRef
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.model.SentenceSource
import java.time.Instant
import javax.inject.Inject

/** One graded answer as the exercise screens report it. */
data class GivenAnswer(
    val entryId: String,
    /** Final stage of the entry, from [ExerciseRules.finalStage]. */
    val finalStage: Int,
    /** Stage the exercise was graded as; stage 2 without speech output is shown like stage 1 (R2). */
    val exerciseStage: Int,
    /** Stage 4 only: index of the sentence in the entry's examples. */
    val sentenceIndex: Int?,
    /** Raw typed input or the chosen option as shown. */
    val input: String,
    val grade: Grade,
    val responseTimeMillis: Long,
    val answeredAt: Instant,
    val sessionId: Long?,
    val occasion: ExerciseOccasion,
    val newWordContact: Int?,
    /** Stage 2 only: how the exercise was presented (R2, SG-51); null for other stages. */
    val listeningMode: ListeningMode?,
    val aiSentence: AiSentenceRef? = null,
)

/**
 * Processes one answer of the word ladder: applies the ladder rules and stores the new progress together with the
 * answer log entry in one transaction (doc-4 R12, doc-8 S6).
 */
class AnswerRecorder
    @Inject
    constructor(
        private val progressRepository: LearningProgressRepository,
        private val policy: LadderPolicy,
        private val rules: LadderRules,
    ) {
        /** Returns the stored log entry and the new progress of the entry. */
        suspend fun record(answer: GivenAnswer): Pair<AnswerRecord, EntryProgress> {
            val before = progressRepository.progress(answer.entryId)
            val update = policy.apply(answer.entryId, before, answer.grade.result, answer.finalStage, answer.answeredAt)
            val record =
                AnswerRecord(
                    entryId = answer.entryId,
                    sessionId = answer.sessionId,
                    answeredAt = answer.answeredAt,
                    exerciseStage = answer.exerciseStage,
                    sentenceIndex = answer.sentenceIndex,
                    input = answer.input,
                    result = answer.grade.result,
                    categories = answer.grade.categories,
                    responseTimeMillis = answer.responseTimeMillis,
                    rating = update.rating,
                    stageBefore = before?.stage,
                    stageAfter = update.progress.stage,
                    stabilityAfter = update.progress.card.stability,
                    rulesVersion = rules.rulesVersion,
                    occasion = answer.occasion,
                    contact = answer.newWordContact,
                    listeningMode = answer.listeningMode,
                    exerciseKind =
                        if (answer.exerciseStage <=
                            CHOICE_MAX_STAGE
                        ) {
                            ExerciseKind.CHOICE
                        } else {
                            ExerciseKind.TYPING
                        },
                    aiSentence = answer.aiSentence,
                    sentenceSource =
                        if (answer.aiSentence !=
                            null
                        ) {
                            SentenceSource.AI_SENTENCE
                        } else {
                            answer.sentenceIndex?.let { SentenceSource.ENTRY_EXAMPLE }
                        },
                    givenCell = answer.grade.givenCell,
                )
            return progressRepository.recordAnswer(update.progress, record) to update.progress
        }

        private companion object {
            /** Stages 1 and 2 choose a meaning, stages 3 and 4 are typed (doc-4 R2). */
            const val CHOICE_MAX_STAGE = 2
        }
    }
