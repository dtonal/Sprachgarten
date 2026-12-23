package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.HoldKind
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/**
 * Pauses, blocks and brings back words (doc-4 R5.1, doc-8 S2.3). Only the mark in the learner
 * database changes: stage, FSRS state and status of the word stay as they are, so a word that
 * returns is due again exactly when FSRS says.
 */
class WordHolds
    @Inject
    constructor(
        private val repository: EntryHoldRepository,
        private val rules: SessionRules,
        private val clock: Clock,
    ) {
        /** Pause lengths the learner can choose from, in days (`pauseDurationsDays`). */
        val pauseDurationsDays: List<Int> get() = rules.pauseDurationsDays

        /** Takes [entryId] out of the training for [days], one of [pauseDurationsDays]. */
        suspend fun pause(
            entryId: String,
            days: Int,
        ): EntryHold {
            require(days in rules.pauseDurationsDays) { "A pause of $days days is not offered." }
            val now = clock.instant()
            return EntryHold(entryId, HoldKind.PAUSED, now, pauseEnd(now, clock.zone, days, rules.dayStartHour))
                .also { repository.hold(it) }
        }

        /** Takes [entryId] out of the training until the learner brings it back. */
        suspend fun block(entryId: String): EntryHold =
            EntryHold(entryId, HoldKind.BLOCKED, clock.instant(), null).also { repository.hold(it) }

        /** Brings [entryId] back into the training at once, also before a pause ends. */
        suspend fun release(entryId: String) = repository.release(entryId)

        /** The paused and blocked words now, oldest first. */
        suspend fun active(): List<EntryHold> = repository.active(clock.instant())

        companion object {
            /**
             * End of a pause of [days] that starts at [now]: the start of the learning day [days]
             * days after the current one, so a word returns for a whole learning day and not in
             * the middle of a session (doc-8, Begriffe). Counted in local dates, so a change to or
             * from daylight saving time does not shift it.
             */
            fun pauseEnd(
                now: Instant,
                zone: ZoneId,
                days: Int,
                dayStartHour: Int,
            ): Instant {
                require(days > 0) { "A pause lasts at least one day." }
                val today = LearningDay.start(now, zone, dayStartHour).atZone(zone).toLocalDate()
                return today
                    .plusDays(days.toLong())
                    .atTime(dayStartHour, 0)
                    .atZone(zone)
                    .toInstant()
            }
        }
    }
