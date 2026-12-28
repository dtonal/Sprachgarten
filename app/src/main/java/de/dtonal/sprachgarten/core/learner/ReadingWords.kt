package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.ReadingWordAction.COLLECT
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.RESERVE
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.TAKE_OVER_AS_OWN
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.WITHDRAW_FINDING
import de.dtonal.sprachgarten.core.learner.ReadingWordAction.WITHDRAW_RESERVATION
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry

/** What a tappable word of a reading text stands for (doc-15 T4.2). */
sealed interface ReadingWordTarget {
    /** An active lexicon entry or an own word (`personal:es:…`). */
    data class Entry(
        val entryId: String,
    ) : ReadingWordTarget

    /** Neither in the lexicon nor an own word, but in the glossary of the text. */
    data class Glossary(
        val number: Int,
    ) : ReadingWordTarget

    /** Found nowhere: the card points to the translation of the sentence (T4.2). */
    data object None : ReadingWordTarget
}

/**
 * A tappable word of a reading sentence.
 *
 * @property form the normalized word
 * @property info what the card shows; null for [ReadingWordTarget.None]
 */
data class ReadingWord(
    val form: String,
    val target: ReadingWordTarget,
    val info: WordInfo?,
)

/**
 * A sentence of a reading text split into tokens and words (doc-15 T4.2). Tokens of placeholders,
 * names and numbers have no word.
 *
 * @property sentence the [ReadingSentence.number]
 * @property tokens as for stories; [StoryToken.word] indexes [words]
 */
data class ReadingSentenceWords(
    val sentence: Int,
    val tokens: List<StoryToken>,
    val words: List<ReadingWord>,
)

/**
 * The words of a reading text, matched with the lexicon and the own words of now (T4.3).
 *
 * @property glossaryEntries for a glossary word whose lemma is an entry of the same part of speech,
 *   by [ReadingGlossaryWord.number], the id of that entry; such a word counts as found
 */
data class ReadingTextWords(
    val sentences: List<ReadingSentenceWords>,
    val glossaryEntries: Map<Int, String>,
) {
    /** The words of all sentences in reading order. */
    val words: List<ReadingWord> get() = sentences.flatMap { it.words }
}

/**
 * The learner's state of an entry, as far as reading texts need it (doc-15 T5.2).
 *
 * @property mark paused, blocked or ignored (doc-4 R5.1), see [PhotoLessonReview.mark]
 * @property reserved the entry is on the waiting list (doc-3 E20)
 */
data class ReadingEntryState(
    val status: LearningStatus = LearningStatus.UNKNOWN,
    val mark: PhotoWordMark? = null,
    val reserved: Boolean = false,
)

/** The rows of the table in doc-15 T5.2, split by who made the reservation or finding. */
enum class ReadingWordState {
    /** Found, without progress: "Zum Training vormerken". */
    NEW,

    /** Found and reserved by this text, still without progress: "Vorgemerkt" with "Zurücknehmen". */
    RESERVED_HERE,

    /** Found and reserved before: "Schon vorgemerkt, der Platz bleibt" (doc-13 P3.3). */
    RESERVED_BEFORE,

    /** Found, in training or mastered: the status, no action. */
    KNOWN,

    /** Paused, blocked or ignored: the mark, no action; brought back under "Meine Wörter". */
    MARKED,

    /** Not found, in the glossary: "Für das Lexikon sammeln" and "Als eigenes Wort übernehmen". */
    COLLECTABLE,

    /** Not found, collected by this text: "Zurücknehmen" and "Als eigenes Wort übernehmen". */
    COLLECTED_HERE,

    /** Not found and no data: "Als eigenes Wort übernehmen". */
    NO_INFO,
}

/** What Person A can do with a word of a reading text (doc-15 T5.2 to T5.4). */
enum class ReadingWordAction {
    RESERVE,
    WITHDRAW_RESERVATION,
    COLLECT,
    WITHDRAW_FINDING,
    TAKE_OVER_AS_OWN,
}

/**
 * What the card of a word shows (doc-15 T5.2): its state, the actions in the order of the table and,
 * for a found word, its status and mark.
 */
data class ReadingWordCard(
    val state: ReadingWordState,
    val actions: List<ReadingWordAction>,
    val status: LearningStatus? = null,
    val mark: PhotoWordMark? = null,
)

/**
 * What a reading text put on the waiting list and the collection list itself (doc-15 T5.4), stored
 * with the text in the content DB (T8). Only these can be withdrawn; if the record gets lost,
 * reservations and wishes simply stay.
 *
 * @property reserved entry ids this text reserved
 * @property collected numbers of the glossary words this text collected
 */
