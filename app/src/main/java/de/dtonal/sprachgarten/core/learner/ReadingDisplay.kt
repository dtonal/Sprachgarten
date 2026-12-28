package de.dtonal.sprachgarten.core.learner

import java.text.Normalizer

/**
 * What the reading view of "Text lesen" derives from the tokens of a sentence (doc-15 T4.1, T5.3):
 * the tokens an explanation is about, the text to read aloud and the example for an own word.
 */
object ReadingDisplay {
    private val edgePunctuation = Regex("""^[^\p{L}\p{N}]+|[^\p{L}\p{N}]+$""")
    private val whitespace = Regex("""\s+""")
    private val placeholders = Regex(ReadingPlaceholders.ALL.joinToString("|") { Regex.escape(it) })

    /**
     * The indices of the tokens [phrase] stands at, for the highlight while the translation is open
     * (T4.1): the first run of tokens that equals the words of the phrase, without case and
     * punctuation at the edges. Empty if the phrase is not found word by word.
     */
    fun phraseTokens(
        tokens: List<StoryToken>,
        phrase: String,
    ): Set<Int> {
        val wanted =
            phrase
                .trim()
                .split(whitespace)
                .map(::bare)
                .filter { it.isNotEmpty() }
        if (wanted.isEmpty()) return emptySet()
        val words = tokens.map { bare(it.text) }
        for (start in 0..words.size - wanted.size) {
            if (wanted.indices.all { words[start + it] == wanted[it] }) {
                return (start until start + wanted.size).toSet()
            }
        }
        return emptySet()
    }

    /** [text] without its placeholders, which the app does not read aloud (T4.1). */
    fun spoken(text: String): String = placeholders.replace(text, " ").replace(whitespace, " ").trim()

    /**
     * The sentence with word [word] marked as `[[…]]`, the example offered for an own word (T5.3):
     * the tokens of the word in a row, punctuation at the edges outside the marking. Null if the
     * sentence contains a placeholder, the word has no token or its tokens are not in a row.
     */
    fun markedExample(
        tokens: List<StoryToken>,
        word: Int,
    ): String? {
        if (tokens.any { ReadingPlaceholders.containsAny(it.text) }) return null
        val indices = tokens.indices.filter { tokens[it].word == word }
        if (indices.isEmpty() || indices.last() - indices.first() != indices.size - 1) return null
        val first = tokens[indices.first()].text
        val last = tokens[indices.last()].text
        val lead =
            edgePunctuation
                .find(first)
                ?.takeIf { it.range.first == 0 }
                ?.value
                .orEmpty()
        val trail =
            edgePunctuation
                .findAll(
                    last,
                ).lastOrNull()
                ?.takeIf { it.range.last == last.length - 1 }
                ?.value
                .orEmpty()
        val inner =
            indices
                .joinToString(" ") { tokens[it].text }
                .removePrefix(lead)
                .removeSuffix(trail)
        if (inner.isBlank() || "[[" in inner || "]]" in inner) return null
        val marked = "$lead[[$inner]]$trail"
        val before = tokens.subList(0, indices.first()).map { it.text }
        val after = tokens.subList(indices.last() + 1, tokens.size).map { it.text }
        return (before + marked + after).joinToString(" ")
    }

    private fun bare(token: String): String =
        Normalizer.normalize(token, Normalizer.Form.NFC).replace(edgePunctuation, "").lowercase()
}
