package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.AnswerLogRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.learner.WordAnswer
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.lang.api.LanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

data class WordDetails(
    val word: LearnedWord,
    val mastery: Mastery?,
    val answers: List<WordAnswer>,
)

data class Mastery(
    val stage: Int,
    val finalStage: Int,
    val stability: Double,
    val threshold: Double,
    val due: Instant,
) {
    val atFinalStage = stage == finalStage
    val stable = stability >= threshold
}

class LoadWordDetails
    @Inject
    constructor(
        private val progress: LearningProgressRepository,
        private val log: AnswerLogRepository,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary,
        private val rules: LadderRules,
    ) {
        suspend fun load(
            word: LearnedWord,
            language: LanguageModule,
        ): WordDetails {
            val id = word.entryId
            val current = progress.progress(id)
            val answers =
                log.history(id).sortedWith(
                    compareByDescending<WordAnswer> {
                        it.record.answeredAt
                    }.thenByDescending { it.record.id },
                )
            if (current == null) return WordDetails(word, null, answers)
            val entry = lexicon.entry(id) ?: personalEntry(id, language) ?: return WordDetails(word, null, answers)
            val target = ExerciseRules(rules).finalStage(entry, language)
            val mastery =
                Mastery(
                    rules.effectiveStage(current.stage, target),
                    target,
                    current.card.stability ?: 0.0,
                    rules.masteredMinStabilityDays,
                    current.card.due,
                )
            return WordDetails(word.copy(status = current.status), mastery, answers)
        }

        // Validate personal examples against the same vocabulary and grammar as training.
        private suspend fun personalEntry(
            id: String,
            language: LanguageModule,
        ) = withContext(Dispatchers.Default) {
            val word = vocabulary.load().personal[id] ?: return@withContext null
            if (word.examples.isEmpty()) return@withContext word.trainingEntry(id, null, emptyList(), emptySet())
            val tag = language.locale.language
            val all = lexicon.entriesByRank(tag)
            val index = FormIndex(all, lexicon.formTables(all.map { it.id }), language)
            val known =
                progress
                    .allProgress()
                    .filter {
                        it.status == LearningStatus.IN_TRAINING ||
                            it.status == LearningStatus.MASTERED
                    }.mapTo(mutableSetOf()) { it.entryId }
            word.trainingEntry(id, index, lexicon.grammarUnits(tag), known)
        }
    }
