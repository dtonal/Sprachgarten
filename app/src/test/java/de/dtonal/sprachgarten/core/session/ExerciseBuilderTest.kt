package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AnswerGrader
import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.learner.DistractorPicker
import de.dtonal.sprachgarten.core.learner.Es
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExerciseBuilderTest {
    private val rules = LadderRules.DEFAULT
    private val builder =
        ExerciseBuilder(rules, ExerciseRules(rules), DistractorPicker(rules), AnswerGrader(rules))
    private val language = SpanishLanguageModule
    private val lexicon = AnswerLexicon(Es.all, language)

    private fun progress(
        entry: LexiconEntry,
        stage: Int,
    ) = EntryProgress(entry.id, stage, LearningStatus.IN_TRAINING, FsrsCard.new(NOW))

    private fun build(
        entry: LexiconEntry,
        progress: EntryProgress? = null,
        exercise: Exercise =
            if (progress == null) {
                Exercise(entry.id, ExerciseOccasion.NEW_WORD, 1)
            } else {
                Exercise(entry.id, ExerciseOccasion.DUE)
            },
        speechAvailable: Boolean = true,
        soundOff: Boolean = false,
        lastSentenceIndex: Int? = null,
        random: Random = Random(1),
    ) = builder.build(exercise, entry, progress, language, Es.all, speechAvailable, soundOff, lastSentenceIndex, random)

    @Test
    fun `an unknown entry starts on stage 1 with four options and kenne ich schon`() {
        val task = build(Es.casa) as ExerciseTask.Choice

        assertEquals(1, task.stage)
        assertEquals(4, task.options.size)
        assertTrue("das Haus" in task.options)
        assertEquals("das Haus", task.correctOption)
        assertEquals("la casa", task.word)
        assertFalse(task.audioOnly)
        assertNull(task.listening)
        assertTrue(task.offersKnownAlready)
    }

    @Test
    fun `kenne ich schon is only offered on the first contact`() {
        val secondContact =
            build(Es.casa, progress(Es.casa, 1), Exercise(Es.casa.id, ExerciseOccasion.NEW_WORD, 2))
        val afterDescent = build(Es.casa, progress(Es.casa, 1))

        assertFalse((secondContact as ExerciseTask.Choice).offersKnownAlready)
        assertFalse((afterDescent as ExerciseTask.Choice).offersKnownAlready)
    }

    @Test
    fun `stage 2 is audio only when a voice is available`() {
        val task = build(Es.casa, progress(Es.casa, 2)) as ExerciseTask.Choice

        assertEquals(2, task.stage)
        assertTrue(task.audioOnly)
        assertEquals(ListeningMode.HEARD, task.listening)
        assertFalse(task.offersKnownAlready)
    }

    @Test
    fun `stage 2 without a voice is shown like stage 1 and graded as stage 2`() {
        val task = build(Es.casa, progress(Es.casa, 2), speechAvailable = false) as ExerciseTask.Choice

        assertEquals(2, task.stage)
        assertFalse(task.audioOnly)
        assertEquals(ListeningMode.NO_VOICE, task.listening)
    }

    @Test
    fun `stage 2 with the sound off is shown like stage 1 and graded as stage 2`() {
        val withVoice = build(Es.casa, progress(Es.casa, 2), soundOff = true) as ExerciseTask.Choice
        val withoutVoice =
            build(Es.casa, progress(Es.casa, 2), speechAvailable = false, soundOff = true) as ExerciseTask.Choice

        assertEquals(2, withVoice.stage)
        assertFalse(withVoice.audioOnly)
        // The learner's choice is logged even if there is no voice either.
        assertEquals(ListeningMode.SOUND_OFF, withVoice.listening)
        assertEquals(ListeningMode.SOUND_OFF, withoutVoice.listening)
    }

    @Test
    fun `the sound off leaves stage 1 unchanged`() {
        val task = build(Es.casa, soundOff = true) as ExerciseTask.Choice

        assertNull(task.listening)
        assertTrue(task.offersKnownAlready)
    }

    @Test
    fun `a task only heard is shown without sound, one already shown keeps its reason`() {
        val heard = build(Es.casa, progress(Es.casa, 2)) as ExerciseTask.Choice

        val muted = heard.withoutSound(ListeningMode.SOUND_OFF)

        assertEquals(ListeningMode.SOUND_OFF, muted.listening)
        assertEquals(muted, muted.withoutSound(ListeningMode.NO_VOICE))
        val stage1 = build(Es.casa) as ExerciseTask.Choice
        assertEquals(stage1, stage1.withoutSound(ListeningMode.SOUND_OFF))
    }

    @Test
    fun `stage 3 asks for the word with article for nouns`() {
        val noun = build(Es.casa, progress(Es.casa, 3)) as ExerciseTask.Recall
        val verb = build(Es.trabajar, progress(Es.trabajar, 3)) as ExerciseTask.Recall

        assertEquals("das Haus", noun.meaning)
        assertTrue(noun.withArticle)
        assertFalse(verb.withArticle)
    }

    @Test
    fun `stage 4 shows a usable sentence and avoids the one shown last`() {
        val first = build(Es.hablar, progress(Es.hablar, 4), lastSentenceIndex = 0) as ExerciseTask.Gap
        val second = build(Es.hablar, progress(Es.hablar, 4), lastSentenceIndex = 1) as ExerciseTask.Gap

        assertEquals(4, first.finalStage)
        assertEquals(1, first.sentenceIndex)
        assertEquals("hablo", first.sentence.form)
        assertEquals("hablar", first.hint)
        assertEquals(0, second.sentenceIndex)
    }

    @Test
    fun `an entry without usable sentence never goes above stage 3`() {
        val task = build(Es.casa, progress(Es.casa, 4))

        assertEquals(3, task.finalStage)
        assertEquals(3, task.stage)
        assertTrue(task is ExerciseTask.Recall)
    }

    @Test
    fun `grades the chosen option`() {
        val task = build(Es.casa) as ExerciseTask.Choice
        val wrong = task.options.first { it != task.correctOption }

        assertEquals(AnswerResult.CORRECT, builder.grade(task, "das Haus", lexicon).result)
        assertEquals(AnswerResult.WRONG, builder.grade(task, wrong, lexicon).result)
    }

    @Test
    fun `grades typed answers of stages 3 and 4`() {
        val recall = build(Es.coche, progress(Es.coche, 3))
        val gap = build(Es.hablar, progress(Es.hablar, 4), lastSentenceIndex = 1)

        assertEquals(AnswerResult.CORRECT, builder.grade(recall, "el coche", lexicon).result)
        assertEquals(AnswerResult.OTHER_MATCHING_WORD, builder.grade(recall, "el auto", lexicon).result)
        assertEquals(AnswerResult.CORRECT, builder.grade(gap, "hablé", lexicon).result)
        assertEquals(AnswerResult.NEAR_MISS, builder.grade(gap, "hable", lexicon).result)
    }

    @Test
    fun `options are picked anew for every exercise`() {
        val many = (1..20).map { (build(Es.casa, random = Random(it)) as ExerciseTask.Choice).options }

        assertNotEquals(1, many.toSet().size)
        assertNull(many.firstOrNull { it.size != it.toSet().size })
    }
}
