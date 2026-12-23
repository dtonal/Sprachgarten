package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.api.LanguageModule

/**
 * One way the lexicon can read a word or a sequence of words (doc-12 I7.3).
 *
 * @property cell the form table cell, or null for a lemma, an alternative or a form of a phrase
 * @property units units the reading needs: those of [cell], empty otherwise
 */
data class Reading(
    val entryId: String,
    val cell: String? = null,
    val units: Set<String> = emptySet(),
)

/**
 * Lookup from normalized word sequences to their readings, built from the data the lexicon database
 * already has: lemmas, alternatives, form tables and the forms of fixed phrases (doc-12 I7.3). Build
 * it once per lexicon and language, not per check.
 *
 * @param entries the active entries of one language
 * @param formTables form table per entry id (doc-11 G15.1)
 */
class FormIndex(
    entries: Collection<LexiconEntry>,
    formTables: Map<String, List<FormCell>>,
    val language: LanguageModule,
) {
    /** Active entries by id. */
    val entries: Map<String, LexiconEntry> = entries.filterNot { it.deprecated }.associateBy { it.id }

    /** Form table per entry id. */
    val formTables: Map<String, List<FormCell>> = formTables.filterKeys { it in this.entries }

    private val phrases = mutableMapOf<List<String>, MutableSet<String>>()
    private val forms = mutableMapOf<List<String>, MutableSet<Reading>>()
    private val formsByEntry = mutableMapOf<String, MutableSet<String>>()

    /** Longest phrase in words. */
    val longestPhrase: Int

    /** Longest form, lemma or alternative of a word in words. */
    val longestForm: Int

    init {
        this.entries.values.forEach { entry ->
            val pos = entry.partOfSpeech
            val lemmas = listOf(entry.lemma) + entry.alternatives
            if (entry.kind == EntryKind.PHRASE) {
                // I7.3 step 1: the lemma or the marked form of one of its example sentences
                (lemmas + entry.examples.map { it.form }).forEach { form ->
                    val key = key(form, pos) ?: return@forEach
                    phrases.getOrPut(key) { mutableSetOf() } += entry.id
                    formsByEntry.getOrPut(entry.id) { mutableSetOf() } += key.joinToString(" ")
                }
            } else {
                lemmas.forEach { add(it, pos, Reading(entry.id)) }
                this.formTables[entry.id].orEmpty().forEach { add(it.form, pos, Reading(entry.id, it.cell, it.units)) }
            }
        }
        longestPhrase = phrases.keys.maxOfOrNull { it.size } ?: 0
        longestForm = forms.keys.maxOfOrNull { it.size } ?: 0
    }

    private fun add(
        form: String,
        partOfSpeech: PartOfSpeech?,
        reading: Reading,
    ) {
        val key = key(form, partOfSpeech) ?: return
        forms.getOrPut(key) { mutableSetOf() } += reading
        formsByEntry.getOrPut(reading.entryId) { mutableSetOf() } += key.joinToString(" ")
    }

    private fun key(
        form: String,
        partOfSpeech: PartOfSpeech?,
    ): List<String>? =
        TextNormalizer
            .normalize(form, language, partOfSpeech)
            .split(' ')
            .filter { it.isNotEmpty() }
            .ifEmpty { null }

    /**
     * A new index with [extra] entries besides these, e.g. the words of a photo lesson that the
     * lexicon lacks (doc-13 P6.3). Builds the whole index again; [extra] have no form table.
     */
    fun plus(extra: Collection<LexiconEntry>): FormIndex =
        if (extra.isEmpty()) this else FormIndex(entries.values + extra, formTables, language)

    /** Normalized form of a single text, as the keys of this index (doc-4 R6.1). */
    fun normalize(text: String): String = TextNormalizer.normalize(text, language, null)

    /** The normalized words of [text]: split by the language module (doc-12 I7.2), then normalized. */
    fun words(text: String): List<String> =
        language.words(text).flatMap { word -> normalize(word).split(' ').filter { it.isNotEmpty() } }

    /** Ids of the phrases with lemma or form [words]. */
    fun phrasesFor(words: List<String>): Set<String> = phrases[words]?.toSet().orEmpty()

    /** All readings of the words [words] as one form of a word. */
    fun readingsFor(words: List<String>): Set<Reading> = forms[words]?.toSet().orEmpty()

    /**
     * Normalized lemma, alternatives and forms of entry [entryId]: its form table for words, the
     * forms of its example sentences for phrases.
     */
    fun formsOf(entryId: String): Set<String> = formsByEntry[entryId]?.toSet().orEmpty()
}

/** How a word of AI content counts (doc-12 I7.3 points 3 and 4). */
enum class WordStatus {
    /** At least one reading belongs to a known entry and needs only unlocked units. */
    KNOWN,

    /** Missing from the lexicon or only in entries the learner does not know. */
    UNKNOWN,

    /** In the lexicon, but only in cells with locked units: grammar the learner has not met. */
    LOCKED,
}

/**
 * One word of the text after the form matching: a single word, a form of several words or a phrase.
 *
 * @property form the normalized words as one text
 * @property readings all readings of [form]; empty if the lexicon does not have it
 * @property knownReadings the readings that make the word known
 */
