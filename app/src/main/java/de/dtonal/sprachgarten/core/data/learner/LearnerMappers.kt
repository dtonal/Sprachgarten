package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionRecord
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

internal fun AnswerLogEntity.toModel() =
    AnswerRecord(
        id = id,
        entryId = entryId,
        sessionId = sessionId,
        answeredAt = answeredAt,
        exerciseStage = exerciseStage,
        sentenceIndex = sentenceIndex,
        input = input,
        result = result,
        nearMissCategories = nearMissCategories,
        responseTimeMillis = responseTimeMillis,
        rating = rating,
        stageBefore = stageBefore,
        stageAfter = stageAfter,
        stabilityAfter = stabilityAfter,
        rulesVersion = rulesVersion,
        occasion = occasion,
        newWordContact = newWordContact,
        listeningMode = listeningMode,
    )

internal fun AnswerRecord.toEntity() =
    AnswerLogEntity(
        id = id,
        entryId = entryId,
        sessionId = sessionId,
        answeredAt = answeredAt,
        exerciseStage = exerciseStage,
        sentenceIndex = sentenceIndex,
        input = input,
        result = result,
        nearMissCategories = nearMissCategories,
        responseTimeMillis = responseTimeMillis,
        rating = rating,
        stageBefore = stageBefore,
        stageAfter = stageAfter,
        stabilityAfter = stabilityAfter,
        rulesVersion = rulesVersion,
        occasion = occasion,
        newWordContact = newWordContact,
        listeningMode = listeningMode,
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
