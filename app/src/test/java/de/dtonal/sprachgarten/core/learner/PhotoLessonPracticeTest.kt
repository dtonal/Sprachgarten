package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.Photo.answer
import de.dtonal.sprachgarten.core.learner.Photo.photoWord
import de.dtonal.sprachgarten.core.learner.Photo.sentence
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.Gender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Exercises of a photo lesson: entries, options, accepted answers and grading (doc-13 P7.1). */
class PhotoLessonPracticeTest {
    private val lesson =
        Photo.lesson(
            answer(
                listOf(
                    photoWord("casa", gender = "f", meaning = "das Haus"),
                    photoWord("mesa", gender = "f", meaning = "der Tisch"),
                    photoWord("sol", gender = "m", meaning = "die Sonne"),
                    photoWord("rojo", pos = "adjective", form = "roja", meaning = "rot"),
                    photoWord("kiwi", meaning = "die Kiwi", alternatives = listOf("kivi")),
                ),
                sentences = listOf(sentence("rojo", "La mesa es [[roja]].")),
            ),
        )
    private val practice = PhotoLessonPractice(lesson, AiEs.index)

    private fun grade(
        result: AnswerResult,
        vararg categories: AnswerCategory,
    ) = result to categories.toSet()

    private fun Grade?.pair() = requireNotNull(this).let { it.result to it.categories }

    @Test
    fun `a found word is practised with its entry, a missing one with the data of the service`() {
        assertEquals(AiEs.casa, practice.entry(0))
        assertFalse(practice.isExplainedByAi(0))
        val mesa = practice.entry(1)
        assertEquals("mesa", mesa.lemma)
        assertEquals(listOf(Gender.FEMININE), mesa.genders)
        assertEquals("der Tisch", mesa.mainMeaning)
        assertTrue(practice.isExplainedByAi(1))
    }

    @Test
    fun `recall needs the article of a noun with known gender`() {
        assertEquals(grade(AnswerResult.CORRECT), practice.gradeRecall(0, "la casa").pair())
        assertEquals(
            grade(AnswerResult.NEAR_MISS, AnswerCategory.ARTICLE_MISSING),
            practice.gradeRecall(0, "casa").pair(),
        )
        assertEquals(
            grade(AnswerResult.NEAR_MISS, AnswerCategory.ARTICLE_WRONG),
            practice.gradeRecall(0, "el casa").pair(),
        )
        // The same for a word not found, with the gender from the service.
        assertEquals(grade(AnswerResult.CORRECT), practice.gradeRecall(1, "La Mesa").pair())
        assertEquals(
            grade(AnswerResult.NEAR_MISS, AnswerCategory.ARTICLE_MISSING),
            practice.gradeRecall(1, "mesa").pair(),
        )
    }

    @Test
    fun `a word not found accepts its lemma and alternatives, without gender no article`() {
        assertEquals(grade(AnswerResult.CORRECT), practice.gradeRecall(4, "kiwi").pair())
        assertEquals(grade(AnswerResult.CORRECT), practice.gradeRecall(4, "kivi").pair())
        assertEquals(grade(AnswerResult.WRONG), practice.gradeRecall(4, "sol").pair())
        assertEquals(listOf("kiwi", "kivi"), practice.acceptedRecall(4))
        assertEquals(listOf("la casa"), practice.acceptedRecall(0))
    }

    @Test
    fun `another entry of the lexicon is wrong in recall`() {
        assertEquals(grade(AnswerResult.WRONG), practice.gradeRecall(0, "la sol").pair())
    }

    @Test
    fun `the gap is graded after doc-4 R8_2`() {
        assertEquals(listOf("roja"), practice.acceptedSentence(3))
        assertEquals(grade(AnswerResult.CORRECT), practice.gradeSentence(3, "roja").pair())
        assertEquals(
            grade(AnswerResult.NEAR_MISS, AnswerCategory.LEMMA_INSTEAD_OF_FORM),
            practice.gradeSentence(3, "rojo").pair(),
        )
        val other = practice.gradeSentence(3, "rojas")!!
        assertEquals(AnswerResult.NEAR_MISS, other.result)
        assertEquals("f.pl", other.givenCell)
        assertNull(practice.gradeSentence(0, "casa"))
        assertEquals(emptyList<String>(), practice.acceptedSentence(0))
    }

    @Test
    fun `recognize offers the main meaning and distractors of the lesson with the same part of speech first`() {
        repeat(20) { seed ->
            val options = practice.options(0, Random(seed))
            assertEquals(setOf("das Haus", "der Tisch", "die Sonne", "die Kiwi"), options.toSet())
            assertEquals(4, options.size)
        }
        assertEquals(grade(AnswerResult.CORRECT), practice.gradeRecognize(0, "das Haus").pair())
        assertEquals(grade(AnswerResult.WRONG), practice.gradeRecognize(0, "der Tisch").pair())
    }

    @Test
    fun `then other words of the lesson, then the lexicon`() {
        val nouns = setOf("das Haus", "der Tisch", "die Sonne", "die Kiwi")
        val options = practice.options(3, Random(1))
        assertTrue("rot" in options)
        assertEquals(3, (options - "rot").count { it in nouns })

        val small =
            Photo.lesson(
                answer(
                    listOf(
                        photoWord("casa", gender = "f", meaning = "das Haus"),
                        photoWord("mesa", gender = "f", meaning = "der Tisch"),
                    ),
                ),
            )
        val fromLexicon = PhotoLessonPractice(small, AiEs.index).options(0, Random(2))
        assertEquals(4, fromLexicon.toSet().size)
        assertTrue("das Haus" in fromLexicon && "der Tisch" in fromLexicon)
    }
}
