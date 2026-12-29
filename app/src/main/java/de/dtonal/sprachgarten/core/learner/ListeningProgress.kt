package de.dtonal.sprachgarten.core.learner

/**
 * "Erst hören" (SG-127, doc-12 I3.8, doc-15 T4.4): a story or a reading text is heard sentence by
 * sentence with the text hidden. Keeps the sentence being heard, which sentences were heard so far
 * and whether they are spoken slowly. Nothing here changes learning progress.
 *
 * @property sentenceCount number of sentences of the text, at least 1
 * @property current index of the sentence being heard, from 0
 * @property heard indices of the sentences played at least once
 * @property slow sentences are spoken at the slower rate
 */
data class ListeningProgress(
    val sentenceCount: Int,
    val current: Int = 0,
    val heard: Set<Int> = emptySet(),
    val slow: Boolean = false,
) {
    init {
        require(sentenceCount > 0) { "A text to hear has at least one sentence" }
        require(current in 0 until sentenceCount) { "Sentence $current outside 0 until $sentenceCount" }
    }

    val hasPrevious: Boolean get() = current > 0

    val hasNext: Boolean get() = current < sentenceCount - 1

    /** Number of different sentences heard; stored on revealing the text (doc-12 I11.2). */
    val heardCount: Int get() = heard.size

    /** The current sentence was played. */
    fun played(): ListeningProgress = copy(heard = heard + current)

    /** The next sentence, or this one at the end. */
    fun next(): ListeningProgress = if (hasNext) copy(current = current + 1) else this

    /** The previous sentence, or this one at the start. */
    fun previous(): ListeningProgress = if (hasPrevious) copy(current = current - 1) else this

    fun toggleSlow(): ListeningProgress = copy(slow = !slow)
}
