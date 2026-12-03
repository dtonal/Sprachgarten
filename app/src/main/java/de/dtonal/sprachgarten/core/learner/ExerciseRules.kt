package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.lang.api.LanguageModule
import javax.inject.Inject
import kotlin.random.Random

/** Final stage of an entry and choice of the gap sentence (doc-4 R2, R8.1, R10). */
class ExerciseRules
    @Inject
    constructor(
        private val rules: LadderRules,
    ) {
        /**
         * Indices of the sentences of [entry] usable for the gap exercise: with a German translation
         * and a marked form shorter than the whole sentence (R8.1). Punctuation and case are ignored,
         * so a phrase that is a whole sentence by itself (*[[¿Qué tal?]]*) is not usable.
         */
        fun usableSentences(
            entry: LexiconEntry,
            language: LanguageModule,
        ): List<Int> = entry.examples.indices.filter { isUsable(entry.examples[it], language) }

        /** Final stage: the highest stage, or one below it without a usable sentence (R2, R10). */
        fun finalStage(
            entry: LexiconEntry,
            language: LanguageModule,
        ): Int =
            if (usableSentences(entry, language).isEmpty()) {
                (rules.maxStage - 1).coerceAtLeast(rules.minStage)
            } else {
                rules.maxStage
            }

        /**
         * Picks a usable sentence at random, if possible not [lastIndex], the one shown last in this
         * session (R8.1). Null if the entry has no usable sentence.
         */
        fun pickSentence(
            entry: LexiconEntry,
            language: LanguageModule,
            lastIndex: Int?,
            random: Random = Random.Default,
        ): Int? {
            val usable = usableSentences(entry, language)
            val candidates = usable.filter { it != lastIndex }.ifEmpty { usable }
            return if (candidates.isEmpty()) null else candidates.random(random)
        }

        private fun isUsable(
            sentence: ExampleSentence,
            language: LanguageModule,
        ): Boolean {
            if (sentence.translation.isBlank()) return false
            val form = TextNormalizer.basic(sentence.form, language)
            val whole = TextNormalizer.basic(sentence.plainText, language)
            return form.isNotEmpty() && form.length < whole.length
        }
    }