data class MatchedWord(
    val form: String,
    val status: WordStatus,
    val readings: Set<Reading> = emptySet(),
    val knownReadings: Set<Reading> = emptySet(),
) {
    /** Units every known reading needs: those of the cell, if it is recognized unambiguously. */
    val recognizedUnits: Set<String> get() = commonUnits(knownReadings)
}

/**
 * A matched word with the tokens of the text it covers, counted from 0 in the text split at white
 * space; a form of several words such as *he hablado* covers several tokens.
 */
data class TokenMatch(
    val tokens: IntRange,
    val word: MatchedWord,
)

/** Units every one of [readings] needs (doc-12 I7.3 point 5); empty for no readings. */
internal fun commonUnits(readings: Collection<Reading>): Set<String> =
    readings.map { it.units }.reduceOrNull { a, b -> a intersect b }.orEmpty()

/**
 * The form matching of doc-12 I7.3: splits a text into words and matches each one with the lexicon,
 * with the known entries and the unlocked units of the learner.
 *
 * @param known ids of the known entries, status "im Training" or "sitzt" (doc-4 R5)
 */
class FormMatcher(
    private val index: FormIndex,
    private val known: Set<String>,
    private val visibility: SentenceVisibility,
) {
    /** Whether [reading] makes a word known (I7.3 point 3). */
    fun isKnown(reading: Reading): Boolean = reading.entryId in known && visibility.areUnlocked(reading.units)

    /**
     * The words of [text] in order. Numbers in digits and words of [names] that the lexicon does not
     * have are left out (I7.2).
     */
    fun match(
        text: String,
        names: Collection<String> = emptyList(),
    ): List<MatchedWord> = matchTokens(text.split(WHITESPACE), names).map { it.word }

    /**
     * Like [match], for a text already split at white space into [tokens], e.g. to show the words of
     * a story with their punctuation (doc-12 I3.3). Every matched word knows the tokens it covers.
     */
    fun matchTokens(
        tokens: List<String>,
        names: Collection<String> = emptyList(),
    ): List<TokenMatch> {
        // The words as the language module splits them (I7.2), each with the token it comes from.
        val words = mutableListOf<String>()
        val tokenOf = mutableListOf<Int>()
        tokens.forEachIndexed { token, text ->
            val word = index.language.tileWord(text)
            if (word.isNotEmpty()) {
                index.normalize(word).split(' ').filter { it.isNotEmpty() }.forEach {
                    words += it
                    tokenOf += token
                }
            }
        }
        val nameWords = names.flatMapTo(mutableSetOf()) { index.words(it) }
        val matched = mutableListOf<TokenMatch>()
        var i = 0
        while (i < words.size) {
            val word = words[i]
            if (NUMBER.matches(word)) {
                i++
                continue
            }
            val phrase = knownPhrase(words, i)
            val form = phrase ?: longestForm(words, i)
            if (form != null) {
                matched += TokenMatch(tokenOf[i]..tokenOf[i + form.first - 1], form.second)
                i += form.first
            } else {
                if (word !in
                    nameWords
                ) {
                    matched += TokenMatch(tokenOf[i]..tokenOf[i], MatchedWord(word, WordStatus.UNKNOWN))
                }
                i++
            }
        }
        return matched
    }

    /** Step 1: the longest known phrase starting at [start], as length and word. */
    private fun knownPhrase(
        words: List<String>,
        start: Int,
    ): Pair<Int, MatchedWord>? {
        for (length in minOf(index.longestPhrase, words.size - start) downTo 1) {
            val part = words.subList(start, start + length)
            val ids = index.phrasesFor(part).filter { it in known }
            if (ids.isNotEmpty()) {
                val readings = ids.mapTo(mutableSetOf()) { Reading(it) }
                return length to MatchedWord(part.joinToString(" "), WordStatus.KNOWN, readings, readings)
            }
        }
        return null
    }

    /** Step 2: the longest form, lemma or alternative starting at [start], as length and word. */
    private fun longestForm(
        words: List<String>,
        start: Int,
    ): Pair<Int, MatchedWord>? {
        for (length in minOf(index.longestForm, words.size - start) downTo 1) {
            val part = words.subList(start, start + length)
            val readings = index.readingsFor(part)
            if (readings.isNotEmpty()) return length to word(part.joinToString(" "), readings)
        }
        return null
    }

    private fun word(
        form: String,
        readings: Set<Reading>,
    ): MatchedWord {
        val knownReadings = readings.filterTo(mutableSetOf(), ::isKnown)
        val status =
            when {
                knownReadings.isNotEmpty() -> WordStatus.KNOWN
                readings.all { it.cell != null && !visibility.areUnlocked(it.units) } -> WordStatus.LOCKED
                else -> WordStatus.UNKNOWN
            }
        return MatchedWord(form, status, readings, knownReadings)
    }

    private companion object {
        val NUMBER = Regex("""\p{Nd}+""")
        val WHITESPACE = Regex("""\s+""")
    }
}
