package de.dtonal.sprachgarten.core.model

import java.time.Instant

/**
 * Stored controller value for new words (doc-8 S4.2).
 *
 * @property newWordsPer10Min new words per 10 minutes of budget
 * @property lastAdjustedAt when the value was last adjusted, null if never
 * @property lastAdjustmentAnswerId id of the newest [AnswerRecord] taken into account at the last
 *   adjustment, null if never; later answers count as new since the last adjustment
 */
data class NewWordDosage(
    val newWordsPer10Min: Int,
    val lastAdjustedAt: Instant?,
    val lastAdjustmentAnswerId: Long?,
)
