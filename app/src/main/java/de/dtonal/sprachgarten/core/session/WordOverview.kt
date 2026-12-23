package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.data.learner.EntryHoldRepository
import de.dtonal.sprachgarten.core.data.learner.LearningProgressRepository
import de.dtonal.sprachgarten.core.data.lexicon.LexiconRepository
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.lang.api.LanguageModule
import java.text.Collator
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * A word or phrase with learning progress, or one the learner paused or blocked, as the word
 * overview shows it (SG-50, SG-75).
 *
 * @property word the form shown in the exercises, nouns with their article (*la casa*)
 * @property meaning the German main meaning
 * @property status [LearningStatus.IN_TRAINING] or [LearningStatus.MASTERED]; [LearningStatus.UNKNOWN]
 *   for a word held before its first answer
 * @property hold whether the word is paused or blocked (doc-4 R5.1), null if it is in the training
 * @property returnsOn the local date a pause ends; null without a pause
 */
data class LearnedWord(
    val entryId: String,
    val word: String,
    val meaning: String,
    val status: LearningStatus,
    val hold: HoldKind? = null,
    val returnsOn: LocalDate? = null,
)

/**
 * Lists the words and phrases of a language that have learning progress (SG-50) or are paused or
 * blocked (SG-75). It never changes the progress. Lexicon content and progress are joined only
 * through the entry id (doc-3 E7). Like [ProgressOverview], active entries from both sources count,
 * so entries that are deprecated or missing from the lexicon are left out; so are ignored ones and
 * unknown ones that are not held (doc-4 R5).
 */
class WordOverview
    @Inject
    constructor(
        private val progressRepository: LearningProgressRepository,
        private val lexicon: LexiconRepository,
        private val vocabulary: TrainingVocabulary = TrainingVocabulary { TrainingWords() },
        private val holds: EntryHoldRepository = EntryHoldRepository.NONE,
        private val clock: Clock = Clock.systemDefaultZone(),
    ) {
        /**
         * The learned words of [language], in alphabetical order of the lemma in its locale, so
         * nouns are not grouped by their article. Leading punctuation is skipped, so *¿qué tal?*
         * stands among the q's. Equal lemmas are ordered by entry id.
         */
        suspend fun learnedWords(language: LanguageModule): List<LearnedWord> {
            val holdById = holds.active(clock.instant()).associateBy { it.entryId }
            val learned =
                progressRepository
                    .allProgress()
                    .filter { it.status in SHOWN_STATUSES }
                    .associate { it.entryId to it.status }
            val statusById = learned + (holdById.keys - learned.keys).associateWith { LearningStatus.UNKNOWN }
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
                        hold = holdById[entry.id]?.kind,
                        returnsOn = holdById[entry.id]?.until?.atZone(clock.zone)?.toLocalDate(),
                    )
                }
        }

        private companion object {
            val SHOWN_STATUSES = setOf(LearningStatus.IN_TRAINING, LearningStatus.MASTERED)
        }
    }
