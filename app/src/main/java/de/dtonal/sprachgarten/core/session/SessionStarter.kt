package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.AnswerLogRepository
import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.NewWordDosageRepository
import de.dtonal.sprachgarten.core.data.learner.SessionRepository
import de.dtonal.sprachgarten.core.data.learner.UnitProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.UnitLadderPolicy
import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.model.SessionRecord
import de.dtonal.sprachgarten.core.model.UnitLadder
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
        private val unitProgress: UnitProgressRepository,
        private val ladder: UnitLadderPolicy,
        private val vocabulary: TrainingVocabulary = TrainingVocabulary { TrainingWords() },
        private val holds: EntryHoldRepository = EntryHoldRepository.NONE,
    ) {
        /**
         * Plans and records a session of [budgetMinutes] for [language], the language code of the
         * lexicon (`es`, doc-7 F1).
         */
        suspend fun start(
            language: String,
            budgetMinutes: Int,
            random: Random = Random.Default,
            supportedLadders: Set<UnitLadder> = UnitLadder.entries.toSet(),
        ): TrainingSession {
            require(budgetMinutes in rules.sessionBudgetsMinutes) { "Budget $budgetMinutes is not offered." }
            closeUnfinished()
            val now = clock.instant()

            val dosageBefore = dosageRepository.get()
            val recent = recentAnswers()
            val enough = controller.window(recent).size >= rules.accuracyMinAnswers
            val accuracy = if (enough) controller.accuracy(recent) else null
            val dosage = controller.adjust(dosageBefore, recent, now)
            if (dosage != dosageBefore) dosageRepository.save(dosage)

            val words = if (language == "es") vocabulary.load() else TrainingWords()
            val input =
                planningInput(words, language, budgetMinutes, dosage.newWordsPer10Min, now, supportedLadders, accuracy)
            val plan = planner.plan(input)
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
            val plannedIds = (plan.exercises + plan.pullForward).mapTo(mutableSetOf()) { it.entryId }
            plannedIds += plan.reserveNewWords
            return TrainingSession(
                record.id,
                budgetMinutes,
                plan,
                rules,
                random,
                words.personal.filterKeys {
                    it in
                        plannedIds
                },
            )
        }

        /** Callback for UnitAnswerRecorder.record, using local learning dates even across DST. */
        fun isLaterLearningDay(
            unlockedAt: Instant,
            answeredAt: Instant,
        ): Boolean {
            val threshold = learningDate(unlockedAt).plusDays(rules.unitSettledMinLearningDays.toLong())
            return !learningDate(answeredAt).isBefore(threshold)
        }

        private fun learningDate(at: Instant) =
            LearningDay.start(at, clock.zone, rules.dayStartHour).atZone(clock.zone).toLocalDate()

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
                record.copy(
                    newUnits = session.newUnits,
                    unitChecks = session.unitChecks,
                    passedUnitChecks = session.passedUnitChecks,
                    endedAt = clock.instant(),
                    activeMillis = activeMillis,
                    endReason = session.endReason,
                ),
            )
        }

        /**
         * Records an end for sessions whose app process was killed before (S6, S8). The system ending
         * the app counts like a timeout in the background (S6). The session ended with its last
         * stored answer, or at its start without one; its active time is unknown and stays empty.
         */
        private suspend fun closeUnfinished() {
            for (record in sessionRepository.unfinished()) {
                val answers = answerLog.forSession(record.id)
                val lastAnswer = answers.maxOfOrNull { it.answeredAt }
                val checks = answers.filter { it.occasion == ExerciseOccasion.CHECK && it.rating != null }
                val passed = checks.count { it.result != AnswerResult.WRONG }
                // Unlocking via the card has no answer log entry. Only one session runs at a time.
                val unlocked = unitProgress.allProgress().count { it.unlockedAt >= record.startedAt }
                sessionRepository.update(
                    record.copy(
                        endedAt = lastAnswer ?: record.startedAt,
                        newUnits = (unlocked - passed).coerceAtLeast(0),
                        unitChecks = checks.size,
                        passedUnitChecks = passed,
                        endReason = SessionEndReason.BACKGROUND_TIMEOUT,
                    ),
                )
            }
        }

        private suspend fun planningInput(
            words: TrainingWords,
            language: String,
            budgetMinutes: Int,
            newWordsPer10Min: Int,
            now: Instant,
            supportedLadders: Set<UnitLadder>,
            accuracy: Double?,
        ): PlanningInput {
            // Only active entries of this language; deprecated, missing and foreign ids are skipped (S2.1).
            val entries = lexicon.entriesByRank(language)
            val activeByRank = entries.map { it.id }
            val active = activeByRank.toSet() + words.personal.keys
            val progress = progressRepository.allProgress().associateBy { it.entryId }

            val dayStart = LearningDay.start(now, clock.zone, rules.dayStartHour)
            val today = answerLog.since(dayStart)
            val answeredToday = today.filter { it.unitId == null }.mapTo(mutableSetOf()) { it.entryId }

            val learned = progress.values.filter { it.entryId in active && it.status != LearningStatus.IGNORED }
            // Paused and blocked words leave the vocabulary training only; grammar still counts them (S2.3).
            val held = holds.heldIds(now)
            val (due, notDue) = learned.filter { it.entryId !in held }.partition { !it.card.due.isAfter(now) }
            val units = lexicon.grammarUnits(language).associateBy { it.id }
            val states = if (units.isEmpty()) emptyList() else unitProgress.allProgress().filter { it.unitId in units }
            val answeredUnits = today.mapNotNull { it.unitId }.toSet()
            val passedToday =
                today
                    .filter {
                        it.occasion == ExerciseOccasion.CHECK && it.rating != null && it.result != AnswerResult.WRONG
                    }.map { it.unitId }
                    .toSet()
            val reviews =
                states.filter { it.status != LearningStatus.IGNORED }.map {
                    val risk = scheduler.retrievability(it.card, now)
                    PlanningEntry(it.unitId, it.stage, risk, units.getValue(it.unitId)) to it.card.due
                }
            val (dueUnits, laterUnits) =
                reviews.filter { it.first.unit?.ladder in supportedLadders }.partition {
                    it.second <=
                        now
                }
            val grammar =
                if (states.size == units.size) {
                    null
                } else {
                    UnitPlanning(
                        units.values.toList(),
                        states,
                        learned
                            .filter { it.entryId !in words.personal && it.stage >= rules.unitKnownWordMinStage }
                            .map { it.entryId }
                            .toSet(),
                        entries,
                        lexicon.formTables(activeByRank),
                        units.keys.associateWith { lexicon.unitSentences(it) },
                        states.count { it.unlockedAt >= dayStart && it.unitId !in passedToday },
                        accuracy,
                        ladder::finalStage,
                        ladder::checkLength,
                        supportedLadders,
                    )
                }
            return PlanningInput(
                grammar = grammar,
                budgetMinutes = budgetMinutes,
                due = due.map { it.toPlanningEntry(now) } + dueUnits.map { it.first },
                notDue =
                    notDue.filter { it.entryId !in answeredToday }.map { it.toPlanningEntry(now) } +
                        laterUnits.map { it.first }.filter { it.entryId !in answeredUnits },
                unknownByRank = words.candidates(entries, progress.keys).filter { it !in held },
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
                answer.unitId == null && answer.stageBefore == null && answer.result != AnswerResult.KNOWN_ALREADY
        }
    }
