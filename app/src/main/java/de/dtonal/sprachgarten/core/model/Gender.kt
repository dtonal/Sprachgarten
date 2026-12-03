package de.dtonal.sprachgarten.core.model

/**
 * Grammatical gender of a noun, as stored in the lexicon (doc-7, field `gender`).
 *
 * The allowed values depend on the language: Spanish uses [MASCULINE] and [FEMININE], Swedish uses
 * [COMMON] (utrum, *en*) and [NEUTER] (neutrum, *ett*). Which articles belong to a gender is decided
 * by the language module (doc-4 R6.4).
 */
enum class Gender {
    MASCULINE,
    FEMININE,
    COMMON,
    NEUTER,
}
