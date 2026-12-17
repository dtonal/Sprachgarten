package de.dtonal.sprachgarten.core.model

import de.dtonal.sprachgarten.core.srs.Rating
import java.time.Instant

/**
 * One answered exercise in the answer log (doc-4 R12, doc-8 S8).
 *
 * The log is append-only. It is the basis for tuning the rules and for optimizing the FSRS
 * parameters later (doc-3 E10), so it records every answer, including repetitions in a session.
 *
 * @property id database id, 0 before the record is stored; increases with every answer
 * @property sessionId session the answer belongs to, null outside a session
 * @property exerciseStage stage of the exercise that was graded (doc-4 R2, stage 2 without speech
 *   output is shown like stage 1 but graded as stage 2)
 * @property sentenceIndex stage 4 only: index of the example sentence in the lexicon entry
 * @property input raw typed input or the chosen option as shown
 * @property nearMissCategories deviations of a [AnswerResult.NEAR_MISS], empty otherwise
 * @property responseTimeMillis time from showing the exercise to the answer
 * @property rating FSRS rating, null for [AnswerResult.OTHER_MATCHING_WORD] (doc-4 R3)
 * @property stageBefore ladder stage before the answer, null on first contact
 * @property stabilityAfter FSRS stability in days after the answer, null if FSRS was not updated
 * @property rulesVersion `rulesVersion` of the ladder rules that graded the answer (doc-4 R11)
 * @property newWordContact number of the contact for [ExerciseOccasion.NEW_WORD], from 1
 * @property listeningMode stage 2 only: heard, or shown like stage 1 without a voice or with the
 *   sound switched off (SG-51); null for other stages and for answers logged before it was recorded
 */
data class AnswerRecord(
    val id: Long = 0,
    val entryId: String,
    val sessionId: Long?,
    val answeredAt: Instant,
    val exerciseStage: Int,
    val sentenceIndex: Int?,
    val input: String,
    val result: AnswerResult,
    val nearMissCategories: Set<NearMissCategory>,
    val responseTimeMillis: Long,
    val rating: Rating?,
    val stageBefore: Int?,
    val stageAfter: Int,
    val stabilityAfter: Double?,
    val rulesVersion: Int,
    val occasion: ExerciseOccasion,
    val newWordContact: Int?,
    val listeningMode: ListeningMode?,
)
