package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.Photo.answer
import de.dtonal.sprachgarten.core.learner.Photo.photoWord
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The ticks on the result of a photo lesson (doc-13 P1 step 6, P3.2, P3.3, P4.2, P7.3). */
class PhotoLessonReviewTest {
    /** 0 waiter (new), 1 house (known), 2 table (not in the lexicon), 3 sun (ambiguous with café). */
    private val lesson =
        Photo
            .lesson(
                answer(
                    listOf(
                        photoWord("camarero", gender = "m", meaning = "der Kellner"),
                        photoWord("casa", gender = "f", meaning = "das Haus"),
                        photoWord("mesa", gender = "f", meaning = "der Tisch"),
                        photoWord("sol", gender = "m", meaning = "die Sonne"),
                    ),
                ),
            ).let { checked ->
                checked.copy(
                    words =
                        checked.words.map {
                            if (it.number ==
                                3
                            ) {
                                it.copy(match = PhotoWordMatch.Ambiguous(listOf(AiEs.sol.id, AiEs.cafe.id)))
                            } else {
                                it
                            }
                        },
                )
            }

    private fun info(
        id: String,
        status: LearningStatus = LearningStatus.UNKNOWN,
        mark: PhotoWordMark? = null,
        reserved: Boolean = false,
    ) = PhotoEntryInfo(id, id, "Bedeutung", status, mark, reserved)

    private val entries =
        mapOf(
            AiEs.camarero.id to info(AiEs.camarero.id),
            AiEs.casa.id to info(AiEs.casa.id, LearningStatus.IN_TRAINING),
            AiEs.sol.id to info(AiEs.sol.id, LearningStatus.MASTERED),
            AiEs.cafe.id to info(AiEs.cafe.id),
        )

    private fun review(
        entries: Map<String, PhotoEntryInfo> = this.entries,
        previous: PhotoPreviousTake? = null,
        ownWords: Set<Int> = emptySet(),
    ) = PhotoLessonReview(lesson, entries, previous, ownWords)

    private fun PhotoLessonReview.groups(selection: PhotoSelection) = lesson.words.map { group(it, selection) }

    @Test
    fun `the words are grouped by the entry that counts now`() {
        val review = review()
        val selection = review.initialSelection(emptySet(), emptyMap())
        assertEquals(
            listOf(PhotoWordGroup.NEW, PhotoWordGroup.KNOWN, PhotoWordGroup.NOT_IN_LEXICON, PhotoWordGroup.NEW),
            review.groups(selection),
        )
        assertEquals(listOf(AiEs.sol.id, AiEs.cafe.id), review.readings(lesson.words[3]).map { it.entryId })
        val picked = review.withChoice(selection, 3, AiEs.sol.id)
        assertEquals(PhotoWordGroup.KNOWN, review.group(lesson.words[3], picked))
        assertEquals(PhotoWordGroup.NEW, review.group(lesson.words[3], review.withChoice(picked, 3, AiEs.cafe.id)))
    }

    @Test
    fun `at first new words are reserved, missing ones collected and an ambiguous one waits for a pick`() {
        val review = review()
        val selection = review.initialSelection(emptySet(), emptyMap())
        assertEquals(setOf(0, 1, 2), selection.practised)
        assertEquals(setOf(0), selection.reserve)
        assertEquals(setOf(2), selection.collect)
        assertEquals(listOf(AiEs.camarero.id), review.toReserve(selection))
        assertEquals(listOf(2), review.toCollect(selection).map { it.number })

        val picked = review.withChoice(selection, 3, AiEs.cafe.id)
        assertTrue("A pick practises the word", 3 in picked.practised)
        assertTrue("A new reading is ticked for reserving", 3 in picked.reserve)
        assertEquals(listOf(AiEs.camarero.id, AiEs.cafe.id), review.toReserve(picked))
        val known = review.withChoice(picked, 3, AiEs.sol.id)
        assertFalse("A known reading is not reserved", 3 in known.reserve)
        val reserved = review.withChoice(known, 3, AiEs.cafe.id)

        val none = review.withChoice(reserved, 3, null)
        assertFalse(3 in none.practised)
        assertFalse(3 in none.reserve)
        assertNull(none.choices[3])
    }

