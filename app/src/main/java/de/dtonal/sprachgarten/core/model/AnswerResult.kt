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

/** Tolerated deviation that made an answer a near miss (doc-4 R6.3). */
enum class NearMissCategory {
    DIACRITIC,
    TYPO,
    ARTICLE_MISSING,
    ARTICLE_WRONG,
    LEMMA_INSTEAD_OF_FORM,
}
