package de.dtonal.sprachgarten.core.model

/** Word or fixed phrase (doc-7 F2, field `kind`; doc-4 R10). */
enum class EntryKind {
    WORD,
    PHRASE,
}

/**
 * One lexicon entry as the learning rules see it (doc-7 F2). The lexicon database (SG-20) maps its
 * rows to this type; the learner database refers to it only through [id] (doc-3 E7).
 *
 * @property id stable entry id, e.g. `es-000123` (doc-7 F4)
 * @property partOfSpeech only for [EntryKind.WORD]
 * @property rank frequency rank, 1 = most frequent
 * @property genders only for nouns; two values for nouns with both genders
 * @property articles lexicon exceptions that replace the articles derived from the gender
 * @property meanings German meanings, the first is the main meaning
 * @property alternatives further spellings of the lemma that count as correct (doc-4 R7.1)
 * @property synonyms ids of entries with overlapping meaning (doc-4 R7.3)
 * @property level CEFR level `A1` … `C2`, if known
 * @property tags topics, lowercase with hyphens (`essen-trinken`)
 * @property usageNote additional information for display, e.g. about the language variant
 * @property deprecated never scheduled and never used as distractor (doc-7 F4). Entries read from
 *   the lexicon database are always active; it keeps deprecated ids in a table of their own.
 */
data class LexiconEntry(
    val id: String,
    val kind: EntryKind,
    val lemma: String,
    val partOfSpeech: PartOfSpeech?,
    val rank: Int,
    val genders: List<Gender> = emptyList(),
    val articles: List<String> = emptyList(),
    val meanings: List<String>,
    val hint: String? = null,
    val alternatives: List<String> = emptyList(),
    val synonyms: Set<String> = emptySet(),
    val examples: List<ExampleSentence> = emptyList(),
    val level: String? = null,
    val tags: List<String> = emptyList(),
    val usageNote: String? = null,
    val deprecated: Boolean = false,
) {
    /** Main meaning: option text in stages 1 and 2, task in stage 3 (doc-4 R13.2). */
    val mainMeaning: String get() = meanings.first()

    val isNoun: Boolean get() = partOfSpeech == PartOfSpeech.NOUN
}

/**
 * Example sentence with exactly one marked target `[[…]]` (doc-7 F6).
 *
 * @property text sentence in the target language with the marking
 * @property translation German translation of the whole sentence
 * @property otherForms further forms that fit the gap and count as correct (doc-4 R8.2)
 */
data class ExampleSentence(
    val text: String,
    val translation: String,
    val otherForms: List<String> = emptyList(),
) {
    private val start = text.indexOf(MARK_START)
    private val end = text.indexOf(MARK_END, startIndex = start + MARK_START.length)

    init {
        require(start >= 0 && end > start) { "Sentence needs a marked target [[…]]: $text" }
        require(text.indexOf(MARK_START, startIndex = end) < 0) { "Sentence has more than one marked target: $text" }
    }

    /** The marked form as it stands in the sentence (*hablé*). */
    val form: String get() = text.substring(start + MARK_START.length, end)

    /** The sentence without the marking, e.g. for speech output. */
    val plainText: String get() = text.substring(0, start) + form + text.substring(end + MARK_END.length)

    /** The sentence with the marked form replaced by [gap]. */
    fun withGap(gap: String): String = text.substring(0, start) + gap + text.substring(end + MARK_END.length)

    private companion object {
        const val MARK_START = "[["
        const val MARK_END = "]]"
    }
}
