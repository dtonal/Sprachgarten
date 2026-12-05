package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.AnswerLogRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.NewWordDosageRepository
import de.dtonal.sprachgarten.core.data.learner.SessionRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.model.SessionRecord
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import kotlin.random.Random

/**
 * Starts and ends sessions (doc-8): collects the current learning state, adjusts the new-word
 * controller (S4.2), plans the session (S1–S4, S7) and records it (S8). A session that ended is
 * never resumed; the next one is planned anew from the current state (S6). Call [start] only while
 * no session of this app process runs: it closes every session without a recorded end.
 */
class SessionStarter
    @Inject
    constructor(
        private val progressRepository: LearningProgressRepository,
        private val answerLog: AnswerLogRepository,
        private val lexicon: LexiconRepository,
        private val dosageRepository: NewWordDosageRepository,
        private val sessionRepository: SessionRepository,
        private val controller: NewWordDosageController,
        private val planner: SessionPlanner,
        private val scheduler: FsrsScheduler,
        private val rules: SessionRules,
        private val clock: Clock,
    ) {
        /**
         * Plans and records a session of [budgetMinutes] for [language], the language code of the
         * lexicon (`es`, doc-7 F1).
         */
        suspend fun start(
            language: String,
            budgetMinutes: Int,
            random: Random = Random.Default,
        ): TrainingSession {
            require(budgetMinutes in rules.sessionBudgetsMinutes) { "Budget $budgetMinutes is not offered." }
            closeUnfinished()
            val now = clock.instant()

            val dosageBefore = dosageRepository.get()
            val dosage = controller.adjust(dosageBefore, recentAnswers(), now)
            if (dosage != dosageBefore) dosageRepository.save(dosage)

            val plan = planner.plan(planningInput(language, budgetMinutes, dosage.newWordsPer10Min, now))
            val record =
                sessionRepository.start(
                    SessionRecord(
                        startedAt = now,
                        endedAt = null,
                        budgetMinutes = budgetMinutes,
                        activeMillis = null,
                        endReason = null,
                        plannedDueCount = plan.plannedDueCount,
                        unplannedDueCount = plan.unplannedDueCount,
                        plannedNewWords = plan.plannedNewWords,
                        newWordsPer10MinBefore = dosageBefore?.newWordsPer10Min ?: rules.newWordsPer10MinStart,
                        newWordsPer10MinAfter = dosage.newWordsPer10Min,
                        sessionRulesVersion = rules.sessionRulesVersion,
                    ),
                )
            return TrainingSession(record.id, budgetMinutes, plan, rules, random)
        }

        /** Records the end of [session] with its [reason] and [activeMillis] (S6, S8). */
        suspend fun finish(
            session: TrainingSession,
            reason: SessionEndReason,
            activeMillis: Long,
        ) {
            session.end(reason)
            val record =
                checkNotNull(sessionRepository.get(session.sessionId)) { "Session ${session.sessionId} is not stored." }
            sessionRepository.update(
                record.copy(endedAt = clock.instant(), activeMillis = activeMillis, endReason = session.endReason),
            )
        }

        /**
         * Records an end for sessions whose app process was killed before (S6, S8). The system ending
         * the app counts like a timeout in the background (S6). The session ended with its last
         * stored answer, or at its start without one; its active time is unknown and stays empty.
         */
        private suspend fun closeUnfinished() {
            for (record in sessionRepository.unfinished()) {
                val lastAnswer = answerLog.forSession(record.id).maxOfOrNull { it.answeredAt }
                sessionRepository.update(
                    record.copy(
                        endedAt = lastAnswer ?: record.startedAt,
                        endReason = SessionEndReason.BACKGROUND_TIMEOUT,
                    ),
                )
            }
        }

        private suspend fun planningInput(
            language: String,
            budgetMinutes: Int,
            newWordsPer10Min: Int,
            now: Instant,
        ): PlanningInput {
            // Only active entries of this language; deprecated, missing and foreign ids are skipped (S2.1).
            val activeByRank = lexicon.entriesByRank(language).map { it.id }
            val active = activeByRank.toSet()
            val progress = progressRepository.allProgress().associateBy { it.entryId }

            val dayStart = LearningDay.start(now, clock.zone, rules.dayStartHour)
            val today = answerLog.since(dayStart)
            val answeredToday = today.mapTo(mutableSetOf()) { it.entryId }

            val learned = progress.values.filter { it.entryId in active && it.status != LearningStatus.IGNORED }
            val (due, notDue) = learned.partition { !it.card.due.isAfter(now) }
            return PlanningInput(
                budgetMinutes = budgetMinutes,
                due = due.map { it.toPlanningEntry(now) },
                notDue = notDue.filter { it.entryId !in answeredToday }.map { it.toPlanningEntry(now) },
                unknownByRank = activeByRank.filter { it !in progress },
                newWordsPer10Min = newWordsPer10Min,
                newWordsToday = today.count(::isNewWordOfTheDay),
            )
        }

        /** The newest answers, newest first, enough to fill the accuracy window if there are that many (S4.1). */
        private suspend fun recentAnswers(): List<AnswerRecord> {
            var limit = rules.accuracyWindowAnswers * 2
            while (true) {
                val answers = answerLog.latest(limit)
                if (answers.size < limit || answers.count(controller::isEvaluable) >= rules.accuracyWindowAnswers) {
                    return answers
                }
                limit *= 2
            }
        }

        private fun EntryProgress.toPlanningEntry(now: Instant) =
            PlanningEntry(entryId, stage, scheduler.retrievability(card, now))

        private companion object {
            /** Every first contact counts as a new word of the day, except "kenne ich schon" (S4.3). */
            fun isNewWordOfTheDay(answer: AnswerRecord): Boolean =
                answer.stageBefore == null && answer.result != AnswerResult.KNOWN_ALREADY
        }
    }
