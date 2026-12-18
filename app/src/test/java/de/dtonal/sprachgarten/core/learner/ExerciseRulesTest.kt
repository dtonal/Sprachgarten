package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import de.dtonal.sprachgarten.lang.sv.SwedishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class ExerciseRulesTest {
    private val exercises = ExerciseRules(LadderRules.DEFAULT)
    private val es = SpanishLanguageModule
    private val all = SentenceVisibility.EVERYTHING

    @Test
    fun `entry with a gap sentence has final stage 4`() {
        assertEquals(4, exercises.finalStage(Es.rojo, es))
        assertEquals(4, exercises.finalStage(Es.tenerGanas, es))
        assertEquals(4, exercises.finalStage(Es.trabajar, es))
    }

    @Test
    fun `a verb without an infinitive sentence ends on stage 3`() {
        // doc-11 G11.4: hablar has usable sentences, but only with conjugated forms.
        assertEquals(listOf(0, 1), exercises.usableSentences(Es.hablar, es))
        assertEquals(emptyList<Int>(), exercises.gapSentences(Es.hablar, es))
        assertEquals(3, exercises.finalStage(Es.hablar, es))
        assertEquals(
            2,
            ExerciseRules(LadderRules(verbFinalStageWithoutInfinitiveSentence = 2)).finalStage(Es.hablar, es),
        )
    }

    @Test
    fun `a verb asks only its infinitive sentences in the gap`() {
        assertEquals(listOf(1), exercises.gapSentences(Es.trabajar, es))
        assertEquals(1, exercises.pickSentence(Es.trabajar, es, lastIndex = 1, visibility = all))
        assertNull(exercises.pickSentence(Es.hablar, es, lastIndex = null, visibility = all))
    }

    @Test
    fun `an alternative of the lemma counts as infinitive`() {
        val verb =
            Es.trabajar.copy(
                alternatives = listOf("currar"),
                examples = listOf(ExampleSentence("Mañana tengo que [[currar]].", "Morgen muss ich arbeiten.")),
            )

        assertEquals(4, exercises.finalStage(verb, es))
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
        assertEquals(3, ExerciseRules(LadderRules(maxStage = 3, knownAlreadyStage = 3)).finalStage(Es.rojo, es))
    }

    @Test
    fun `the sentence shown last is not picked again if there is another`() {
        repeat(20) { seed ->
            assertEquals(1, exercises.pickSentence(Es.rojo, es, lastIndex = 0, visibility = all, random = Random(seed)))
        }
        assertEquals(0, exercises.pickSentence(Es.tenerGanas, es, lastIndex = 0, visibility = all))
        assertNull(exercises.pickSentence(Es.casa, es, lastIndex = null, visibility = all))
    }

    @Test
    fun `without a last sentence every usable one can be picked`() {
        val picked =
            (0 until 50)
                .map {
                    exercises.pickSentence(
                        Es.rojo,
                        es,
                        lastIndex = null,
                        visibility = all,
                        random = Random(it),
                    )
                }.toSet()

        assertEquals(setOf(0, 1), picked)
    }

    @Test
    fun `only visible gap sentences are picked, the final stage counts all of them`() {
        // doc-11 G11.2, G11.4: rojos needs a unit that is not unlocked, roja only the base unit.
        val catalog =
            listOf(BASE, AGREEMENT).mapIndexed { index, id ->
                GrammarUnit(id, "es", id, UnitType.AGREEMENT, UnitLadder.AGREEMENT, "A1", index + 1)
            }
        val rojo =
            Es.rojo.copy(
                examples =
                    listOf(
                        Es.rojo.examples[0].copy(units = setOf(BASE, AGREEMENT)),
                        Es.rojo.examples[1].copy(units = setOf(BASE)),
                    ),
            )
        val baseOnly = SentenceVisibility(catalog, setOf(BASE))
        val nothing = SentenceVisibility(catalog, emptySet())

        assertEquals(listOf(1), exercises.visibleGapSentences(rojo, es, baseOnly))
        repeat(10) { seed ->
            assertEquals(
                1,
                exercises.pickSentence(rojo, es, lastIndex = 1, visibility = baseOnly, random = Random(seed)),
            )
        }
        assertEquals(emptyList<Int>(), exercises.visibleGapSentences(rojo, es, nothing))
        assertNull(exercises.pickSentence(rojo, es, lastIndex = null, visibility = nothing))
        assertEquals(4, exercises.finalStage(rojo, es))
    }

    @Test
    fun `gap hint is the lemma if the form in the sentence differs from it`() {
        assertEquals("hablar", exercises.gapHint(Es.hablar, Es.hablar.examples[0], es))
        assertEquals("trabajar", exercises.gapHint(Es.trabajar, Es.trabajar.examples[0], es))
    }

    @Test
    fun `gap hint is the lemma of a phrase whose form in the sentence differs`() {
        assertEquals("tener ganas de", exercises.gapHint(Es.tenerGanas, Es.tenerGanas.examples[0], es))
    }

    @Test
    fun `no gap hint if the form equals the lemma after normalization`() {
        val infinitive = ExampleSentence("Quiero [[trabajar]] mañana.", "Ich will morgen arbeiten.")
        val capitalized = ExampleSentence("[[¡Trabajar]] es bueno!", "Arbeiten ist gut!")

        assertNull(exercises.gapHint(Es.trabajar, infinitive, es))
        assertNull(exercises.gapHint(Es.trabajar, capitalized, es))
    }

    @Test
    fun `no gap hint if the form equals an alternative of the lemma`() {
        val sentence = ExampleSentence("Vi un [[video]] ayer.", "Ich habe gestern ein Video gesehen.")

        assertNull(exercises.gapHint(Es.video, sentence, es))
    }

    @Test
    fun `no gap hint if another accepted form equals the lemma`() {
        val sentence =
            ExampleSentence("Mañana [[hablo]] con el jefe.", "Morgen spreche ich mit dem Chef.", listOf("hablar"))

        assertNull(exercises.gapHint(Es.hablar, sentence, es))
    }

    @Test
    fun `no gap hint if the form differs from the lemma only by the rules of the language module`() {
        val sentence = ExampleSentence("Jag vill [[att prata]] nu.", "Ich will jetzt sprechen.")

        assertNull(exercises.gapHint(Sv.prata, sentence, SwedishLanguageModule))
    }

    private companion object {
        const val BASE = "es.satz.aussage"
        const val AGREEMENT = "es.adj.kongruenz"
    }
}
