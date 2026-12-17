package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.SessionRecord
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsState
import de.dtonal.sprachgarten.core.srs.Rating
import java.time.Instant

/** Fixed point in time with millisecond precision, the precision the learner database stores. */
internal val T0: Instant = Instant.parse("2026-12-03T10:00:00.123Z")

internal fun progress(
    entryId: String,
    due: Instant = T0,
    status: LearningStatus = LearningStatus.IN_TRAINING,
    stage: Int = 2,
) = EntryProgress(
    entryId = entryId,
    stage = stage,
    status = status,
    card =
        FsrsCard(
            state = FsrsState.REVIEW,
            step = null,
            stability = 3.17,
            difficulty = 5.28,
            due = due,
            lastReview = T0.minusSeconds(3_600),
        ),
)

internal fun answer(
    entryId: String,
    answeredAt: Instant = T0,
    sessionId: Long? = null,
    result: AnswerResult = AnswerResult.CORRECT,
    rating: Rating? = Rating.GOOD,
) = AnswerRecord(
    entryId = entryId,
    sessionId = sessionId,
    answeredAt = answeredAt,
    exerciseStage = 1,
    sentenceIndex = null,
    input = "das Haus",
    result = result,
    nearMissCategories = emptySet(),
    responseTimeMillis = 2_345,
    rating = rating,
    stageBefore = 1,
    stageAfter = 2,
    stabilityAfter = 3.17,
    rulesVersion = 1,
    occasion = ExerciseOccasion.DUE,
    newWordContact = null,
    listeningMode = null,
)

internal fun session(startedAt: Instant = T0) =
    SessionRecord(
        startedAt = startedAt,
        endedAt = null,
        budgetMinutes = 10,
        activeMillis = null,
        endReason = null,
        plannedDueCount = 12,
        unplannedDueCount = 0,
        plannedNewWords = 5,
        newWordsPer10MinBefore = 5,
        newWordsPer10MinAfter = 6,
        sessionRulesVersion = 1,
    )
