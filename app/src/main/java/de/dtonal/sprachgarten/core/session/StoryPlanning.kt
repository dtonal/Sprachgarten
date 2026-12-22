package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import java.time.Instant

/**
 * The values for planning stories in "Lesen" (doc-12 I13, the part of the layer that plans
 * requests, I14). Length, known share and questions are checked with `AiContentRules`.
 *
 * @property storyRecentTargetStories target words of this many latest stories are not picked again (I3.2)
 * @property storyRecentTitles titles of this many latest stories go with the request (I3.2, I5)
 */
data class StoryRules(
    // I3.6
    val storyMinKnownWords: Int = 150,
    // I3.2
    val storyTargetWords: Int = 5,
    val storyTargetMinStage: Int = 2,
    val storyRecentTargetStories: Int = 3,
    val storyRecentTitles: Int = 5,
    // I3.1
    val storyAutoRetries: Int = 1,
    // I3.5
    val storyArchiveSize: Int = 20,
) {
    init {
        require(storyMinKnownWords >= 0) { "storyMinKnownWords must not be negative." }
        require(storyTargetWords >= 0 && storyTargetMinStage >= 1) { "Target word values are invalid." }
        require(storyRecentTargetStories >= 0 && storyRecentTitles >= 0) { "Recent counts must not be negative." }
        require(storyAutoRetries >= 0) { "storyAutoRetries must not be negative." }
        require(storyArchiveSize > 0) { "storyArchiveSize must be positive." }
    }

    companion object {
        /** Start values from doc-12 I13. */
        val DEFAULT = StoryRules()
    }
}

/**
 * Whether "Lesen" offers stories (doc-12 I3.6) and, if not yet, how far the learner is.
 *
 * @property knownWords known entries of the lexicon, status "im Training" or "sitzt"
 * @property missingUnits ids of the units for simple sentences that are not unlocked yet
 */
data class ReadingUnlock(
    val unlocked: Boolean,
    val knownWords: Int,
    val minKnownWords: Int,
    val missingUnits: List<String>,
) {
    companion object {
        /**
         * The state for the learner (doc-12 I3.6): unlocked once there are `storyMinKnownWords` known
         * words and the units of [requiredUnits] are unlocked. Units the lexicon does not have
         * ([catalogUnits]) are left out, so a language without units only needs the words. Once
         * unlocked ([unlockedBefore]), it stays unlocked.
         *
         * @param requiredUnits units for simple sentences in the present, from the language module
         */
        fun of(
            knownWords: Int,
            requiredUnits: Collection<String>,
            catalogUnits: Collection<String>,
            unlockedUnits: Set<String>,
            unlockedBefore: Boolean,
            rules: StoryRules = StoryRules.DEFAULT,
        ): ReadingUnlock {
            val catalog = catalogUnits.toSet()
            val missing = requiredUnits.filter { it in catalog && it !in unlockedUnits }
            val reached = knownWords >= rules.storyMinKnownWords && missing.isEmpty()
            return ReadingUnlock(
                unlocked = unlockedBefore || reached,
                knownWords = knownWords,
                minKnownWords = rules.storyMinKnownWords,
                missingUnits = if (unlockedBefore) emptyList() else missing,
            )
        }
    }
}

/**
 * Picks the target words of a story (doc-12 I3.2): known entries that "almost sit", status "im
 * Training" from stage `storyTargetMinStage` on with the lowest probability of recall (doc-8
 * Begriffe), without the target words of the latest stories. Pure logic for JVM tests.
 */
class StoryTargetWords(
    private val scheduler: FsrsScheduler,
    private val rules: StoryRules = StoryRules.DEFAULT,
) {
    /**
     * @param progress learning progress of the entries in the lexicon
     * @param recentTargets target words of the latest `storyRecentTargetStories` stories
     * @return entry ids, the lowest probability of recall first
     */
    fun select(
        progress: Collection<EntryProgress>,
        recentTargets: Set<String>,
        now: Instant,
    ): List<String> =
        progress
            .asSequence()
            .filter { it.status == LearningStatus.IN_TRAINING && it.stage >= rules.storyTargetMinStage }
            .filter { it.entryId !in recentTargets }
            .map { it.entryId to scheduler.retrievability(it.card, now) }
            .sortedWith(compareBy<Pair<String, Double>>({ it.second }, { it.first }))
            .take(rules.storyTargetWords)
            .map { it.first }
            .toList()
}
