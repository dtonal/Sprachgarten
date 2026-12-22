package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.model.LearningStatus
import javax.inject.Inject

/**
 * The learning progress in one language (doc-2 #11), by status (doc-4 R5).
 *
 * @property inTraining words answered at least once that do not sit yet
 * @property mastered words that sit
 */
data class LearningProgress(
    val inTraining: Int,
    val mastered: Int,
)

/**
 * Counts the learning progress of a language for the start screen (doc-2 #11). Only active entries
 * from both sources count, like in the planning (doc-8 S2.1): the learner database stores no language
 * (doc-3 E7), and deprecated entries are no longer practised.
 */
class ProgressOverview
    @Inject
    constructor(
        private val progressRepository: LearningProgressRepository,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary = TrainingVocabulary { TrainingWords() },
    ) {
        /** The progress in [language], the language code of the lexicon (`es`, doc-7 F1). */
        suspend fun progress(language: String): LearningProgress {
            val active = lexicon.entriesByRank(language).mapTo(mutableSetOf()) { it.id }
            if (language == "es") active += vocabulary.load().personal.keys
            val counts =
                progressRepository
                    .allProgress()
                    .filter { it.entryId in active }
                    .groupingBy { it.status }
                    .eachCount()
            return LearningProgress(
                inTraining = counts[LearningStatus.IN_TRAINING] ?: 0,
                mastered = counts[LearningStatus.MASTERED] ?: 0,
            )
        }
    }
