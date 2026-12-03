package de.dtonal.sprachgarten.core.model

/** Part of speech of a lexicon word (doc-7, field `pos`). Phrases have none. */
enum class PartOfSpeech {
    NOUN,
    VERB,
    ADJECTIVE,
    ADVERB,
    PRONOUN,
    DETERMINER,
    PREPOSITION,
    CONJUNCTION,
    INTERJECTION,
    NUMERAL,
    PARTICLE,
}
