package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.api.LanguageModule
import java.text.Normalizer

/**
 * Normalization of expected and given answers before comparing them (doc-4 R6.1). Differences that
 * disappear here are no errors.
 */
internal object TextNormalizer {
    /** Punctuation ignored in answers (R6.1 step 3). Hyphens inside a word stay. */
    private val punctuation = Regex("""[.,;:!?¡¿"'‘’“”„«»–—]""")

    /** A hyphen with no letter on one side is used as a dash, not inside a word. */
    private val standaloneHyphen = Regex("""(^|\s)-+|-+(\s|$)""")
    private val whitespace = Regex("""\s+""")

    /** Steps 1–4 of R6.1: NFC, case, punctuation, whitespace and the language module's own rules. */
    fun normalize(
        text: String,
        language: LanguageModule,
        partOfSpeech: PartOfSpeech?,
    ): String {
        val basic = basic(text, language)
        return collapse(language.normalizeAnswer(basic, partOfSpeech))
    }

    /** Steps 1–3 of R6.1, without the language-specific step. */
    fun basic(
        text: String,
        language: LanguageModule,
    ): String {
        val nfc = Normalizer.normalize(text, Normalizer.Form.NFC).lowercase(language.locale)
        val withoutPunctuation = punctuation.replace(nfc, " ")
        return collapse(standaloneHyphen.replace(withoutPunctuation, " "))
    }

    private fun collapse(text: String): String = whitespace.replace(text.trim(), " ")
}

/** Damerau-Levenshtein distance (optimal string alignment): insert, delete, substitute, swap neighbours. */
internal fun damerauLevenshtein(
    a: String,
    b: String,
): Int {
    val d = Array(a.length + 1) { IntArray(b.length + 1) }
    for (i in 0..a.length) d[i][0] = i
    for (j in 0..b.length) d[0][j] = j
    for (i in 1..a.length) {
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
            if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                d[i][j] = minOf(d[i][j], d[i - 2][j - 2] + 1)
            }
        }
    }
    return d[a.length][b.length]
}
