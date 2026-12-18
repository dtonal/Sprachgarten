package de.dtonal.sprachgarten.core.ui.debug

import de.dtonal.sprachgarten.core.learner.AnswerGrader
import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.learner.DistractorPicker
import de.dtonal.sprachgarten.core.learner.Es
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.session.ExerciseBuilder
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DebugExercisesTest {
    private val rules = LadderRules.DEFAULT
    private val exerciseRules = ExerciseRules(rules)
    private val builder = ExerciseBuilder(rules, exerciseRules, DistractorPicker(rules), AnswerGrader(rules))
    private val exercises = DebugExercises(rules, exerciseRules, builder)
    private val language = SpanishLanguageModule
    private val lexicon = AnswerLexicon(Es.all, language)

    @Test
    fun `stages 1 to 3 can ask every entry`() {
        (1..3).forEach { stage -> assertEquals(Es.all, exercises.candidates(Es.all, stage, language)) }
    }

    @Test
    fun `stage 4 only asks entries with a usable sentence`() {
        // ¿qué tal? has a sentence, but it is the whole phrase and so not usable (doc-4 R8.1). hablar
        // has only sentences with a conjugated form and ends on stage 3 (doc-11 G11.4).
        assertEquals(listOf(Es.trabajar, Es.tenerGanas), exercises.candidates(Es.all, 4, language))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `a stage outside the ladder is rejected`() {
        exercises.candidates(Es.all, 5, language)
    }

    @Test
    fun `matching finds id, lemma and meaning, exact matches first`() {
        assertEquals(listOf(Es.si), exercises.matching(Es.all, "es-000013"))
        assertEquals(listOf(Es.coche, Es.auto), exercises.matching(Es.all, "das Auto"))
        // coche matches by its meaning "das Auto" and comes first in the lexicon; the exact lemma wins.
        assertEquals(listOf(Es.auto, Es.coche), exercises.matching(Es.all, "AUTO"))
        assertEquals(Es.all, exercises.matching(Es.all, "  "))
    }

    @Test
    fun `pick takes the best match or a random candidate`() {
        assertEquals(Es.hablar, exercises.pick(Es.all, "hablar"))
        assertNull(exercises.pick(exercises.candidates(Es.all, 4, language), "casa"))
        val random = exercises.pick(Es.all, null, Random(7))
        assertTrue(random in Es.all)
        assertNull(exercises.pick(emptyList(), null))
    }

    @Test
    fun `build asks the chosen stage, also for an entry never learned`() {
        val listen = exercises.build(Es.casa, 2, language, Es.all, speechAvailable = true, random = Random(1))
        val recall = exercises.build(Es.casa, 3, language, Es.all, speechAvailable = true, random = Random(1))
        val gap = exercises.build(Es.trabajar, 4, language, Es.all, speechAvailable = true, random = Random(1))

        assertEquals(2, listen.stage)
        assertTrue((listen as ExerciseTask.Choice).audioOnly)
        assertFalse(listen.offersKnownAlready)
        assertTrue(recall is ExerciseTask.Recall)
        assertTrue(gap is ExerciseTask.Gap)
        assertEquals(4, gap.stage)
    }

    @Test
    fun `stage 4 shows a sentence whatever units it needs and grades with the form table`() {
        // The test screen ignores the visibility rule (doc-11 G11.2) but grades like the training (G14.4).
        val trabajar = Es.trabajar.copy(examples = Es.trabajar.examples.map { it.copy(units = setOf("es.neu")) })
        val cells = listOf(FormCell("inf", "trabajar", emptySet()), FormCell("pres.1sg", "trabajo", emptySet()))
        val gap = exercises.build(trabajar, 4, language, Es.all, speechAvailable = true, wordCells = cells)

        assertTrue(gap is ExerciseTask.Gap)
        val grade = exercises.grade(gap, "trabajo", lexicon, DebugFeedback.REAL)
        assertEquals(AnswerResult.NEAR_MISS, grade.result)
        assertEquals(setOf(AnswerCategory.OTHER_FORM_OF_WORD), grade.categories)
    }

    @Test
    fun `real feedback grades the answer, forced feedback overrides it`() {
        val task = exercises.build(Es.casa, 3, language, Es.all, speechAvailable = true)

        assertEquals(Grade.CORRECT, exercises.grade(task, "la casa", lexicon, DebugFeedback.REAL))
        assertEquals(Grade.WRONG, exercises.grade(task, "la casa", lexicon, DebugFeedback.WRONG))
        assertEquals(
            AnswerResult.NEAR_MISS,
            exercises.grade(task, "xyz", lexicon, DebugFeedback.NEAR_MISS).result,
        )
        assertEquals(Grade.CORRECT, exercises.grade(task, "xyz", lexicon, DebugFeedback.CORRECT))
    }

    @Test
    fun `feedback is parsed from its name, real by default`() {
        assertEquals(DebugFeedback.NEAR_MISS, DebugFeedback.parse("near_miss"))
        assertEquals(DebugFeedback.WRONG, DebugFeedback.parse(" WRONG "))
        assertEquals(DebugFeedback.REAL, DebugFeedback.parse(null))
        assertEquals(DebugFeedback.REAL, DebugFeedback.parse("bogus"))
    }
}
