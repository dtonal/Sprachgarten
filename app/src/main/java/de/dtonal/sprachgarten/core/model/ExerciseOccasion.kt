package de.dtonal.sprachgarten.core.model

/** Why an exercise was shown in a session (doc-8 S8). */
enum class ExerciseOccasion {
    /** Due review (doc-8 S2.1). */
    DUE,

    /** Contact with a new word in its first session (doc-8 S5.2); see [AnswerRecord.newWordContact]. */
    NEW_WORD,

    /** Repetition after a wrong answer (doc-8 S5.1). */
    AFTER_WRONG,

    /** Repetition after another matching word (doc-8 S5.3). */
    AFTER_OTHER_MATCHING_WORD,

    /** Not yet due, pulled forward because budget was left (doc-8 S7). */
    PULLED_FORWARD,
}
