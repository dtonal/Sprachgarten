package de.dtonal.sprachgarten.lang.sv

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.api.LanguageModule

/**
 * Standard Swedish (doc-3 E14). Nouns are shown and checked with the indefinite article
 * (*en bil*, *ett hus*); an optional *att* before verbs is ignored (doc-4 R6.4).
 */
object SwedishLanguageModule : LanguageModule {
    override val languageTag = "sv-SE"

    override val recognizedArticles = setOf("en", "ett")

    override val specialCharacters = listOf("å", "ä", "ö", "é")

    private val accentFolding =
        mapOf(
            'å' to 'a',
            'ä' to 'a',
            'ö' to 'o',
            'é' to 'e',
            'Å' to 'A',
            'Ä' to 'A',
            'Ö' to 'O',
            'É' to 'E',
        )

    private val indefiniteArticle = mapOf(Gender.COMMON to "en", Gender.NEUTER to "ett")

    private const val INFINITIVE_MARKER = "att "

    override fun foldAccents(text: String): String = text.map { accentFolding[it] ?: it }.joinToString("")

    override fun acceptedArticles(
        genders: List<Gender>,
        explicitArticles: List<String>,
    ): List<String> = explicitArticles.ifEmpty { genders.mapNotNull { indefiniteArticle[it] }.distinct() }

    override fun displayArticles(
        genders: List<Gender>,
        explicitArticles: List<String>,
    ): List<String> =
        if (explicitArticles.isNotEmpty()) {
            listOf(explicitArticles.first())
        } else {
            genders.mapNotNull { indefiniteArticle[it] }.distinct()
        }

    override fun normalizeAnswer(
        answer: String,
        partOfSpeech: PartOfSpeech?,
    ): String =
        if (partOfSpeech == PartOfSpeech.VERB && answer.startsWith(INFINITIVE_MARKER)) {
            answer.removePrefix(INFINITIVE_MARKER).trimStart()
        } else {
            answer
        }
}
