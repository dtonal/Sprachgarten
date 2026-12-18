package de.dtonal.sprachgarten.core.model

/** Result class of one answer (doc-4 R1). */
enum class AnswerResult {
    CORRECT,
    NEAR_MISS,
    WRONG,

    /** Stage 3: the input is a synonym entry, not the one asked for (doc-4 R7.3). */
    OTHER_MATCHING_WORD,

    /** Stage 1, first contact only (doc-4 R4). */
    KNOWN_ALREADY,
}

/**
 * Why an answer was a near miss (doc-4 R6.3) or, from `rulesVersion` 3, what went wrong
 * (doc-11 G14.5). Stored by name in the answer log: never rename a constant.
 */
enum class AnswerCategory {
    DIACRITIC,
    TYPO,
    ARTICLE_MISSING,
    ARTICLE_WRONG,

    /** Lemma instead of the form: near miss on the word ladder (doc-4 R8.2), wrong in a unit (doc-11 G14.2). */
    LEMMA_INSTEAD_OF_FORM,

    /** Wrong: another cell of the same word, e.g. *hablo* for *hablé* (doc-11 G14.2, G14.3). */
    FORM_CONFUSION,

    /** Wrong: another gender or number of the same word, e.g. *roja* for *rojas* (doc-11 G14.2). */
    AGREEMENT_CONFUSION,

    /** Near miss in the gap of the word ladder: another form of the same word (doc-11 G14.4). */
    OTHER_FORM_OF_WORD,

    /** Wrong: the sentence puzzle in another order (doc-11 G14.3). */
    WORD_ORDER,

    /** Wrong: the sentence puzzle uses a distractor tile (doc-11 G14.3). */
    DISTRACTOR_TILE,
}
