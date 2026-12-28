package de.dtonal.sprachgarten.core.learner

/**
 * The thresholds of the checks of AI content (doc-12 I13, `core.learner` part: checks of I7). The
 * logic in this package reads only these names. The values for planning requests (count, timing,
 * vocabulary) belong to the layer that plans the requests (doc-12 I14).
 *
 * @property aiFormatVersion the only `formatVersion` an answer may carry (I6)
 * @property storyQuestionOptions options per comprehension question (I3.4, I7.1)
 * @property photoMaxWords most words of an answer to a photo (doc-13 P2.2, P12); more and the
 *   answer as a whole does not fit, like [photoMaxTexts] and [photoMaxSentences]
 */
data class AiContentRules(
    // I6
    val aiFormatVersion: Int = 1,
    // I3.2: length of a story
    val storyMinSentences: Int = 6,
    val storyMaxSentences: Int = 10,
    val storyFullMinKnownWords: Int = 300,
    val storyShortMinSentences: Int = 4,
    val storyShortMaxSentences: Int = 6,
    // I3.2, I7.5
    val storyMinTargetWordsUsed: Int = 3,
    // I7.3
    val storyMinKnownShare: Double = 0.95,
    val storyMaxUnknownWords: Int = 3,
    // I3.4
    val storyMinQuestions: Int = 2,
    val storyMaxQuestions: Int = 3,
    val storyQuestionOptions: Int = 4,
    // doc-13 P2.2: limits of an answer to a photo
    val photoMaxWords: Int = 12,
    val photoMaxTexts: Int = 6,
    val photoMaxSentences: Int = 8,
) {
    init {
        require(storyMinSentences in 1..storyMaxSentences) { "Story sentence bounds are invalid." }
        require(storyShortMinSentences in 1..storyShortMaxSentences) { "Short story sentence bounds are invalid." }
        require(storyMinKnownShare in 0.0..1.0) { "storyMinKnownShare must be a share." }
        require(storyMaxUnknownWords >= 0 && storyMinTargetWordsUsed >= 0) { "Story limits must not be negative." }
        require(storyMinQuestions in 0..storyMaxQuestions) { "Question bounds are invalid." }
        require(storyQuestionOptions >= 2) { "A question needs at least two options." }
        require(photoMaxWords > 0 && photoMaxTexts >= 0 && photoMaxSentences >= 0) { "Photo limits are invalid." }
    }

    /** Allowed number of story sentences for a learner with [knownWords] known entries (I3.2). */
    fun storySentences(knownWords: Int): IntRange =
        if (knownWords < storyFullMinKnownWords) {
            storyShortMinSentences..storyShortMaxSentences
        } else {
            storyMinSentences..storyMaxSentences
        }

    companion object {
        /** Start values from doc-12 I13 and doc-13 P12. */
        val DEFAULT = AiContentRules()
    }
}

/**
 * Why a check rejected AI content (doc-12 I7), for the request log (I11.3). One reason per rejected
 * gap sentence; a rejected story can have several.
 */
enum class AiRejectReason {
    /** Not valid JSON, unknown `formatVersion`, a required field missing or empty, a length off (I7.1). */
    SCHEMA,

    /** The target was not requested, is not in the lexicon or is deprecated (I7.1). */
    UNKNOWN_TARGET,

    /** A unit in `units` is not in the lexicon (I7.3 point 5). */
    UNKNOWN_UNIT,

    /** A unit in `units` is not unlocked, or a word occurs only in cells of locked units (I7.3). */
    LOCKED_UNIT,

    /** A word of a gap sentence is not known (I7.3 points 3 and 4). */
    UNKNOWN_WORD,

    /** A story has less than the known share or more unknown words than allowed (I7.3). */
    TOO_MANY_UNKNOWN_WORDS,

    /** An unknown word of a story is missing from its glossary (I7.3). */
    GLOSSARY_MISSING,

    /** The marked form is no allowed form of the target (I7.4). */
    TARGET_FORM,

    /** The contrast form is missing or no fitting counterpart of the marked form (I7.4). */
    CONTRAST_FORM,

    /** The sentence equals another sentence of the same target after normalization (I7.4). */
    DUPLICATE,

    /** Fewer target words in a known form than required (I7.5). */
    TARGET_WORDS_MISSING,

    /**
     * Not a check of I7: the sentence passed, but its target already got as many sentences from the
     * request as asked for, or the pool has no room (`aiSentencesPerItemPerRequest`,
     * `aiSentencesMaxPerItem`, SG-78). In a photo lesson: a further sentence for the same photo word
     * (doc-13 P2.2).
     */
    NO_ROOM,

    /**
     * Input aid for own words (SG-86): the field does not fit the part of speech, the request or the
     * required fields, e.g. a cell a verb does not have or an article that does not fit the gender.
     */
    FIELD_MISMATCH,

    /** Input aid for own words (SG-86): a Spanish field is not Spanish or a German one not German. */
    WRONG_LANGUAGE,

    /**
     * Reading texts (doc-15 T3): the phrase of an explanation does not occur in its sentence, or the
     * form of a glossary word nowhere in the text, after normalization (doc-4 R6.1 steps 1 to 3).
     */
    NOT_IN_TEXT,
}
