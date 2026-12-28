package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.Photo
import de.dtonal.sprachgarten.core.learner.Photo.answer
import de.dtonal.sprachgarten.core.learner.Photo.photoWord
import de.dtonal.sprachgarten.core.learner.Photo.sentence
import de.dtonal.sprachgarten.core.learner.PhotoLessonPractice
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** The exercises of a photo lesson as tasks, graded offline (doc-13 P7.1, P7.2, P7.4). */
class PhotoLessonSessionTest {
    /** 0 house (lexicon), 1 table (not in the lexicon, with a sentence), 2 red (lexicon). */
    private val lesson =
        Photo.lesson(
            answer(
                listOf(
                    photoWord("casa", gender = "f", meaning = "das Haus"),
                    photoWord("mesa", gender = "f", meaning = "der Tisch"),
                    photoWord("rojo", pos = "adjective", meaning = "rot"),
                ),
                sentences = listOf(sentence("mesa", "La [[mesa]] es roja.")),
            ),
        )

    private fun session(
        words: Collection<Int> = listOf(0, 1, 2),
        rules: PhotoLessonRules = PhotoLessonRules(photoExerciseGapMin = 0),
    ) = PhotoLessonSession(PhotoLessonPractice(lesson, AiEs.index), SpanishLanguageModule, words, rules, Random(1))

    /** Answers every task right and returns them in order. */
    private fun PhotoLessonSession.all(): List<PhotoTask> {
        val tasks = mutableListOf<PhotoTask>()
        while (true) {
            val task = task() ?: return tasks
            tasks += task
            answer(AnswerResult.CORRECT)
        }
    }

    @Test
    fun `recognizing comes first for every word, then recall and the sentence`() {
        val tasks = session().all()

        assertEquals(listOf(0, 1, 2), tasks.take(3).map { it.exercise.word })
        assertTrue(tasks.take(3).all { it is PhotoTask.Recognize })
        assertEquals(7, tasks.size)
        val table = tasks.filter { it.exercise.word == 1 }
        assertEquals(
            listOf(PhotoExerciseKind.RECOGNIZE, PhotoExerciseKind.RECALL, PhotoExerciseKind.SENTENCE),
            table.map { it.exercise.kind },
        )
    }

    @Test
    fun `tasks show the display form, mark words from the service and offer four options`() {
        val session = session()
        val house = session.task() as PhotoTask.Recognize

        assertEquals("la casa", house.word)
        assertFalse(house.explainedByAi)
        assertEquals(4, house.options.size)
        assertTrue(house.correctOption in house.options)
        assertEquals(AnswerResult.CORRECT, session.grade(house, "das Haus").result)
        assertEquals(AnswerResult.WRONG, session.grade(house, house.options.first { it != "das Haus" }).result)

        val tasks = session.all()
        val tableRecall = tasks.first { it.exercise.word == 1 && it is PhotoTask.Recall } as PhotoTask.Recall
        assertTrue(tableRecall.explainedByAi)
        assertEquals("der Tisch", tableRecall.meaning)
        assertTrue("A noun with known gender is typed with its article", tableRecall.withArticle)
        assertEquals(AnswerResult.CORRECT, session.grade(tableRecall, "la mesa").result)
        val red = tasks.first { it.exercise.word == 2 && it is PhotoTask.Recall } as PhotoTask.Recall
        assertFalse(red.withArticle)

        val sentence = tasks.single { it is PhotoTask.Sentence } as PhotoTask.Sentence
        assertEquals("La mesa es roja.", sentence.sentence.plainText)
        assertNull("The form equals the base form", sentence.hint)
        assertEquals(AnswerResult.CORRECT, session.grade(sentence, "mesa").result)
    }

    @Test
    fun `a wrong answer comes once more at the end and deselected words are left out`() {
        val session = session(words = listOf(0, 2))
        val first = session.task()!!
        session.answer(AnswerResult.WRONG)
        val rest = session.all()

        assertEquals(first.exercise.copy(retry = true), rest.last().exercise)
        assertTrue(rest.none { it.exercise.word == 1 })
        assertEquals(setOf(0, 2), session.practisedWords)
        assertTrue(session.isFinished)
    }

    @Test
    fun `a reported word goes with its sentence, a reported sentence alone`() {
        val words = session()
        words.task()
        words.answer(AnswerResult.CORRECT)
        words.removeWord(1)
        assertTrue(words.all().none { it.exercise.word == 1 })
        assertEquals(setOf(0, 2), words.practisedWords)

        val sentence = session()
        sentence.removeSentence(1)
        val tasks = sentence.all()
        assertTrue(tasks.none { it is PhotoTask.Sentence })
        assertEquals(2, tasks.count { it.exercise.word == 1 })
    }
}
