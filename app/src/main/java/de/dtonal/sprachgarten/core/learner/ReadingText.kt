package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech

/**
 * The start values for reading texts (doc-15 T11). The logic in this package reads only these
 * names; the values for the request (image edge, output tokens, timeout, retries) and the archive
 * belong to the layers that send and store, but stay here so all of T11 is in one place.
 */
data class ReadingRules(
    val readingMaxImageEdgePx: Int = 2048,
    val readingMaxPastedChars: Int = 3000,
    val readingMaxSentences: Int = 40,
    val readingMaxNotesPerSentence: Int = 2,
    val readingMaxNoteChars: Int = 200,
    val readingMaxGlossaryWords: Int = 30,
    val readingMaxOutputTokens: Int = 8000,
    val readingRequestTimeoutSeconds: Int = 90,
    val readingAutoRetries: Int = 1,
    val readingMaxSuggestions: Int = 8,
    val readingMaxWishSuggestions: Int = 5,
    val readingArchiveSize: Int = 20,
) {
    init {
        require(readingMaxImageEdgePx > 0 && readingMaxPastedChars > 0) { "Input limits must be positive." }
        require(readingMaxSentences > 0) { "readingMaxSentences must be positive." }
        require(readingMaxNotesPerSentence >= 0 && readingMaxNoteChars > 0) { "Note limits are invalid." }
        require(readingMaxGlossaryWords >= 0) { "readingMaxGlossaryWords must not be negative." }
        require(readingMaxOutputTokens > 0 && readingRequestTimeoutSeconds > 0) { "Request limits must be positive." }
        require(readingAutoRetries >= 0) { "readingAutoRetries must not be negative." }
        require(readingMaxSuggestions >= 0 && readingMaxWishSuggestions >= 0) { "Suggestion limits are invalid." }
        require(readingArchiveSize > 0) { "readingArchiveSize must be positive." }
    }

    companion object {
        /** Start values from doc-15 T11. */
        val DEFAULT = ReadingRules()
    }
}

/** Status of an answer to a reading text (doc-15 T2.2). */
enum class ReadingStatus(
    val json: String,
) {
    OK("ok"),

    /** No Spanish text to read. */
    NOTHING_FOUND("nothing_found"),

    /** ID cards, bank, payment or health documents, credentials (T6.1). */
    UNSUITABLE("unsuitable"),
}

/** Where a reading text came from (doc-15 T1, T4.1); a screenshot counts as an image. */
enum class ReadingSource {
    IMAGE,

    /** Pasted or shared text. */
    TEXT,
}

/**
 * The placeholders for personal details in a reading text (doc-15 T6.2): the app puts the first two
 * into pasted text, the service all of them into its answer.
 */
object ReadingPlaceholders {
    const val EMAIL = "[E-Mail]"
    const val PHONE = "[Telefon]"

    val ALL = listOf("[Name]", "[Benutzername]", PHONE, EMAIL, "[Adresse]", "[Kennzeichen]")

    private val pattern = Regex(ALL.joinToString("|") { Regex.escape(it) })

    /** Number of placeholders in [text]. */
    fun count(text: String): Int = pattern.findAll(text).count()

    /** Whether [text] contains a placeholder, e.g. a token like `[Name],`. */
    fun containsAny(text: String): Boolean = pattern.containsMatchIn(text)
}

/** An explanation of a hard form, phrase or meaning in a sentence (doc-15 T2.2). */
data class ReadingNote(
    val phrase: String,
    val explanation: String,
)

/**
 * A sentence of a reading text that passed the check (doc-15 T3).
 *
 * @property number position among all sentences of the answer, counted from 0 across paragraphs;
 *   stable as long as the stored answer is the same, so logs and reports refer to it (T9)
 * @property notes the explanations that passed the check, in the order of the answer
 */
data class ReadingSentence(
    val number: Int,
    val text: String,
    val translation: String,
    val notes: List<ReadingNote>,
)

/** A paragraph with at least one sentence; a section for menus (T2.2). */
data class ReadingParagraph(
    val sentences: List<ReadingSentence>,
)

