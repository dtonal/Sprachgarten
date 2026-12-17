package de.dtonal.sprachgarten.core.model

/**
 * How an exercise of stage 2, listening comprehension, was presented (doc-4 R2). Logged with the
 * answer, so answers given without sound can be told apart when tuning the rules (doc-4 R12).
 */
enum class ListeningMode {
    /** Only heard: the word was not shown before the answer. */
    HEARD,

    /** Shown like stage 1 because no voice was available for the language. */
    NO_VOICE,

    /** Shown like stage 1 because the learner had switched the sound off (SG-51). */
    SOUND_OFF,
}
