package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.learner.WishFinding
import de.dtonal.sprachgarten.core.model.PartOfSpeech

/**
 * Where the words of a photo lesson go (doc-13 P3.3, P4.2): the waiting list of reservations in the
 * learner database (only ids, doc-3 E20) and the collection list for the lexicon in `personal.db`
 * (P5.1).
 */
interface PhotoWordLists {
    /** Ids on the waiting list, in their order. */
    suspend fun reserved(): List<String>

    /** Puts [entryId] behind the reservations there are; a reserved entry keeps its place. */
    suspend fun reserve(entryId: String)

    /** Adds one finding to the collection list; a further finding of the same word only counts (P5.1). */
    suspend fun collect(finding: WishFinding)

    /**
     * The wish of the same word, if collected, now refers to the own word [personalId] taken over
     * from the lesson (P4.2, P5.5).
     */
    suspend fun linkOwnWord(
        language: String,
        lemma: String,
        partOfSpeech: PartOfSpeech,
        personalId: String,
    )
}