data class ReadingTakeovers(
    val reserved: Set<String> = emptySet(),
    val collected: Set<Int> = emptySet(),
) {
    /** The card of a word with [target]; [state] is that of the entry, for [ReadingWordTarget.Entry]. */
    fun card(
        target: ReadingWordTarget,
        state: ReadingEntryState = ReadingEntryState(),
    ): ReadingWordCard =
        when (target) {
            is ReadingWordTarget.Entry -> {
                entryCard(target.entryId, state)
            }

            is ReadingWordTarget.Glossary -> {
                if (target.number in collected) {
                    ReadingWordCard(ReadingWordState.COLLECTED_HERE, listOf(WITHDRAW_FINDING, TAKE_OVER_AS_OWN))
                } else {
                    ReadingWordCard(ReadingWordState.COLLECTABLE, listOf(COLLECT, TAKE_OVER_AS_OWN))
                }
            }

            ReadingWordTarget.None -> {
                ReadingWordCard(ReadingWordState.NO_INFO, listOf(TAKE_OVER_AS_OWN))
            }
        }

    private fun entryCard(
        entryId: String,
        state: ReadingEntryState,
    ): ReadingWordCard {
        val mark = state.mark ?: PhotoWordMark.IGNORED.takeIf { state.status == LearningStatus.IGNORED }
        val (cardState, actions) =
            when {
                mark != null -> ReadingWordState.MARKED to emptyList()
                state.status != LearningStatus.UNKNOWN -> ReadingWordState.KNOWN to emptyList()
                state.reserved && entryId in reserved -> ReadingWordState.RESERVED_HERE to listOf(WITHDRAW_RESERVATION)
                state.reserved -> ReadingWordState.RESERVED_BEFORE to emptyList()
                else -> ReadingWordState.NEW to listOf(RESERVE)
            }
        return ReadingWordCard(cardState, actions, state.status, mark)
    }

    /**
     * The record after [action] on a word with [target]; null if the card does not offer it (T5.2,
     * T5.4), e.g. withdrawing a reservation made before this text or of a word that has progress by
     * now. The caller changes the waiting list or the collection list only for a non-null result.
     * Taking a word over as an own word changes nothing here; the own word stays (T5.4).
     */
    fun apply(
        action: ReadingWordAction,
        target: ReadingWordTarget,
        state: ReadingEntryState = ReadingEntryState(),
    ): ReadingTakeovers? {
        if (action !in card(target, state).actions) return null
        return when (action) {
            RESERVE -> copy(reserved = reserved + (target as ReadingWordTarget.Entry).entryId)
            WITHDRAW_RESERVATION -> copy(reserved = reserved - (target as ReadingWordTarget.Entry).entryId)
            COLLECT -> copy(collected = collected + (target as ReadingWordTarget.Glossary).number)
            WITHDRAW_FINDING -> copy(collected = collected - (target as ReadingWordTarget.Glossary).number)
            TAKE_OVER_AS_OWN -> this
        }
    }
}

/**
 * The list "Wörter aus diesem Text" (doc-15 T5.5), nothing ticked.
 *
 * @property newWords "Neu für dich": lexicon entry ids, most frequent first
 * @property notInLexicon "Nicht im Lexikon": glossary numbers in the order of the text
 */
data class ReadingSuggestions(
    val newWords: List<String>,
    val notInLexicon: List<Int>,
)

/**
 * Matches the words of a reading text with the lexicon, the own words and the glossary (doc-15
 * T4.2, T4.3) and builds the suggestions (T5.5). Build it for one lexicon state and learner state,
 * each time a text is opened, so a word added to the lexicon meanwhile is found.
 *
 * Reading answers carry no list of names. A word found nowhere that starts with a capital letter
 * and is not the first of its sentence counts as a proper name and cannot be tapped (T4.2).
 *
 * @param index lexicon and own words of the language, as for stories
 * @param personalEntries ids of the own words in [index]
 */
