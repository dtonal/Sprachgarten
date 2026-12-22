package de.dtonal.sprachgarten.core.ai

import de.dtonal.sprachgarten.core.session.LearningDay
import java.time.Clock
import java.time.LocalDate

/** Requests counted on one learning day. */
data class AiQuotaRecord(
    val day: LocalDate,
    val count: Int,
)

/** Keeps the count of the daily limit on the device. Not backed up, like the key. */
interface AiQuotaStore {
    fun load(): AiQuotaRecord?

    fun save(record: AiQuotaRecord)
}

/**
 * Daily limit for AI requests per device (doc-3 E16, Kostenbremse 2): at most
 * [AiLimits.dailyRequestLimit] requests per learning day, so an error in a loop cannot use up the
 * monthly limit of the workspace. Every request counts, also a failed one (doc-12 I9). The count
 * starts again with each learning day (doc-8, Begriffe).
 */
class AiRequestQuota(
    private val store: AiQuotaStore,
    private val clock: Clock,
    private val dayStartHour: Int,
    private val limits: AiLimits,
) {
    val dailyLimit: Int get() = limits.dailyRequestLimit

    /** Requests counted on the current learning day. */
    @Synchronized
    fun usedToday(): Int = store.load()?.takeIf { it.day == today() }?.count ?: 0

    /** Counts one request if the limit allows it; false if the limit is reached. */
    @Synchronized
    fun tryAcquire(): Boolean {
        val used = usedToday()
        if (used >= dailyLimit) return false
        store.save(AiQuotaRecord(day = today(), count = used + 1))
        return true
    }

    private fun today(): LocalDate =
        LearningDay.start(clock.instant(), clock.zone, dayStartHour).atZone(clock.zone).toLocalDate()
}
