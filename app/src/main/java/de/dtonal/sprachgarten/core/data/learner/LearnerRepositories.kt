package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionRecord
import de.dtonal.sprachgarten.core.model.UnitProgress
import java.time.Instant

/** Learning progress per entry (doc-3 E11) and recording of answers. */
interface LearningProgressRepository {
    /** Progress of [entryId], or null if the entry is still unknown (doc-4 R5). */
    suspend fun progress(entryId: String): EntryProgress?

    /** Progress of those [entryIds] that have one, keyed by entry id. */
    suspend fun progress(entryIds: Collection<String>): Map<String, EntryProgress>

    suspend fun allProgress(): List<EntryProgress>

    /** Entries due at [now], earliest due first, without ignored ones (doc-8 S2.1). */
    suspend fun due(now: Instant): List<EntryProgress>

    /** Number of entries per stored status; unknown entries have no progress and are not counted. */
    suspend fun statusCounts(): Map<LearningStatus, Int>

    /**
     * Stores the new [progress] of an entry and appends [answer] to the answer log in one
     * transaction, so an answer is never logged without its progress or the other way round
     * (doc-8 S6). Returns [answer] with its database id.
     */
    suspend fun recordAnswer(
        progress: EntryProgress,
        answer: AnswerRecord,
    ): AnswerRecord
}

/** Learning progress per grammar unit (doc-11 G8) and recording of answers to units. */
interface UnitProgressRepository {
    /** Progress of [unitId], or null if the unit is not unlocked yet (doc-11 G8). */
    suspend fun progress(unitId: String): UnitProgress?

    suspend fun allProgress(): List<UnitProgress>

    /** Units due at [now], earliest due first, without ignored ones (doc-11 G13.4). */
    suspend fun due(now: Instant): List<UnitProgress>

    /** Stores the progress of a unit unlocked with its intro card (doc-11 G10.1); fails if it exists. */
    suspend fun unlock(progress: UnitProgress)

    /**
     * Stores the new [progress] of a unit and appends [answers] to the answer log in one
     * transaction (doc-8 S6). Usually one answer; a check stores all its answers at once when it is
     * decided (doc-11 G10.2), so an interrupted check leaves nothing behind. Returns [answers] with
     * their database ids.
     */
    suspend fun recordAnswers(
        progress: UnitProgress,
        answers: List<AnswerRecord>,
    ): List<AnswerRecord>
}

data class WordAnswer(
    val record: AnswerRecord,
    val retracted: Boolean,
)

/** Only history includes retracted answers. Planning and grading exclude them (doc-12 I8.1). */
interface AnswerLogRepository {
    suspend fun history(entryId: String): List<WordAnswer> = forEntry(entryId).map { WordAnswer(it, false) }

    /** The newest [limit] answers, newest first (doc-8 S4.1). */
    suspend fun latest(limit: Int): List<AnswerRecord>

    /** Answers given at or after [from], oldest first (e.g. one learning day, doc-8 S4.3). */
    suspend fun since(from: Instant): List<AnswerRecord>

    /**
     * All word ladder answers to [entryId], oldest first (e.g. to recompute FSRS, doc-3 E10). Answers
     * to a unit that practised the word do not count for it (doc-11 G14.1).
     */
    suspend fun forEntry(entryId: String): List<AnswerRecord>

    /** All answers to grammar unit [unitId], oldest first (doc-11 G9.4, G14.5). */
    suspend fun forUnit(unitId: String): List<AnswerRecord>

    suspend fun forSession(sessionId: Long): List<AnswerRecord>
}

/** Session data (doc-8 S8). */
interface SessionRepository {
    /** Stores a new session and returns it with its database id. */
    suspend fun start(session: SessionRecord): SessionRecord

    /** Overwrites a stored session, e.g. to record its end. */
    suspend fun update(session: SessionRecord)

    suspend fun get(id: Long): SessionRecord?

    /** The most recently started session, or null if there was none. */
    suspend fun latest(): SessionRecord?

    /**
     * Sessions without a recorded end, oldest first: the running one, or one whose app process was
     * killed before its end was recorded (doc-8 S6).
     */
    suspend fun unfinished(): List<SessionRecord>
}

/** Stored new-word controller (doc-8 S4.2). */
interface NewWordDosageRepository {
    /** The stored value, or null before the first session. */
    suspend fun get(): NewWordDosage?

    suspend fun save(dosage: NewWordDosage)
}

/** Entries taken out of the vocabulary training (doc-4 R5.1). */
interface EntryHoldRepository {
    /** Pauses or blocks an entry; replaces an earlier hold of the same entry. */
    suspend fun hold(hold: EntryHold)

    /** Holds still in force at [now], oldest first; ended pauses are left out. */
    suspend fun active(now: Instant): List<EntryHold>

    /** Brings [entryId] back into the training. Stage and FSRS state are untouched (doc-4 R5.1). */
    suspend fun release(entryId: String)

    /** Ids of the entries held at [now]. */
    suspend fun heldIds(now: Instant): Set<String> = active(now).mapTo(mutableSetOf()) { it.entryId }

    companion object {
        /** Holds nothing; default for callers built without a learner database, e.g. in tests. */
        val NONE: EntryHoldRepository =
            object : EntryHoldRepository {
                override suspend fun hold(hold: EntryHold) = error("No learner database to hold ${hold.entryId}.")

                override suspend fun active(now: Instant): List<EntryHold> = emptyList()

                override suspend fun release(entryId: String) = Unit
            }
    }
}
