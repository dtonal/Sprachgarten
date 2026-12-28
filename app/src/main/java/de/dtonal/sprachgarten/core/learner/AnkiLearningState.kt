package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.AnkiCard
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import java.time.Instant

/** What the takeover of an Anki note gives the entry (doc-4 R2.1). */
sealed interface AnkiTakeover {
    /** No card was learned yet: the entry is reserved (doc-8 S4.5). */
    data object Reserve : AnkiTakeover

    /**
     * A learned word: stage and FSRS state from [source], status "im Training".
     *
     * @property estimated the FSRS state was estimated from SM-2 values
     */
    data class Progress(
        val stage: Int,
        val card: FsrsCard,
        val source: AnkiCard,
        val estimated: Boolean,
    ) : AnkiTakeover
}

/**
 * Translates the learning state of an Anki note of type "Einfach (und umgekehrte Richtung)" into a
 * stage and an FSRS state (doc-4 R2.1). The recognition card has the Spanish text on the front
 * (stages 1 and 2), the recall card the German text (stages 3 and 4).
 */
class AnkiLearningState(
    private val rules: LadderRules = LadderRules.DEFAULT,
    private val scheduler: FsrsScheduler = FsrsScheduler(),
) {
    /**
     * @param spanishField the field with the Spanish text; field 0 is the front of card `ord` 0
     * @param now time of the takeover; due from then if Anki stored no review time
     */
    fun takeover(
        cards: List<AnkiCard>,
        spanishField: Int,
        now: Instant,
    ): AnkiTakeover {
        val recognition = cards.firstOrNull { it.ord == spanishField }?.takeIf { it.learned }
        val recall = cards.firstOrNull { it.ord == 1 - spanishField }?.takeIf { it.learned }
        val (stage, source) =
            when {
                recall != null && recall.intervalDays >= rules.ankiRecallMinIntervalDays -> RECALL_STAGE to recall
                recall != null -> RECOGNITION_STAGE to recall
                recognition != null -> RECOGNITION_STAGE to recognition
                else -> return AnkiTakeover.Reserve
            }
        val stability = source.fsrsStability
        val difficulty = source.fsrsDifficulty
        val (memory, estimated) =
            if (stability != null && difficulty != null) {
                (stability to difficulty) to false
            } else {
                val ease = if (source.sm2Factor > 0) source.sm2Factor / PERMILLE else DEFAULT_EASE
                scheduler.memoryStateFromSm2(ease, source.intervalDays.toDouble()) to true
            }
        val lastReview = source.lastReviewSeconds?.let(Instant::ofEpochSecond)
        val card =
            scheduler.takenOver(
                stability = memory.first,
                difficulty = memory.second,
                lastReview = lastReview ?: now,
                dueAt = if (lastReview == null) now else null,
            )
        return AnkiTakeover.Progress(stage.coerceIn(rules.minStage, rules.maxStage), card, source, estimated)
    }

    private val AnkiCard.learned: Boolean get() = type == TYPE_REVIEW || type == TYPE_RELEARNING

    private companion object {
        const val TYPE_REVIEW = 2
        const val TYPE_RELEARNING = 3
        const val RECOGNITION_STAGE = 2
        const val RECALL_STAGE = 3
        const val PERMILLE = 1000.0

        /** Start ease of SM-2 in Anki, for a card without a stored factor. */
        const val DEFAULT_EASE = 2.5
    }
}
