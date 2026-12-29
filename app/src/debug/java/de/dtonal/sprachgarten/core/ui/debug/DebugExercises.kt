package de.dtonal.sprachgarten.core.ui.debug

import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.session.Exercise
import de.dtonal.sprachgarten.core.session.ExerciseBuilder
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.api.LanguageModule
import java.time.Instant
import java.util.Locale
import javax.inject.Inject
import kotlin.random.Random

/**
 * The feedback the debug mode shows for any answer (SG-44): the real grade, or a forced one to check
 * how the training screen shows it.
 */
enum class DebugFeedback(
    val forced: Grade?,
) {
    REAL(null),
    CORRECT(Grade.CORRECT),
    NEAR_MISS(Grade(AnswerResult.NEAR_MISS, setOf(AnswerCategory.TYPO))),
    WRONG(Grade.WRONG),
    OTHER_MATCHING_WORD(Grade.OTHER_MATCHING_WORD),
    ;

    companion object {
        /** The feedback named [name] (case ignored, e.g. `near_miss`), [REAL] if none matches. */
        fun parse(name: String?): DebugFeedback =
            entries.firstOrNull { it.name.equals(name?.trim(), ignoreCase = true) } ?: REAL
    }
}

/**
 * Builds single exercises of any stage for the debug mode (SG-44), without a session and without
 * learning progress. Pure logic; nothing here reads or writes the learner database.
 */
class DebugExercises
    @Inject
    constructor(
        private val ladder: LadderRules,
        private val exerciseRules: ExerciseRules,
        private val builder: ExerciseBuilder,
    ) {
        /** The stages of the ladder (doc-4 R2). */
        val stages: IntRange get() = ladder.minStage..ladder.maxStage

        /** Entries that can be asked on [stage]: all, on the highest stage only those with a usable sentence. */
        fun candidates(
            entries: List<LexiconEntry>,
            stage: Int,
            language: LanguageModule,
        ): List<LexiconEntry> {
            require(stage in stages) { "Stage $stage is not on the ladder $stages." }
            return if (stage < ladder.maxStage) {
                entries
            } else {
                entries.filter { exerciseRules.finalStage(it, language) == ladder.maxStage }
            }
        }

        /**
         * [candidates] matching [query] by id, lemma or main meaning (case ignored); an exact id or
         * lemma first, otherwise in the given order. A blank query matches all.
         */
        fun matching(
            candidates: List<LexiconEntry>,
            query: String?,
        ): List<LexiconEntry> {
            val wanted = query?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (wanted.isEmpty()) return candidates
            val hits =
                candidates.filter {
                    it.id.lowercase(Locale.ROOT) == wanted ||
                        it.lemma.lowercase(Locale.ROOT).contains(wanted) ||
                        it.mainMeaning.lowercase(Locale.ROOT).contains(wanted)
                }
            return hits.sortedBy {
                if (it.id.lowercase(Locale.ROOT) == wanted ||
                    it.lemma.lowercase(Locale.ROOT) == wanted
                ) {
                    0
                } else {
                    1
                }
            }
        }

        /** The best match for [query] among [candidates], or a random candidate for a blank query. */
        fun pick(
            candidates: List<LexiconEntry>,
            query: String?,
            random: Random = Random.Default,
        ): LexiconEntry? =
            if (query.isNullOrBlank()) {
                candidates.randomOrNull(random)
            } else {
                matching(candidates, query).firstOrNull()
            }

        /**
         * The exercise of [stage] on [entry], as if the entry had reached that stage. The progress
         * passed to the builder exists only here and is never stored.
         *
         * @param all entries of the language, the pool for distractors
         * @param wordCells form table of [entry], so the gap is graded as in the training (doc-11 G14.4)
         */
        fun build(
            entry: LexiconEntry,
            stage: Int,
            language: LanguageModule,
            all: Collection<LexiconEntry>,
            speechAvailable: Boolean,
            wordCells: List<FormCell> = emptyList(),
            random: Random = Random.Default,
        ): ExerciseTask {
            require(stage in stages) { "Stage $stage is not on the ladder $stages." }
            val progress = EntryProgress(entry.id, stage, LearningStatus.IN_TRAINING, FsrsCard.new(Instant.EPOCH))
            return builder.build(
                exercise = Exercise(entry.id, ExerciseOccasion.DUE),
                entry = entry,
                progress = progress,
                language = language,
                candidates = all,
                speechAvailable = speechAvailable,
                // The test screen has no "ohne Ton"; it shows the exercises as they come with sound.
                soundOff = false,
                lastSentenceIndex = null,
                // The test screen shows every exercise, whatever units are unlocked (doc-11 G11.2).
                visibility = SentenceVisibility.EVERYTHING,
                wordCells = wordCells,
                random = random,
            )
        }

        /** The forced grade of [feedback], or the real grade of [input] to [task]. */
        fun grade(
            task: ExerciseTask,
            input: String,
            lexicon: AnswerLexicon,
            feedback: DebugFeedback,
        ): Grade = feedback.forced ?: builder.grade(task, input, lexicon)

        /** The other words behind a wrong answer, as the training names them (doc-17 D3). */
        fun confusedWith(
            task: ExerciseTask,
            input: String,
            grade: Grade,
            lexicon: AnswerLexicon,
        ) = builder.confusedWith(task, input, grade, lexicon)
    }
