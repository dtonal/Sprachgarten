package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AiSentenceRef
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionRecord
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.srs.FsrsCard

internal fun EntryProgressEntity.toModel() =
    EntryProgress(
        entryId = entryId,
        stage = stage,
        status = status,
        card =
            FsrsCard(
                state = fsrsState,
                step = fsrsStep,
                stability = stability,
                difficulty = difficulty,
                due = dueAt,
                lastReview = lastReviewAt,
            ),
    )

internal fun EntryProgress.toEntity() =
    EntryProgressEntity(
        entryId = entryId,
        stage = stage,
        status = status,
        fsrsState = card.state,
        fsrsStep = card.step,
        stability = card.stability,
        difficulty = card.difficulty,
        dueAt = card.due,
        lastReviewAt = card.lastReview,
    )

internal fun UnitProgressEntity.toModel() =
    UnitProgress(
        unitId = unitId,
        stage = stage,
        status = status,
        card =
            FsrsCard(
                state = fsrsState,
                step = fsrsStep,
                stability = stability,
                difficulty = difficulty,
                due = dueAt,
                lastReview = lastReviewAt,
            ),
        unlockedAt = unlockedAt,
        settledAt = settledAt,
    )

internal fun UnitProgress.toEntity() =
    UnitProgressEntity(
        unitId = unitId,
        stage = stage,
        status = status,
        fsrsState = card.state,
        fsrsStep = card.step,
        stability = card.stability,
        difficulty = card.difficulty,
        dueAt = card.due,
        lastReviewAt = card.lastReview,
        unlockedAt = unlockedAt,
        settledAt = settledAt,
    )

/** Stored in `answer_log.entry_id` for an answer without an entry (see [AnswerLogEntity]). */
private const val NO_ENTRY = ""

internal fun AnswerLogEntity.toModel() =
    AnswerRecord(
        id = id,
        entryId = entryId.takeUnless { it == NO_ENTRY },
        sessionId = sessionId,
        answeredAt = answeredAt,
        exerciseStage = exerciseStage,
        sentenceIndex = sentenceIndex,
        input = input,
        result = result,
        categories = categories,
        responseTimeMillis = responseTimeMillis,
        rating = rating,
        stageBefore = stageBefore,
        stageAfter = stageAfter,
        stabilityAfter = stabilityAfter,
        rulesVersion = rulesVersion,
        occasion = occasion,
        contact = contact,
        listeningMode = listeningMode,
        unitId = unitId,
        exerciseKind = exerciseKind,
        sentenceSource = sentenceSource,
        aiSentence = aiContentId?.let { AiSentenceRef(it, checkNotNull(aiRequestId)) },
        expectedCell = expectedCell,
        givenCell = givenCell,
    )

internal fun AnswerRecord.toEntity() =
    AnswerLogEntity(
        id = id,
        entryId = entryId ?: NO_ENTRY,
        sessionId = sessionId,
        answeredAt = answeredAt,
        exerciseStage = exerciseStage,
        sentenceIndex = sentenceIndex,
        input = input,
        result = result,
        categories = categories,
        responseTimeMillis = responseTimeMillis,
        rating = rating,
        stageBefore = stageBefore,
        stageAfter = stageAfter,
        stabilityAfter = stabilityAfter,
        rulesVersion = rulesVersion,
        occasion = occasion,
        contact = contact,
        listeningMode = listeningMode,
        unitId = unitId,
        exerciseKind = exerciseKind,
        sentenceSource = sentenceSource,
        aiContentId = aiSentence?.contentId,
        aiRequestId = aiSentence?.requestId,
        expectedCell = expectedCell,
        givenCell = givenCell,
    )

internal fun SessionEntity.toModel() =
    SessionRecord(
        id = id,
        startedAt = startedAt,
        endedAt = endedAt,
        budgetMinutes = budgetMinutes,
        activeMillis = activeMillis,
        endReason = endReason,
        plannedDueCount = plannedDueCount,
        unplannedDueCount = unplannedDueCount,
        plannedNewWords = plannedNewWords,
        newWordsPer10MinBefore = newWordsPer10MinBefore,
        newWordsPer10MinAfter = newWordsPer10MinAfter,
        sessionRulesVersion = sessionRulesVersion,
        newUnits = newUnits,
        unitChecks = unitChecks,
        passedUnitChecks = passedUnitChecks,
    )

internal fun SessionRecord.toEntity() =
    SessionEntity(
        id = id,
        startedAt = startedAt,
        endedAt = endedAt,
        budgetMinutes = budgetMinutes,
        activeMillis = activeMillis,
        endReason = endReason,
        plannedDueCount = plannedDueCount,
        unplannedDueCount = unplannedDueCount,
        plannedNewWords = plannedNewWords,
        newWordsPer10MinBefore = newWordsPer10MinBefore,
        newWordsPer10MinAfter = newWordsPer10MinAfter,
        sessionRulesVersion = sessionRulesVersion,
        newUnits = newUnits,
        unitChecks = unitChecks,
        passedUnitChecks = passedUnitChecks,
    )

internal fun NewWordDosageEntity.toModel() =
    NewWordDosage(
        newWordsPer10Min = newWordsPer10Min,
        lastAdjustedAt = lastAdjustedAt,
        lastAdjustmentAnswerId = lastAdjustmentAnswerId,
    )

internal fun NewWordDosage.toEntity() =
    NewWordDosageEntity(
        newWordsPer10Min = newWordsPer10Min,
        lastAdjustedAt = lastAdjustedAt,
        lastAdjustmentAnswerId = lastAdjustmentAnswerId,
    )
