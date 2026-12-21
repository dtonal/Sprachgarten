package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.api.LanguageModule
import javax.inject.Inject
import kotlin.random.Random

/** Final stage of an entry and choice of the gap sentence (doc-4 R2, R8.1, R10, doc-11 G11.4). */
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

        /**
         * Indices of the sentences of [entry] for the gap exercise of the word ladder: the usable ones
         * (R8.1), for a verb only those whose marked form is its infinitive, the lemma or an
         * alternative (doc-11 G11.4). Sentences with a conjugated verb serve the form units.
         */
        fun gapSentences(
            entry: LexiconEntry,
            language: LanguageModule,
        ): List<Int> {
            val usable = usableSentences(entry, language)
            if (entry.partOfSpeech != PartOfSpeech.VERB) return usable
            val lemmaForms = AnswerLexicon.lemmaForms(entry, language)
            return usable.filter {
                TextNormalizer.normalize(entry.examples[it].form, language, entry.partOfSpeech) in lemmaForms
            }
        }

        /**
         * Final stage: the highest stage if the entry has a gap sentence, otherwise one below it
         * (R2, R10); for a verb without an infinitive sentence `verbFinalStageWithoutInfinitiveSentence`
         * (doc-11 G11.4). It does not depend on which sentences are visible (G11.4), so "mastered"
         * stays stable when units are unlocked later.
         */
        fun finalStage(
            entry: LexiconEntry,
            language: LanguageModule,
        ): Int =
            when {
                gapSentences(entry, language).isNotEmpty() -> rules.maxStage
                entry.partOfSpeech == PartOfSpeech.VERB -> rules.verbFinalStageWithoutInfinitiveSentence
                else -> (rules.maxStage - 1).coerceAtLeast(rules.minStage)
            }

        /**
         * Gap sentences ([gapSentences]) of [entry] that may be shown now (doc-11 G11.2). Unlike the
         * final stage, which counts every gap sentence, this depends on the unlocked units: an entry
         * on stage 4 without a visible sentence gets the substitute exercise (G11.4).
         */
        fun visibleGapSentences(
            entry: LexiconEntry,
            language: LanguageModule,
            visibility: SentenceVisibility,
        ): List<Int> = gapSentences(entry, language).filter { visibility.isVisible(entry.examples[it].units) }

        /**
         * Picks a visible gap sentence ([visibleGapSentences]) at random, if possible not
         * [lastIndex], the one shown last in this session (R8.1). Null if the entry has none.
         */
        fun pickSentence(
            entry: LexiconEntry,
            language: LanguageModule,
            lastIndex: Int?,
            visibility: SentenceVisibility,
            random: Random = Random.Default,
        ): Int? {
            val usable = visibleGapSentences(entry, language, visibility)
            val candidates = usable.filter { it != lastIndex }.ifEmpty { usable }
            return if (candidates.isEmpty()) null else candidates.random(random)
        }

        /**
         * The base form shown as a hint next to the gap of [sentence] (R8.1), e.g. *hablar* for
         * *Ayer ___ con mi madre.* Null if an accepted answer of the gap (the marked form or one of
         * the other forms, R8.2) equals the lemma or an alternative after normalization (R6.1):
         * the hint would give the solution away.
         */
        fun gapHint(
            entry: LexiconEntry,
            sentence: ExampleSentence,
            language: LanguageModule,
        ): String? = entry.gapHint(listOf(sentence.form) + sentence.otherForms, language)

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

/** Shared by word and grammar gaps, including accepted alternatives (R8.1). */
internal fun LexiconEntry.gapHint(
    answers: List<String>,
    language: LanguageModule,
): String? {
    val lemmaForms = AnswerLexicon.lemmaForms(this, language)
    return lemma.takeUnless { answers.any { TextNormalizer.normalize(it, language, partOfSpeech) in lemmaForms } }
}
