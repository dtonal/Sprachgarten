package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.lang.api.LanguageModule
import java.text.Collator
import javax.inject.Inject

/**
 * A word or phrase with learning progress, as the word overview shows it (SG-50).
 *
 * @property word the form shown in the exercises, nouns with their article (*la casa*)
 * @property meaning the German main meaning
 * @property status [LearningStatus.IN_TRAINING] or [LearningStatus.MASTERED]
 */
data class LearnedWord(
    val entryId: String,
    val word: String,
    val meaning: String,
    val status: LearningStatus,
)

/**
 * Lists the words and phrases of a language that have learning progress (SG-50), for viewing only:
 * it never changes the progress. Lexicon content and progress are joined only through the entry id
 * (doc-3 E7). Like [ProgressOverview], active entries from both sources count, so
 * entries that are deprecated or missing from the lexicon are left out; so are unknown and ignored
 * ones (doc-4 R5).
 */
class WordOverview
    @Inject
    constructor(
        private val progressRepository: LearningProgressRepository,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary = TrainingVocabulary { TrainingWords() },
    ) {
        /**
         * The learned words of [language], in alphabetical order of the lemma in its locale, so
         * nouns are not grouped by their article. Leading punctuation is skipped, so *¿qué tal?*
         * stands among the q's. Equal lemmas are ordered by entry id.
         */
        suspend fun learnedWords(language: LanguageModule): List<LearnedWord> {
            val statusById =
                progressRepository
                    .allProgress()
                    .filter { it.status in SHOWN_STATUSES }
                    .associate { it.entryId to it.status }
            if (statusById.isEmpty()) return emptyList()
            val collator = Collator.getInstance(language.locale)
            val personal =
                if (language.locale.language == "es") {
                    vocabulary.load().personal.filterKeys { it in statusById }.map { (id, word) ->
                        word.trainingEntry(id, null, emptyList(), emptySet())
                    }
                } else {
                    emptyList()
                }
            return (lexicon.entriesByRank(language.locale.language) + personal)
                .filter { it.id in statusById }
                .sortedWith(
                    compareBy<LexiconEntry, String>(collator) {
                        it.lemma.trimStart { char ->
                            !char.isLetterOrDigit()
                        }
                    }.thenBy { it.id },
                ).map { entry ->
                    LearnedWord(
                        entryId = entry.id,
                        word = language.displayForm(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles),
                        meaning = entry.mainMeaning,
                        status = statusById.getValue(entry.id),
                    )
                }
        }

        private companion object {
            val SHOWN_STATUSES = setOf(LearningStatus.IN_TRAINING, LearningStatus.MASTERED)
        }
    }