/**
 * A word of the glossary that passed the check (doc-15 T3), the fallback when tapping (T4.2) and the
 * source of a lexicon wish (T5.2).
 *
 * @property number position in the `glossary` of the answer, counted from 0; the learner DB refers
 *   to a glossary word only by this number (T5.6)
 * @property form the form in the text
 * @property gender only for nouns, null if the service gave none
 */
data class ReadingGlossaryWord(
    val number: Int,
    val form: String,
    val lemma: String,
    val partOfSpeech: PartOfSpeech,
    val gender: Gender?,
    val meaning: String,
    val alternatives: List<String>,
)

/**
 * The checked content of an answer to a reading text (doc-15 T3): what the reading view shows and
 * the content DB stores (T4.3, T8).
 *
 * @property title short German title of the text
 * @property truncated the service stopped after [ReadingRules.readingMaxSentences] sentences
 */
data class CheckedReadingText(
    val title: String,
    val truncated: Boolean,
    val paragraphs: List<ReadingParagraph>,
    val glossary: List<ReadingGlossaryWord>,
) {
    /** All sentences in reading order. */
    val sentences: List<ReadingSentence> get() = paragraphs.flatMap { it.sentences }

    /** The sentence with [number]; null if it was rejected. */
    fun sentence(number: Int): ReadingSentence? = sentences.find { it.number == number }

    /** The glossary word with [number]; null if it was rejected. */
    fun glossaryWord(number: Int): ReadingGlossaryWord? = glossary.find { it.number == number }

    /** Placeholders in the texts and translations, for the request log (T9.1). */
    val placeholders: Int
        get() = sentences.sumOf { ReadingPlaceholders.count(it.text) + ReadingPlaceholders.count(it.translation) }
}

/** The part of a reading answer a rejection belongs to (doc-15 T3). */
enum class ReadingPart {
    SENTENCE,
    NOTE,
    GLOSSARY_WORD,
}

/**
 * One sentence, explanation or glossary word that the check dropped, without its text, for the
 * request log (doc-15 T3, T9.1).
 *
 * @property number for a sentence its [ReadingSentence.number], for an explanation its position in
 *   the notes of its sentence, for a glossary word its [ReadingGlossaryWord.number]
 * @property sentence for an explanation the number of its sentence, null otherwise
 */
data class ReadingRejection(
    val part: ReadingPart,
    val number: Int,
    val reason: AiRejectReason,
    val sentence: Int? = null,
)

/** What came of an answer to a reading text as a whole (doc-15 T3, T7). */
enum class ReadingCheckOutcome {
    /** A text with at least one sentence. */
    ACCEPTED,

    /** The answer as a whole does not fit the schema: discard it, retry automatically (T7). */
    INVALID,

    /** The service found no Spanish text; no retry. */
    NOTHING_FOUND,

    /** The service does not evaluate the input (T6.1); no retry. */
    UNSUITABLE,

    /** The answer fits, but every sentence failed the check; shown like [NOTHING_FOUND] (T3). */
    NO_SENTENCES,
}

/** What an answer delivered before the check, for the request log (doc-15 T9.1). */
data class ReadingAnswerCounts(
    val sentences: Int = 0,
    val notes: Int = 0,
    val glossaryWords: Int = 0,
)

/**
 * Result of checking an answer to a reading text.
 *
 * @property text the text for [ReadingCheckOutcome.ACCEPTED], null otherwise
 * @property rejections the sentences, explanations and glossary words dropped one by one
 * @property status the status of the answer; null for [ReadingCheckOutcome.INVALID]
 * @property counts what the answer delivered; empty for [ReadingCheckOutcome.INVALID]
 */
data class ReadingTextCheck(
    val outcome: ReadingCheckOutcome,
    val text: CheckedReadingText? = null,
    val rejections: List<ReadingRejection> = emptyList(),
    val status: ReadingStatus? = null,
    val counts: ReadingAnswerCounts = ReadingAnswerCounts(),
)
