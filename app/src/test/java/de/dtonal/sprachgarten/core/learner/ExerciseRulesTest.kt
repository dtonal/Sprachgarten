package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class ExerciseRulesTest {
    private val exercises = ExerciseRules(LadderRules.DEFAULT)
    private val es = SpanishLanguageModule

    @Test
    fun `entry with a usable sentence has final stage 4`() {
        assertEquals(4, exercises.finalStage(Es.hablar, es))
        assertEquals(4, exercises.finalStage(Es.tenerGanas, es))
    }

    @Test
    fun `entry without a usable sentence has final stage 3`() {
        assertEquals(3, exercises.finalStage(Es.casa, es))
        // A phrase that is a whole sentence by itself has no gap sentence (R10).
        assertEquals(3, exercises.finalStage(Es.queTal, es))
    }

    @Test
    fun `sentences without translation are not usable`() {
        val entry = Es.trabajar.copy(examples = listOf(ExampleSentence("Yo [[trabajo]].", " ")))

        assertEquals(emptyList<Int>(), exercises.usableSentences(entry, es))
    }

    @Test
    fun `final stage follows maxStage`() {
        assertEquals(3, ExerciseRules(LadderRules(maxStage = 3, knownAlreadyStage = 3)).finalStage(Es.hablar, es))
    }

    @Test
    fun `the sentence shown last is not picked again if there is another`() {
        repeat(20) { seed ->
            assertEquals(1, exercises.pickSentence(Es.hablar, es, lastIndex = 0, random = Random(seed)))
        }
        assertEquals(0, exercises.pickSentence(Es.trabajar, es, lastIndex = 0))
        assertNull(exercises.pickSentence(Es.casa, es, lastIndex = null))
    }

    @Test
    fun `without a last sentence every usable one can be picked`() {
        val picked =
            (0 until 50)
                .map {
                    exercises.pickSentence(
                        Es.hablar,
                        es,
                        lastIndex = null,
                        random = Random(it),
                    )
                }.toSet()

        assertEquals(setOf(0, 1), picked)
    }
}
