package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.AnswerRecord
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionRecord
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

/** Read access to the append-only answer log (doc-4 R12). Answers are written by [LearningProgressRepository.recordAnswer]. */
interface AnswerLogRepository {
    /** The newest [limit] answers, newest first (doc-8 S4.1). */
    suspend fun latest(limit: Int): List<AnswerRecord>

    /** Answers given at or after [from], oldest first (e.g. one learning day, doc-8 S4.3). */
    suspend fun since(from: Instant): List<AnswerRecord>

    /** All answers to [entryId], oldest first (e.g. to recompute FSRS, doc-3 E10). */
    suspend fun forEntry(entryId: String): List<AnswerRecord>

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
