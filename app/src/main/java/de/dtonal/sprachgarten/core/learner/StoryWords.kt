package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry

/** What tapping a word of a story shows (doc-12 I3.3). */
sealed interface WordInfo {
    /**
     * The word is in the lexicon; its data has priority over the glossary.
     *
     * @property baseForm the base form as the app shows it, nouns with article (*la casa*)
     * @property cells learner-facing names of the cells the word can be (*yo · Indefinido*); empty
     *   for a lemma, an alternative or a phrase
     * @property target the entry is a target word of the story (I3.2)
     */
    data class Lexicon(
        val entryId: String,
        val baseForm: String,
        val meaning: String,
        val cells: List<String>,
        val target: Boolean,
    ) : WordInfo

    /**
     * An own word of the learner (personal.db, doc-3 E20) in training or mastered, with its own data;
     * the lexicon has priority over it, it has priority over the glossary.
     *
     * @property cells as for [Lexicon], from the own forms of the word
     */
    data class Personal(
        val entryId: String,
        val baseForm: String,
        val meaning: String,
        val cells: List<String>,
    ) : WordInfo

    /** Neither in the lexicon nor an own word: the explanation from the glossary of the story ("Erklärung von der KI"). */
    data class Glossary(
        val lemma: String,
        val meaning: String,
    ) : WordInfo
}

/**
 * A word of a story sentence that can be tapped: one or more tokens of the sentence.
 *
 * @property form the normalized word, as logged with a tap (doc-12 I11.2)
 * @property info null if neither lexicon nor glossary know it
 */
data class StoryWord(
    val form: String,
    val info: WordInfo?,
)

/**
 * A piece of a story sentence as shown: a token with its punctuation, split at white space.
 *
 * @property word index into [StorySentenceWords.words]; null for a name or a number
 */
data class StoryToken(
    val text: String,
    val word: Int?,
)

/** A sentence of a story split into tokens and the words they make up. */
data class StorySentenceWords(
    val tokens: List<StoryToken>,
    val words: List<StoryWord>,
)

/**
 * Splits the sentences of a story into tappable words with the data of doc-12 I3.3: base form,
 * German main meaning and for an inflected form its cell, from the lexicon if the word is there,
 * else from the own words of the learner, otherwise from the glossary of the story. Stories in the archive are not checked again (I3.5), so
 * a word can show other data after a lexicon update than when it was first read.
 *
 * @param index lexicon of the language with the known own words and their forms, built once per lexicon
 * @param catalog the grammar units of the language in the lexicon
 * @param personalEntries ids of the own words in [index]
 */
class StoryWords(
    private val index: FormIndex,
    catalog: Collection<GrammarUnit>,
    learner: AiLearnerState,
    private val personalEntries: Set<String> = emptySet(),
) {
    private val matcher = FormMatcher(index, learner.knownEntries, SentenceVisibility(catalog, learner.unlockedUnits))

    /**
     * @param names proper names of the story; they are no words (I7.2)
     * @param glossary explanations of the words that are not known
     * @param targetWords ids of the target words of the story
     */
    fun split(
        sentence: String,
        names: Collection<String>,
        glossary: Collection<GlossaryEntry>,
        targetWords: Set<String>,
    ): StorySentenceWords {
        val tokens = sentence.trim().split(WHITESPACE).filter { it.isNotEmpty() }
        val matches = matcher.matchTokens(tokens, names)
        val glossaryByForm = glossary.associateBy { index.normalize(it.form) }
        val wordOfToken = arrayOfNulls<Int>(tokens.size)
        matches.forEachIndexed { word, match -> match.tokens.forEach { wordOfToken[it] = word } }
        return StorySentenceWords(
            tokens = tokens.mapIndexed { i, text -> StoryToken(text, wordOfToken[i]) },
            words =
                matches.map { match ->
                    StoryWord(match.word.form, info(match.word, glossaryByForm, targetWords))
                },
        )
    }

    private fun info(
        word: MatchedWord,
        glossary: Map<String, GlossaryEntry>,
        targetWords: Set<String>,
    ): WordInfo? {
        // Known readings first, then the lexicon before own words, then target words, then the most
        // frequent entry.
        val readings = word.knownReadings.ifEmpty { word.readings }
        val entry =
            readings
                .mapNotNull { index.entries[it.entryId] }
                .distinct()
                .sortedWith(
                    compareBy({ it.id in personalEntries }, { it.id !in targetWords }, { it.rank }, { it.id }),
                ).firstOrNull()
        if (entry == null) {
            val explained = glossary[word.form] ?: return null
            return WordInfo.Glossary(explained.lemma, explained.meaning)
        }
        return entryInfo(entry, readings, targetWords)
    }

    /** The data of [entry] with the cells of those [readings] that belong to it. */
    internal fun entryInfo(
        entry: LexiconEntry,
        readings: Collection<Reading>,
        targetWords: Set<String> = emptySet(),
    ): WordInfo {
        val language = index.language
        val baseForm = language.displayForm(entry.lemma, entry.partOfSpeech, entry.genders, entry.articles)
        val cells =
            readings
                .filter { it.entryId == entry.id }
                .mapNotNull { it.cell }
                .distinct()
                .sorted()
                .map(language::cellLabel)
        if (entry.id in personalEntries) return WordInfo.Personal(entry.id, baseForm, entry.mainMeaning, cells)
        return WordInfo.Lexicon(entry.id, baseForm, entry.mainMeaning, cells, target = entry.id in targetWords)
    }

    private companion object {
        val WHITESPACE = Regex("""\s+""")
    }
}
