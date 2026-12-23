package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.Photo
import de.dtonal.sprachgarten.core.learner.Photo.photoWord
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind.RECALL
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind.RECOGNIZE
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind.SENTENCE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Order of the exercises of a photo lesson and the repetition of wrong answers (doc-13 P7.2). */
class PhotoLessonRunTest {
    private fun e(
        word: Int,
        kind: PhotoExerciseKind,
        retry: Boolean = false,
    ) = PhotoExercise(word, kind, retry)

    /** For every two exercises of the same word: how many others lie between them. */
    private fun gaps(plan: List<PhotoExercise>): List<Int> =
        plan.indices.flatMap { i ->
            val next = (i + 1 until plan.size).firstOrNull { plan[it].word == plan[i].word }
            listOfNotNull(next?.let { it - i - 1 })
        }

    @Test
    fun `recognize comes first for all words, then recall and sentences mixed`() {
        val plan = PhotoLessonPlanner.plan(listOf(0, 1, 2, 3, 4), withSentence = setOf(0, 2, 3))
        assertEquals((0..4).map { e(it, RECOGNIZE) }, plan.take(5))
        assertEquals(5 + 5 + 3, plan.size)
        // A sentence after the recall of its word.
        listOf(0, 2, 3).forEach { word ->
            assertTrue(plan.indexOf(e(word, RECALL)) < plan.indexOf(e(word, SENTENCE)))
        }
        assertTrue(gaps(plan).all { it >= PhotoLessonRules.DEFAULT.photoExerciseGapMin })
        assertEquals(
            listOf(
                e(0, RECALL),
                e(1, RECALL),
                e(2, RECALL),
                e(3, RECALL),
                e(0, SENTENCE),
                e(4, RECALL),
                e(2, SENTENCE),
                e(3, SENTENCE),
            ),
            plan.drop(5),
        )
    }

    @Test
    fun `the gap holds as far as possible`() {
        val plan = PhotoLessonPlanner.plan(listOf(7, 8), withSentence = setOf(7))
        assertEquals(listOf(e(7, RECOGNIZE), e(8, RECOGNIZE), e(7, RECALL), e(8, RECALL), e(7, SENTENCE)), plan)
        assertEquals(listOf(e(7, RECOGNIZE), e(7, RECALL)), PhotoLessonPlanner.plan(listOf(7), emptySet()))
        assertEquals(emptyList<PhotoExercise>(), PhotoLessonPlanner.plan(emptyList(), emptySet()))
    }

    @Test
    fun `the plan of a lesson leaves out deselected words and uses its sentences`() {
        val lesson =
            Photo.lesson(
                Photo.answer(
                    listOf(
                        photoWord("sol", gender = "m", meaning = "die Sonne"),
                        photoWord("casa", gender = "f", meaning = "das Haus"),
                        photoWord("rojo", pos = "adjective", meaning = "rot"),
                    ),
                    sentences = listOf(Photo.sentence("rojo", "El sol es [[rojo]].")),
                ),
            )
        assertEquals(AiEs.rojo.id, lesson.word(2)?.entryId)
        val plan = PhotoLessonPlanner.plan(lesson, words = setOf(0, 2))
        assertEquals(listOf(e(0, RECOGNIZE), e(2, RECOGNIZE), e(0, RECALL), e(2, RECALL), e(2, SENTENCE)), plan)
    }

    @Test
    fun `a wrong answer comes once more at the end with the same kind of exercise`() {
        val run = PhotoLessonRun(listOf(e(0, RECOGNIZE), e(1, RECOGNIZE), e(0, RECALL), e(1, RECALL)))
        run.onAnswer(AnswerResult.WRONG) // 0 recognize
        run.onAnswer(AnswerResult.CORRECT)
        run.onAnswer(AnswerResult.WRONG) // 0 recall: the word already comes back once
        run.onAnswer(AnswerResult.NEAR_MISS)
        assertEquals(e(0, RECOGNIZE, retry = true), run.current)
        run.onAnswer(AnswerResult.WRONG) // never a second time
        assertNull(run.current)
        assertTrue(run.isFinished)
        assertEquals(setOf(0, 1), run.practisedWords)
    }

    @Test
    fun `without photoRetryWrongOnce nothing is repeated`() {
        val run = PhotoLessonRun(listOf(e(0, RECOGNIZE)), PhotoLessonRules(photoRetryWrongOnce = false))
        run.onAnswer(AnswerResult.WRONG)
        assertTrue(run.isFinished)
    }

    @Test
    fun `a reported word or sentence leaves the run`() {
        val run = PhotoLessonRun(listOf(e(0, RECOGNIZE), e(1, RECOGNIZE), e(0, RECALL), e(1, RECALL), e(1, SENTENCE)))
        run.onAnswer(AnswerResult.CORRECT)
        run.remove(0)
        run.removeSentence(1)
        assertEquals(e(1, RECOGNIZE), run.current)
        run.onAnswer(AnswerResult.CORRECT)
        run.onAnswer(AnswerResult.CORRECT)
        assertTrue(run.isFinished)
        assertEquals(setOf(1), run.practisedWords)
    }
}
