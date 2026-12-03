package de.dtonal.sprachgarten.lang.api

/**
 * An answer split into a leading article and the rest.
 *
 * @property article the recognized article, or `null` if the answer does not start with one.
 * @property rest the answer without the article; the whole answer if [article] is `null`.
 */
data class ArticleSplit(
    val article: String?,
    val rest: String,
)
