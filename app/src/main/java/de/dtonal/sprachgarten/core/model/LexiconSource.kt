package de.dtonal.sprachgarten.core.model

/**
 * Source of the lexicon data of one language with its license (doc-7 F1 `sources`, doc-6). The
 * licenses require attribution wherever the data is passed on, so the app shows it (SG-32).
 *
 * @property language language code of the exchange format, `es` or `sv`
 * @property url link to the source, if known
 * @property citation how to cite the source, if it asks for it
 */
data class LexiconSource(
    val language: String,
    val name: String,
    val license: String,
    val url: String? = null,
    val citation: String? = null,
)
