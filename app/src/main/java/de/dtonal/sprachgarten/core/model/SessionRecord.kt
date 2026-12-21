package de.dtonal.sprachgarten.core.model

import java.time.Instant

/**
 * One training session with the data needed to tune the session rules (doc-8 S8).
 *
 * @property id database id, 0 before the session is stored
 * @property endedAt null while running or if the app was killed before the end was recorded
 * @property activeMillis time in the foreground (doc-8 S1), null until the end is recorded
 * @property endReason null while running or if the app was killed
 * @property plannedDueCount due reviews planned at the start (doc-8 S3)
 * @property unplannedDueCount due entries that did not fit into the budget (doc-8 S3)
 * @property plannedNewWords number of new words planned for the session (doc-8 S4.3)
 * @property newWordsPer10MinBefore value of the dosage before the adjustment at the start (doc-8 S4.2)
 * @property newWordsPer10MinAfter value after the adjustment
 * @property sessionRulesVersion `sessionRulesVersion` of the session rules (doc-8 S9)
 */
data class SessionRecord(
    val id: Long = 0,
    val startedAt: Instant,
    val endedAt: Instant?,
    val budgetMinutes: Int,
    val activeMillis: Long?,
    val endReason: SessionEndReason?,
    val plannedDueCount: Int,
    val unplannedDueCount: Int,
    val plannedNewWords: Int,
    val newWordsPer10MinBefore: Int,
    val newWordsPer10MinAfter: Int,
    val sessionRulesVersion: Int,
    val newUnits: Int = 0,
    val unitChecks: Int = 0,
    val passedUnitChecks: Int = 0,
)

/** Why a session ended (doc-8 S6). */
enum class SessionEndReason {
    /** Active time used up or nothing left to practise. */
    COMPLETED,
    ENDED_BY_LEARNER,
    BACKGROUND_TIMEOUT,
}
