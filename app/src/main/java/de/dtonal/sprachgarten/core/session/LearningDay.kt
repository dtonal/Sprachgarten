package de.dtonal.sprachgarten.core.session

import java.time.Instant
import java.time.ZoneId

/** Learning day: calendar day in local time that begins at `dayStartHour` (doc-8, Begriffe). */
object LearningDay {
    /** Start of the learning day that contains [now] in [zone]. */
    fun start(
        now: Instant,
        zone: ZoneId,
        dayStartHour: Int,
    ): Instant {
        val local = now.atZone(zone)
        val date = if (local.hour < dayStartHour) local.toLocalDate().minusDays(1) else local.toLocalDate()
        return date.atTime(dayStartHour, 0).atZone(zone).toInstant()
    }
}
