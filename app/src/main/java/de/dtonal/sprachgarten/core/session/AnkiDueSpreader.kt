package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import java.time.Instant
import java.time.ZoneId

/**
 * Spreads words taken over from AnkiDroid that are due at once (doc-8 S4.5): if more than
 * `ankiImportDuePerDay` of them are due after one fetch, those with the lowest retrievability stay
 * due; the others move to the start of the following learning days, at most that many per day and
 * in the same order. Words due later are not moved.
 */
class AnkiDueSpreader(
    private val rules: SessionRules = SessionRules(),
    private val scheduler: FsrsScheduler = FsrsScheduler(),
) {
    /**
     * @param cards the cards just taken over, by entry id
     * @return the new due time of each entry to move; the rest of its FSRS state stays
     */
    fun spread(
        cards: Map<String, FsrsCard>,
        now: Instant,
        zone: ZoneId,
    ): Map<String, Instant> {
        val perDay = rules.ankiImportDuePerDay
        val due =
            cards.entries
                .filter { !it.value.due.isAfter(now) }
                .sortedWith(compareBy({ scheduler.retrievability(it.value, now) }, { it.key }))
        if (perDay <= 0 || due.size <= perDay) return emptyMap()
        val today = LearningDay.start(now, zone, rules.dayStartHour).atZone(zone)
        return due
            .drop(perDay)
            .withIndex()
            .associate { (index, entry) -> entry.key to today.plusDays(index / perDay + 1L).toInstant() }
    }
}
