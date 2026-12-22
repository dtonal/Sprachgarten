package de.dtonal.sprachgarten.core.model

import de.dtonal.sprachgarten.core.srs.Rating
import java.time.Instant

/**
 * One answered exercise in the answer log (doc-4 R12, doc-8 S8, doc-11 G14.5).
 *
 * The log is append-only. It is the basis for tuning the rules and for optimizing the FSRS
 * parameters later (doc-3 E10), so it records every answer, including repetitions in a session.
 *
 * The learning subject is the grammar unit [unitId] if set, otherwise the entry [entryId]
 * (doc-11 G14.1). At least one of the two is set. The fields from [unitId] on were added with
 * `rulesVersion` 3 and are null for answers logged before.
 *
 * @property id database id, 0 before the record is stored; increases with every answer
 * @property entryId lexicon entry that was practised; for a unit only if a word was practised
 * @property sessionId session the answer belongs to, null outside a session
 * @property exerciseStage stage of the exercise that was graded (doc-4 R2, stage 2 without speech
 *   output is shown like stage 1 but graded as stage 2; doc-11 G9.2, a unit stage without material
 *   is shown like the stage below)
 * @property sentenceIndex index of the sentence in its source, see [sentenceSource]; before
 *   `rulesVersion` 3 always an example of [entryId] (stage 4)
 * @property input raw typed input or the chosen option as shown
 * @property categories deviations of a [AnswerResult.NEAR_MISS]; from `rulesVersion` 3 also what
 *   went wrong in a [AnswerResult.WRONG] (doc-11 G14.5); empty otherwise
 * @property responseTimeMillis time from showing the exercise to the answer
 * @property rating FSRS rating, null if FSRS was not updated (doc-4 R3, doc-11 G10.2)
 * @property stageBefore ladder stage before the answer, null on first contact
 * @property stabilityAfter FSRS stability in days after the answer, null if FSRS was not updated
 * @property rulesVersion `rulesVersion` of the ladder rules that graded the answer (doc-4 R11)
 * @property contact number of the contact for [ExerciseOccasion.NEW_WORD] and
 *   [ExerciseOccasion.NEW_UNIT], from 1
 * @property listeningMode stage 2 only: heard, or shown like stage 1 without a voice or with the
 *   sound switched off (SG-51); null for other stages and for answers logged before it was recorded
 * @property unitId grammar unit that was practised (doc-11 G14.5)
 * @property exerciseKind kind of exercise (doc-11 G14.5)
 * @property sentenceSource where the sentence at [sentenceIndex] comes from, null without sentence
 * @property expectedCell cell of the expected form, e.g. `indef.1sg` (doc-11 G15.1)
 * @property givenCell chosen or typed cell for [AnswerCategory.FORM_CONFUSION] and
 *   [AnswerCategory.AGREEMENT_CONFUSION]
 */
data class AnswerRecord(
    val id: Long = 0,
    val entryId: String?,
    val sessionId: Long?,
    val answeredAt: Instant,
    val exerciseStage: Int,
    val sentenceIndex: Int?,
    val input: String,
    val result: AnswerResult,
    val categories: Set<AnswerCategory>,
    val responseTimeMillis: Long,
    val rating: Rating?,
    val stageBefore: Int?,
    val stageAfter: Int,
    val stabilityAfter: Double?,
    val rulesVersion: Int,
    val occasion: ExerciseOccasion,
    val contact: Int?,
    val listeningMode: ListeningMode?,
    val unitId: String? = null,
    val exerciseKind: ExerciseKind? = null,
    val aiSentence: AiSentenceRef? = null,
    val sentenceSource: SentenceSource? = null,
    val expectedCell: String? = null,
    val givenCell: String? = null,
) {
    init {
        require(entryId != null || unitId != null) { "An answer belongs to an entry or a unit." }
        require(entryId?.isNotEmpty() ?: true) { "Use null, not an empty entry id." }
    }
}

data class AiSentenceRef(
    val contentId: String,
    val requestId: Long,
)
