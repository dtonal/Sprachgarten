package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.comparisonKey
import kotlin.random.Random

/**
 * What the exercises of a photo lesson need per word (doc-13 P7.1): the entry it is practised with,
 * the options of "Erkennen", the accepted answers and the grading after doc-4 R6, R7.2 and R8.2.
 * Grading runs offline and changes no learning state (P3.3).
 *
 * A found word is practised with its entry from [index]: lemma, alternatives, meanings, gender and
 * form table come from the lexicon or the own word. A word that is not found, or ambiguous without a
 * pick, is practised with what the service gave: lemma and `alternatives` as accepted answers, its
 * meaning and gender (P4.1).
 *
 * @param index the index the lesson was checked with
 */
class PhotoLessonPractice(
    val lesson: CheckedPhotoLesson,
    private val index: FormIndex,
    private val rules: LadderRules = LadderRules.DEFAULT,
) {
    private val grader = AnswerGrader(rules)
    private val picker = DistractorPicker(rules)

    /** The entry each word of the lesson is practised with, by [PhotoLessonWord.number]. */
    val entries: Map<Int, LexiconEntry> =
        lesson.words.associate { word -> word.number to (word.entryId?.let(index.entries::get) ?: word.aiEntry()) }

    private val answers =
        AnswerLexicon(index.entries.values + entries.values.filter { it.id !in index.entries }, index.language)

    /** The entry of word [number]. */
    fun entry(number: Int): LexiconEntry = entries.getValue(number)

    /** Whether the word comes from the service only, so the exercise shows "Erklärung von der KI" (P4.1). */
    fun isExplainedByAi(number: Int): Boolean = entry(number).id !in index.entries

    /**
     * Options of "Erkennen": the main meaning and up to `distractorCount` distractors in random
     * order. Distractors are first meanings of other words of the lesson with the same part of
     * speech, then of other words of the lesson, then from the lexicon after doc-4 R9 (P7.1).
     */
    fun options(
        number: Int,
        random: Random = Random.Default,
    ): List<String> {
        val entry = entry(number)
        val shown = mutableSetOf(meaningKey(entry.mainMeaning))
        val own = entry.meanings.mapTo(mutableSetOf(), ::meaningKey)
        val chosen = mutableListOf<LexiconEntry>()

        fun take(pool: List<LexiconEntry>) {
            pool.forEach { candidate ->
                if (chosen.size < rules.distractorCount &&
                    isClearlyWrong(entry, own, candidate) &&
                    shown.add(meaningKey(candidate.mainMeaning))
                ) {
                    chosen += candidate
                }
            }
        }

        val others = entries.filterKeys { it != number }.values.toList()
        val (samePos, otherPos) = others.partition { it.partOfSpeech == entry.partOfSpeech }
        take(samePos.shuffled(random))
        take(otherPos.shuffled(random))
        if (chosen.size < rules.distractorCount) {
            val lessonIds = entries.values.mapTo(mutableSetOf()) { it.id }
            take(picker.pick(entry, index.entries.values.filter { it.id !in lessonIds }, index.language, random))
        }
        return (chosen.map { it.mainMeaning } + entry.mainMeaning).shuffled(random)
    }

    /** "Erkennen": the chosen German option (doc-4 R9, stage 1). */
    fun gradeRecognize(
        number: Int,
        chosenMeaning: String,
    ): Grade = grader.gradeChoice(entry(number), chosenMeaning)

    /** "Abrufen": the Spanish lemma typed for the meaning, nouns with article if the gender is known (R7, R7.2). */
    fun gradeRecall(
        number: Int,
        input: String,
    ): Grade = grader.gradeRecall(entry(number), input, answers)

    /** "Im Satz": the form typed into the gap of the sentence of the word (R8.2); null if it has none. */
    fun gradeSentence(
        number: Int,
        input: String,
    ): Grade? {
        val sentence = lesson.sentenceOf(number) ?: return null
        val entry = entry(number)
        return grader.gradeGap(entry, sentence.sentence, input, answers, index.formTables[entry.id].orEmpty())
    }

    /** Answers "Abrufen" accepts: lemma and alternatives, nouns with their articles (R7.1, R7.2). */
    fun acceptedRecall(number: Int): List<String> {
        val entry = entry(number)
        val articles = index.language.displayArticles(entry.genders, entry.articles)
        val lemmas = (listOf(entry.lemma) + entry.alternatives).distinctBy(index::normalize)
        return if (entry.isNoun && articles.isNotEmpty()) {
            lemmas.flatMap { lemma -> articles.map { "$it $lemma" } }
        } else {
            lemmas
        }
    }

    /** Answers "Im Satz" accepts: the marked form and the further fitting forms (P6.3); empty without a sentence. */
    fun acceptedSentence(number: Int): List<String> = lesson.sentenceOf(number)?.acceptedForms.orEmpty()

    /** doc-4 R9: no synonym, no shared meaning, not the word itself. */
    private fun isClearlyWrong(
        entry: LexiconEntry,
        ownMeanings: Set<String>,
        candidate: LexiconEntry,
    ): Boolean =
        candidate.id != entry.id &&
            candidate.meanings.isNotEmpty() &&
            candidate.id !in entry.synonyms &&
            entry.id !in candidate.synonyms &&
            candidate.meanings.none { meaningKey(it) in ownMeanings }

    private fun meaningKey(meaning: String) = meaning.comparisonKey()
}
