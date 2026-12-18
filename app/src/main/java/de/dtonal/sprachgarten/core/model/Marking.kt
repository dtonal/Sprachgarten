package de.dtonal.sprachgarten.core.model

/** The marked place `[[…]]` of a sentence (doc-7 F6). */
internal class Marking private constructor(
    private val text: String,
    private val start: Int,
    private val end: Int,
) {
    /** The marked form as it stands in the sentence. */
    val form: String get() = text.substring(start + MARK_START.length, end)

    /** The sentence without the marking. */
    val plainText: String get() = withGap(form)

    /** The sentence with the marked form replaced by [gap]. */
    fun withGap(gap: String): String = text.substring(0, start) + gap + text.substring(end + MARK_END.length)

    companion object {
        private const val MARK_START = "[["
        private const val MARK_END = "]]"

        /** The marking of [text], or null if it has none; more than one marking is an error. */
        fun find(text: String): Marking? {
            val start = text.indexOf(MARK_START)
            if (start < 0) return null
            val end = text.indexOf(MARK_END, startIndex = start + MARK_START.length)
            require(end > start) { "Unclosed marking: $text" }
            require(
                text.indexOf(MARK_START, startIndex = end) < 0,
            ) { "Sentence has more than one marked target: $text" }
            return Marking(text, start, end)
        }
    }
}