    @Test
    fun `a word not practised is neither reserved nor collected`() {
        val review = review()
        val selection =
            review.withPractised(
                review.withPractised(review.initialSelection(emptySet(), emptyMap()), 0, false),
                2,
                false,
            )
        assertTrue(review.toReserve(selection).isEmpty())
        assertTrue(review.toCollect(selection).isEmpty())
        assertTrue("Ticks need a practised word", review.toReserve(review.withReserve(selection, 0, true)).isEmpty())
        val back = review.withPractised(selection, 0, true)
        assertEquals(setOf(0, 1), back.practised)
        assertEquals(setOf(0), back.reserve)
    }

    @Test
    fun `known, marked and reserved words are not reserved again`() {
        val marked =
            entries +
                (AiEs.camarero.id to info(AiEs.camarero.id, mark = PhotoWordMark.PAUSED)) +
                (AiEs.cafe.id to info(AiEs.cafe.id, reserved = true))
        val review = review(marked)
        val selection = review.withChoice(review.initialSelection(emptySet(), emptyMap()), 3, AiEs.cafe.id)
        assertTrue(0 !in selection.reserve)
        assertFalse("A known word has no tick", 1 in review.withReserve(selection, 1, true).reserve)
        assertFalse(0 in review.withReserve(selection, 0, true).reserve)
        assertTrue(review.toReserve(review.withReserve(selection, 3, true)).isEmpty())
        assertEquals(PhotoWordMark.PAUSED, PhotoLessonReview.mark(LearningStatus.UNKNOWN, HoldKind.PAUSED))
        assertEquals(PhotoWordMark.BLOCKED, PhotoLessonReview.mark(LearningStatus.IN_TRAINING, HoldKind.BLOCKED))
        assertEquals(PhotoWordMark.IGNORED, PhotoLessonReview.mark(LearningStatus.IGNORED, null))
        assertNull(PhotoLessonReview.mark(LearningStatus.UNKNOWN, null))
    }

    @Test
    fun `a reserved word shows ticked and keeps its place`() {
        val review = review(entries + (AiEs.camarero.id to info(AiEs.camarero.id, reserved = true)))
        val selection = review.initialSelection(emptySet(), emptyMap())
        assertTrue(0 in selection.reserve)
        assertTrue("Already on the list, nothing to do", review.toReserve(selection).isEmpty())
    }

    @Test
    fun `catching up starts from the archive and the latest taking over`() {
        val previous = PhotoPreviousTake(practised = setOf(1, 2), reserved = emptySet(), collected = setOf(2))
        val review = review(previous = previous)
        val selection = review.initialSelection(setOf(0), mapOf(3 to AiEs.cafe.id))
        assertEquals(setOf(1, 2, 3), selection.practised)
        assertTrue("Not reserved last time", selection.reserve.isEmpty())
        assertTrue(review.alreadyCollected(2))
        assertTrue(review.toCollect(review.withCollect(selection, 2, true)).isEmpty())
        assertEquals(AiEs.cafe.id, selection.choices[3])
    }

    @Test
    fun `an own word taken over can still be collected for the lexicon`() {
        val ownId = "personal:es:mesa"
        val ownLesson =
            lesson.copy(
                words =
                    lesson.words.map {
                        if (it.number ==
                            2
                        ) {
                            it.copy(match = PhotoWordMatch.Found(ownId))
                        } else {
                            it
                        }
                    },
            )
        val review = PhotoLessonReview(ownLesson, entries + (ownId to info(ownId)), null, ownWords = setOf(2))
        val selection = review.initialSelection(emptySet(), emptyMap())
        assertTrue(review.ownWord(2))
        assertTrue(review.entryOf(ownLesson.words[2], selection)!!.personal)
        assertTrue(2 in selection.reserve)
        assertTrue(2 in selection.collect)
        assertEquals(listOf(2), review.toCollect(selection).map { it.number })
    }
}