class ReadingWords(
    private val index: FormIndex,
    catalog: Collection<GrammarUnit>,
    learner: AiLearnerState,
    private val personalEntries: Set<String> = emptySet(),
    private val rules: ReadingRules = ReadingRules.DEFAULT,
) {
    private val story = StoryWords(index, catalog, learner, personalEntries)

    fun assign(text: CheckedReadingText): ReadingTextWords {
        val glossaryEntries =
            text.glossary
                .mapNotNull { word -> glossaryEntry(word)?.let { word.number to it } }
                .toMap()
        val glossaryByForm = mutableMapOf<String, ReadingGlossaryWord>()
        text.glossary.forEach { glossaryByForm.putIfAbsent(index.normalize(it.form), it) }
        val sentences = text.sentences.map { split(it, glossaryByForm, glossaryEntries) }
        return ReadingTextWords(sentences, glossaryEntries)
    }

    private fun split(
        sentence: ReadingSentence,
        glossary: Map<String, ReadingGlossaryWord>,
        glossaryEntries: Map<Int, String>,
    ): ReadingSentenceWords {
        val placeholders = ReadingPlaceholders.ALL.filter { it in sentence.text }
        val split = story.split(sentence.text, placeholders, emptyList(), emptySet())
        val words = mutableListOf<ReadingWord>()
        val newIndex = arrayOfNulls<Int>(split.words.size)
        split.words.forEachIndexed { i, word ->
            val first = split.tokens.indexOfFirst { it.word == i }
            val reading = word(word, glossary, glossaryEntries) ?: return@forEachIndexed
            if (reading.target == ReadingWordTarget.None && first > 0 && capitalized(split.tokens[first].text)) {
                return@forEachIndexed
            }
            newIndex[i] = words.size
            words += reading
        }
        val tokens =
            split.tokens.map { token ->
                val word = token.word?.let { newIndex[it] }?.takeUnless { ReadingPlaceholders.containsAny(token.text) }
                StoryToken(token.text, word)
            }
        return ReadingSentenceWords(sentence.number, tokens, words)
    }

    /** T4.2: lexicon, else own word, else glossary (its lemma may be an entry), else nothing. */
    private fun word(
        word: StoryWord,
        glossary: Map<String, ReadingGlossaryWord>,
        glossaryEntries: Map<Int, String>,
    ): ReadingWord? {
        when (val info = word.info) {
            is WordInfo.Lexicon -> return ReadingWord(word.form, ReadingWordTarget.Entry(info.entryId), info)
            is WordInfo.Personal -> return ReadingWord(word.form, ReadingWordTarget.Entry(info.entryId), info)
            is WordInfo.Glossary, null -> Unit
        }
        val explained = glossary[word.form] ?: return ReadingWord(word.form, ReadingWordTarget.None, null)
        val entry = glossaryEntries[explained.number]?.let(index.entries::get)
        if (entry != null) {
            return ReadingWord(word.form, ReadingWordTarget.Entry(entry.id), story.entryInfo(entry, emptyList()))
        }
        return ReadingWord(
            word.form,
            ReadingWordTarget.Glossary(explained.number),
            WordInfo.Glossary(explained.lemma, explained.meaning),
        )
    }

    /**
     * The entry a glossary word is, if any: by its form, else by its lemma among lemmas and
     * alternatives, only of its part of speech; the lexicon before own words, then by frequency.
     */
    private fun glossaryEntry(word: ReadingGlossaryWord): String? {
        fun entries(
            text: String,
            lemmaOnly: Boolean,
        ): List<LexiconEntry> =
            index
                .readingsFor(index.words(text))
                .filter { !lemmaOnly || it.cell == null }
                .mapNotNull { index.entries[it.entryId] }
                .filter { it.kind == EntryKind.WORD && it.partOfSpeech == word.partOfSpeech }
        return entries(word.form, lemmaOnly = false)
            .ifEmpty { entries(word.lemma, lemmaOnly = true) }
            .minWithOrNull(compareBy({ it.id in personalEntries }, { it.rank }, { it.id }))
            ?.id
    }

    /**
     * T5.5: up to [ReadingRules.readingMaxSuggestions] lexicon entries of the text without progress,
     * hold, "ignoriert" or reservation, most frequent first; then up to
     * [ReadingRules.readingMaxWishSuggestions] glossary words that are neither in the lexicon nor
     * own words, in the order of the text. Own words are not suggested, they have no rank. Computed
     * when the text is opened; a word reserved from the list stays on it until the next opening.
     *
     * @param states the learner's state by entry id; a missing entry has no progress
     */
    fun suggestions(
        text: CheckedReadingText,
        words: ReadingTextWords,
        states: Map<String, ReadingEntryState>,
    ): ReadingSuggestions {
        val newWords =
            words.words
                .mapNotNull { (it.target as? ReadingWordTarget.Entry)?.entryId }
                .distinct()
                .filter { it !in personalEntries && (states[it] ?: NO_PROGRESS) == NO_PROGRESS }
                .mapNotNull(index.entries::get)
                .sortedWith(compareBy({ it.rank }, { it.id }))
                .take(rules.readingMaxSuggestions)
                .map { it.id }
        // Glossary words as tapped, in the order of the text; then those no single word stands for
        // (e.g. a form of several words), in the order of the glossary.
        val tapped = words.words.mapNotNull { (it.target as? ReadingWordTarget.Glossary)?.number }
        val forms = words.words.mapTo(mutableSetOf()) { it.form }
        val untapped =
            text.glossary
                .filter { it.number !in words.glossaryEntries && index.normalize(it.form) !in forms }
                .map { it.number }
        val notInLexicon = (tapped + untapped).distinct().take(rules.readingMaxWishSuggestions)
        return ReadingSuggestions(newWords, notInLexicon)
    }

    private fun capitalized(token: String): Boolean = token.firstOrNull(Char::isLetter)?.isUpperCase() == true

    private companion object {
        /** No progress, no hold, not ignored, not reserved: a word "Neu für dich". */
        val NO_PROGRESS = ReadingEntryState()
    }
}
