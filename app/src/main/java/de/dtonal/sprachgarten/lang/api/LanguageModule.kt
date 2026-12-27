package de.dtonal.sprachgarten.lang.api

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import java.util.Locale

/**
 * Everything the language-independent core needs to know about one target language (doc-3 E5).
 *
 * Scope in the MVP (doc-4 R6.4): language tag and locale, accent folding, articles for a gender,
 * splitting a leading article off an answer, language-specific answer normalization and the
 * display and speech form of an entry. The lexicon ships fully prepared, so there is no
 * lemmatization at runtime.
 *
 * Answers passed in are expected to be normalized by the core already (doc-4 R6.1 steps 1–3:
 * NFC, trimmed, lowercase in [locale], punctuation removed). Lexicon texts are in NFC (doc-7).
 */
interface LanguageModule {
    /** Hide sentence boundaries and remove sentence-initial capitalization (G9.1). */
    fun sentenceTiles(sentence: String): List<String> {
        val text = sentence.trim().replace(Regex("\\s+([.,!?;:…])"), "$1")
        if (text.none { it.isLetter() }) return emptyList()
        var initial = true
        return text.split(Regex("\\s+")).mapNotNull { token ->
            val word = token.trim { !it.isLetterOrDigit() }
            if (word.isEmpty()) return@mapNotNull null
            val start = initial || token.takeWhile { !it.isLetterOrDigit() }.any { it in "¿¡«" }
            initial = token.takeLastWhile { !it.isLetterOrDigit() }.any { it in ".!?" }
            if (start && !keepsCapital(word)) word.replaceFirstChar { it.lowercase(locale) } else word
        }
    }

    /** Proper names and words with internal capitals keep their spelling at sentence boundaries. */
    fun keepsCapital(word: String): Boolean = word.drop(1).any { it.isUpperCase() }

    /** Match a moved word even when the sentence boundary has shifted. */
    fun tileWord(tile: String): String = tile.trim { !it.isLetterOrDigit() }.lowercase(locale)

    /**
     * The words of a sentence for the checks of AI content (doc-12 I7.2): the tiles of the sentence
     * puzzle without punctuation and in lowercase. Numbers stay; the core decides what counts.
     */
    fun words(sentence: String): List<String> = sentenceTiles(sentence).map(::tileWord).filter { it.isNotEmpty() }

    /**
     * Whether the lexicon check of the unit is strict (doc-11 G12.2, class "streng"). Units of the
     * class "Hinweis" are checked more weakly, so AI requests send their rule along (doc-12 I5).
     * Contrast units are never strict; the core checks the ladder itself.
     */
    fun isStrictUnit(unitId: String): Boolean = false

    /**
     * Grammar units for simple sentences in the present that must be unlocked before "Lesen" offers
     * stories (doc-12 I3.6, condition 2). The core only checks whether they are unlocked; units the
     * lexicon does not have are left out there. Empty for a language without units.
     */
    val readingUnlockUnits: Set<String>
        get() = emptySet()

    /**
     * Parts of speech the lexicon of the language uses; AI answers naming another one are dropped
     * (doc-13 P3.1). All of them unless a module narrows the list.
     */
    val partsOfSpeech: Set<PartOfSpeech>
        get() = PartOfSpeech.entries.toSet()

    /** Learner-facing name of a form table cell (G18.1). */
    fun cellLabel(cell: String): String = cell

    /** BCP 47 tag of the language variant taught, e.g. `es-ES` (doc-3 E14). Also the speech locale. */
    val languageTag: String

    /** Locale for case conversion and speech output. */
    val locale: Locale
        get() = Locale.forLanguageTag(languageTag)

    /**
     * Articles recognized at the start of an answer, including those that are never correct for a
     * singular noun (e.g. Spanish plural articles), so a wrong article is still detected as one.
     */
    val recognizedArticles: Set<String>

    /**
     * Letters of the language that a German keyboard lacks, offered as extra keys when typing an
     * answer (stages 3 and 4), lowercase because case is ignored (doc-4 R6.1).
     */
    val specialCharacters: List<String>

    /**
     * Removes the diacritics that only make an answer "almost correct" (doc-4 R6.3 `DIACRITIC`).
     * Letters the module does not fold stay unchanged.
     */
    fun foldAccents(text: String): String

    /**
     * Articles accepted for a noun with the given [genders] (doc-4 R7.2).
     *
     * [explicitArticles] are the lexicon exceptions (doc-7, field `articles`); if not empty they
     * replace the articles derived from the gender. Returns an empty list if neither is known.
     */
    fun acceptedArticles(
        genders: List<Gender>,
        explicitArticles: List<String> = emptyList(),
    ): List<String>

    /**
     * Articles shown in front of a noun, one per gender; for lexicon exceptions only the first
     * explicit article (doc-7).
     */
    fun displayArticles(
        genders: List<Gender>,
        explicitArticles: List<String> = emptyList(),
    ): List<String>

    /**
     * Language-specific normalization of an answer (doc-4 R6.1 step 4), applied to the expected
     * and to the given answer alike.
     */
    fun normalizeAnswer(
        answer: String,
        partOfSpeech: PartOfSpeech?,
    ): String = answer

    /**
     * Splits a leading article off a noun answer. Only meant for nouns: for other entries a word
     * like *en* or *un* may be part of the answer itself (*en gång*, *un poco*).
     */
    fun splitLeadingArticle(answer: String): ArticleSplit {
        val parts = answer.split(' ', limit = 2)
        val article = parts.first()
        return if (parts.size == 2 && parts[1].isNotBlank() && article in recognizedArticles) {
            ArticleSplit(article = article, rest = parts[1])
        } else {
            ArticleSplit(article = null, rest = answer)
        }
    }

    /**
     * Form in which an entry is shown: nouns with their display articles (*la casa*, *ett hus*,
     * *el/la estudiante*), everything else as the lemma.
     */
    fun displayForm(
        lemma: String,
        partOfSpeech: PartOfSpeech?,
        genders: List<Gender> = emptyList(),
        explicitArticles: List<String> = emptyList(),
    ): String {
        val articles = nounArticles(partOfSpeech, genders, explicitArticles)
        return if (articles.isEmpty()) lemma else "${articles.joinToString("/")} $lemma"
    }

    /**
     * Text passed to speech output. Like [displayForm], but a noun with two genders is spoken once
     * per article (*el estudiante, la estudiante*) instead of reading out the slash.
     */
    fun speechText(
        lemma: String,
        partOfSpeech: PartOfSpeech?,
        genders: List<Gender> = emptyList(),
        explicitArticles: List<String> = emptyList(),
    ): String {
        val articles = nounArticles(partOfSpeech, genders, explicitArticles)
        return if (articles.isEmpty()) lemma else articles.joinToString(", ") { "$it $lemma" }
    }

    private fun nounArticles(
        partOfSpeech: PartOfSpeech?,
        genders: List<Gender>,
        explicitArticles: List<String>,
    ): List<String> =
        if (partOfSpeech == PartOfSpeech.NOUN) {
            displayArticles(genders, explicitArticles)
        } else {
            emptyList()
        }
}
