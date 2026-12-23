package de.dtonal.sprachgarten.core.ai

import de.dtonal.sprachgarten.core.session.LearningDay
import java.time.Clock
import java.time.LocalDate

/** Requests counted on one learning day. */
data class AiQuotaRecord(
    val day: LocalDate,
    val count: Int,
    val wordCount: Int = 0,
)

/** Keeps the count of the daily limit on the device. Not backed up, like the key. */
interface AiQuotaStore {
    fun load(): AiQuotaRecord?

    fun save(record: AiQuotaRecord)
}

/** Independent daily limits for word suggestions and learning content (doc-3 E16). */
class AiRequestQuota(
    private val store: AiQuotaStore,
    private val clock: Clock,
    private val dayStartHour: Int,
    private val limits: AiLimits,
) {
    @Synchronized
    fun usage(): AiQuotaRecord {
        val day = today()
        return store.load()?.takeIf { it.day == day } ?: AiQuotaRecord(day, 0)
    }

    fun status(keyState: ApiKeyState): AiStatus {
        val usage = usage()
        return AiStatus(keyState, usage.count, limits.dailyRequestLimit, usage.wordCount, limits.wordRequestLimit)
    }

    @Synchronized
    fun tryAcquire(kind: AiRequestKind): Boolean {
        val usage = usage()
        val next =
            if (kind == AiRequestKind.WORD_SUGGESTION) {
                if (usage.wordCount >= limits.wordRequestLimit) return false
                usage.copy(wordCount = usage.wordCount + 1)
            } else {
                if (usage.count >= limits.dailyRequestLimit) return false
                usage.copy(count = usage.count + 1)
            }
        store.save(next)
        return true
    }

    private fun today(): LocalDate =
        LearningDay.start(clock.instant(), clock.zone, dayStartHour).atZone(clock.zone).toLocalDate()
}
