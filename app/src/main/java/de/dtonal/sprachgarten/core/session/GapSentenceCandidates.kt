package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import java.time.Instant
import java.time.ZoneId

/**
 * The values for planning AI requests (doc-12 I13, the part of the layer that plans requests,
 * I14). The checks of the content have their own values in `AiContentRules`.
 */
data class AiGenerationRules(
    // I4.1
    val aiMaxBackgroundRequestsPerDay: Int = 3,
    val aiSentenceItemsPerRequest: Int = 10,
    val aiSentencesPerItemPerRequest: Int = 2,
    // I4.2
    val aiSentenceLookaheadDays: Int = 2,
    val aiSentencePoolMin: Int = 3,
    // I2.4, I4.2
    val aiSentencesMaxPerItem: Int = 6,
    // I5
    val aiMaxVocabularyWords: Int = 400,
) {
    init {
        require(aiMaxBackgroundRequestsPerDay >= 0) { "aiMaxBackgroundRequestsPerDay must not be negative." }
        require(aiSentenceItemsPerRequest > 0 && aiSentencesPerItemPerRequest > 0) { "Request sizes must be positive." }
        require(aiSentenceLookaheadDays >= 0) { "aiSentenceLookaheadDays must not be negative." }
        require(aiSentencePoolMin >= 0 && aiSentencesMaxPerItem >= 0) { "Pool sizes must not be negative." }
        require(aiMaxVocabularyWords > 0) { "aiMaxVocabularyWords must be positive." }
    }

    companion object {
        /** Start values from doc-12 I13. */
        val DEFAULT = AiGenerationRules()
    }
}

/** A known entry with the final stage of its ladder (doc-4 R2, `ExerciseRules.finalStage`). */
data class EntryCandidate(
    val progress: EntryProgress,
    val finalStage: Int,
)

/** An unlocked unit with its ladder (doc-11 G9.1). */
data class UnitCandidate(
    val progress: UnitProgress,
    val ladder: UnitLadder,
)

/**
 * A target that gets AI gap sentences in the next request.
 *
 * @property sentences visible sentences it has now, from lexicon and sentence pool together
 * @property poolSentences of those, the sentences in the sentence pool
 */
data class GapCandidate(
    val target: AiTarget,
    val due: Instant,
    val sentences: Int,
    val poolSentences: Int,
)

/**
 * Picks the targets of a gap sentence request (doc-12 I4.2): entries and units due in the next
 * learning days whose next exercise is on a gap stage or would be there after a correct answer, and
 * the unit unlocked last. Of those only targets with a thin pool, the smallest pool first, then the
 * earlier due. Pure logic for JVM tests; the counts of sentences come from the caller.
 */
class GapSentenceCandidates(
    private val rules: AiGenerationRules = AiGenerationRules.DEFAULT,
    private val ladder: LadderRules = LadderRules.DEFAULT,
    private val dayStartHour: Int = SessionRules().dayStartHour,
) {
    /**
     * @param visibleLexiconSentences visible gap sentences of a target from the lexicon: for an
     *   entry its visible gap sentences (doc-11 G11.2), for a unit its visible sentences with marking
     * @param poolSentences sentences of a target in the sentence pool
     */
    fun select(
        entries: Collection<EntryCandidate>,
        units: Collection<UnitCandidate>,
        visibleLexiconSentences: (AiTarget) -> Int,
        poolSentences: (AiTarget) -> Int,
        now: Instant,
        zone: ZoneId,
    ): List<GapCandidate> {
        // Due up to the end of the learning day `aiSentenceLookaheadDays` after today.
        val horizon =
            LearningDay
                .start(now, zone, dayStartHour)
                .atZone(zone)
                .plusDays(rules.aiSentenceLookaheadDays + 1L)
                .toInstant()
        val dueEntries =
            entries
                .filter { it.progress.status in KNOWN && it.progress.card.due < horizon && onGapStage(it) }
                .map { AiTarget(AiTargetKind.ENTRY, it.progress.entryId) to it.progress.card.due }
        val sentenceUnits = units.filter { gapStage(it.ladder) != null }
        val dueUnits =
            sentenceUnits
                .filter { it.progress.card.due < horizon && onGapStage(it) }
                .map { AiTarget(AiTargetKind.UNIT, it.progress.unitId) to it.progress.card.due }
        // The unit unlocked last counts only if its ladder has a gap (doc-12 I4.4).
        val latest =
            units
                .maxByOrNull { it.progress.unlockedAt }
                ?.takeIf { gapStage(it.ladder) != null }
                ?.let { AiTarget(AiTargetKind.UNIT, it.progress.unitId) to it.progress.card.due }
        return (dueEntries + dueUnits + listOfNotNull(latest))
            .distinctBy { it.first }
            .map { (target, due) ->
                val pool = poolSentences(target)
                GapCandidate(target, due, visibleLexiconSentences(target) + pool, pool)
            }.filter { it.sentences < rules.aiSentencePoolMin && it.poolSentences < rules.aiSentencesMaxPerItem }
            .sortedWith(compareBy<GapCandidate> { it.sentences }.thenBy { it.due })
            .take(rules.aiSentenceItemsPerRequest)
    }

    /** Entries on stage 3 or 4 with final stage 4: the gap is stage 4 (doc-4 R2). */
    private fun onGapStage(entry: EntryCandidate): Boolean =
        entry.finalStage == ladder.maxStage && entry.progress.stage >= ladder.maxStage - 1

    /** Units one stage below their gap stage or on it. */
    private fun onGapStage(unit: UnitCandidate): Boolean {
        val gap = gapStage(unit.ladder) ?: return false
        return unit.progress.stage >= gap - 1
    }

    /**
     * The first stage of a unit that shows a sentence with a gap (doc-11 G9.1, G9.2): stage 3 of the
     * form and agreement ladders, every stage of the contrast ladder. The syntax ladder has no gap,
     * so it gets no AI sentences.
     */
    private fun gapStage(unitLadder: UnitLadder): Int? =
        when (unitLadder) {
            UnitLadder.FORM, UnitLadder.AGREEMENT -> ladder.unitFinalStage
            UnitLadder.CONTRAST -> ladder.minStage
            UnitLadder.SYNTAX -> null
        }

    companion object {
        private val KNOWN = setOf(LearningStatus.IN_TRAINING, LearningStatus.MASTERED)

        /**
         * The known words of a request (doc-12 I5): the targets always, then the other known entries
         * by best frequency rank, at most `aiMaxVocabularyWords` together.
         *
         * @param knownByRank lemmas of the known entries, best rank first
         */
        fun vocabulary(
            targets: List<String>,
            knownByRank: List<String>,
            rules: AiGenerationRules = AiGenerationRules.DEFAULT,
        ): List<String> = (targets + knownByRank).distinct().take(maxOf(rules.aiMaxVocabularyWords, targets.size))
    }
}
