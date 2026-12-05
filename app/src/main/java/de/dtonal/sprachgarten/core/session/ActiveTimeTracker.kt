package de.dtonal.sprachgarten.core.session

import java.time.Duration
import java.time.Instant

/**
 * Active time of a session: time with the app in the foreground (doc-8 S1). Time in the background
 * does not count; after more than `backgroundTimeoutMinutes` in the background the session ends
 * (doc-8 S6). The screens report the moments the app goes to the background and comes back.
 */
class ActiveTimeTracker(
    startedAt: Instant,
    private val rules: SessionRules,
) {
    private var activeBefore: Duration = Duration.ZERO
    private var foregroundSince: Instant? = startedAt
    private var backgroundSince: Instant? = null

    val isInForeground: Boolean get() = foregroundSince != null

    /** Active time up to [now]. */
    fun activeMillis(now: Instant): Long {
        val running = foregroundSince?.let { Duration.between(it, now).coerceAtLeast(Duration.ZERO) } ?: Duration.ZERO
        return (activeBefore + running).toMillis()
    }

    /** The app went to the background at [at]. */
    fun onBackground(at: Instant) {
        val since = foregroundSince ?: return
        activeBefore += Duration.between(since, at).coerceAtLeast(Duration.ZERO)
        foregroundSince = null
        backgroundSince = at
    }

    /**
     * The app came back to the foreground at [at]. Returns false if it was in the background for
     * longer than the timeout; the session has then ended (S6) and the time is not counted.
     */
    fun onForeground(at: Instant): Boolean {
        val since = backgroundSince ?: return true
        backgroundSince = null
        if (Duration.between(since, at) > Duration.ofMinutes(rules.backgroundTimeoutMinutes.toLong())) return false
        foregroundSince = at
        return true
    }

    private fun Duration.coerceAtLeast(minimum: Duration): Duration = if (this < minimum) minimum else this
}
