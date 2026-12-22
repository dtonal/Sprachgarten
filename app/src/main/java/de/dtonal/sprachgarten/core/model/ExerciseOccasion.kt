package de.dtonal.sprachgarten.core.model

/** Why an exercise was shown in a session (doc-8 S8, doc-11 G14.5). Stored by name: never rename a constant. */
enum class ExerciseOccasion {
    /** Due review (doc-8 S2.1). */
    DUE,

    /** Contact with a new word in its first session (doc-8 S5.2); see [AnswerRecord.contact]. */
    NEW_WORD,

    /** Repetition after a wrong answer (doc-8 S5.1). */
    AFTER_WRONG,

    /** Repetition after another matching word (doc-8 S5.3). */
    AFTER_OTHER_MATCHING_WORD,

    /** Not yet due, pulled forward because budget was left (doc-8 S7). */
    PULLED_FORWARD,

    /** Contact with a new grammar unit after its intro card (doc-11 G13.4); see [AnswerRecord.contact]. */
    NEW_UNIT,

    /** Exercise of the check after "kenne ich schon" on an intro card (doc-11 G10.2). */
    CHECK,
}

/** Kind of exercise in the answer log (doc-11 G14.5). Stored by name: never rename a constant. */
enum class ExerciseKind {
    /** One of several options: meaning (word ladder stages 1, 2) or form (units). */
    CHOICE,

    /** Typed answer: lemma, gap or form. */
    TYPING,

    /** Syntax ladder stage 1: the right sentence among variants. */
    SENTENCE_CHOICE,

    /** Syntax ladder stages 2 and 3: tiles in the right order. */
    SENTENCE_PUZZLE,
}

/** Where the sentence of an exercise comes from (doc-11 G14.5). Stored by name: never rename a constant. */
enum class SentenceSource {
    /** Example sentence of the lexicon entry [AnswerRecord.entryId]. */
    ENTRY_EXAMPLE,

    /** Sentence written for the grammar unit [AnswerRecord.unitId] (doc-11 G10.3). */
    UNIT_SENTENCE,
    AI_SENTENCE,
}
