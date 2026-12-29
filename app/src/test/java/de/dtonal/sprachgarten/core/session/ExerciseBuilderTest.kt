package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AnswerGrader
import de.dtonal.sprachgarten.core.learner.AnswerLexicon
import de.dtonal.sprachgarten.core.learner.DistractorPicker
import de.dtonal.sprachgarten.core.learner.Es
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.FormIndex
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.learner.trainingEntry
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitType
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
        visibility: SentenceVisibility = SentenceVisibility.EVERYTHING,
        wordCells: List<FormCell> = emptyList(),
        random: Random = Random(1),
        extra: List<ExampleSentence> = emptyList(),
    ) = builder.build(
        exercise = exercise,
        entry = entry,
        progress = progress,
        language = language,
        candidates = Es.all,
        speechAvailable = speechAvailable,
        soundOff = soundOff,
        lastSentenceIndex = lastSentenceIndex,
        visibility = visibility,
        wordCells = wordCells,
        random = random,
        extraSentences = extra,
    )

    @Test
    fun `personal words use normal grading and only verified sentences advance the final stage`() {
        val word = PersonalWord("lila", Es.rojo.partOfSpeech, listOf("violett"))
        val index = FormIndex(Es.all, emptyMap(), language)

        fun entry(text: String) =
            word
                .copy(
                    examples =
                        listOf(
                            Es.rojo.examples
                                .first()
                                .copy(text = text, units = setOf(BASE_UNIT.id)),
                        ),
                ).trainingEntry("personal:es:test", index, listOf(BASE_UNIT), setOf(Es.casa.id))
        val invalid = entry("Desconocidox [[lila]].")
        val recall = build(invalid, progress(invalid, 4))
        assertEquals(3, recall.finalStage)
        assertEquals(AnswerResult.CORRECT, builder.grade(recall, "lila", lexicon).result)
        assertTrue(entry("Casa [[lilas]].").examples.isEmpty())
        val valid = entry("Casa [[lila]].")
        val locked = build(valid, progress(valid, 4), visibility = SentenceVisibility(listOf(BASE_UNIT), emptySet()))
        assertEquals(4, locked.finalStage)
        assertTrue(locked is ExerciseTask.Recall)
        val gap = build(valid, progress(valid, 4)) as ExerciseTask.Gap
        assertEquals(AnswerResult.CORRECT, builder.grade(gap, "lila", lexicon).result)
    }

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
    fun `stage 3 shows the hint of bundled and own words`() {
        val tener =
            Es.trabajar.copy(
                id = "es-000015",
                lemma = "tener",
                meanings = listOf("haben"),
                hint = "Besitz",
                examples = emptyList(),
            )
        val ownHaber =
            PersonalWord("haber", PartOfSpeech.VERB, listOf("haben"), hint = "Hilfsverb")
                .validated()
                .trainingEntry("personal:es:haber", null, emptyList(), emptySet())

        val bundled = build(tener, progress(tener, 3)) as ExerciseTask.Recall
        val own = build(ownHaber, progress(ownHaber, 3)) as ExerciseTask.Recall

        assertEquals("haben", bundled.meaning)
        assertEquals("Besitz", bundled.hint)
        assertEquals("haben", own.meaning)
        assertEquals("Hilfsverb", own.hint)
    }

    @Test
    fun `stage 4 shows a usable sentence and avoids the one shown last`() {
        val first = build(Es.rojo, progress(Es.rojo, 4), lastSentenceIndex = 0) as ExerciseTask.Gap
        val second = build(Es.rojo, progress(Es.rojo, 4), lastSentenceIndex = 1) as ExerciseTask.Gap

        assertEquals(4, first.finalStage)
        assertEquals(1, first.sentenceIndex)
        assertEquals("roja", first.sentence.form)
        assertEquals("rojo", first.hint)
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
    fun `stage 4 without a visible sentence asks like stage 3 and counts as stage 4`() {
        // doc-11 G11.4, G16.3: rojo keeps final stage 4, but no unit of its sentences is unlocked.
        val nothingUnlocked = SentenceVisibility(listOf(BASE_UNIT), emptySet())
        val task = build(Es.rojo, progress(Es.rojo, 4), visibility = nothingUnlocked) as ExerciseTask.Recall

        assertEquals(4, task.stage)
        assertEquals(4, task.finalStage)
        assertTrue(task.replacesGap)
        assertEquals("rot", task.meaning)
        assertEquals(AnswerResult.CORRECT, builder.grade(task, "rojo", lexicon).result)
        assertEquals(AnswerResult.WRONG, builder.grade(task, "roja", lexicon).result)
    }

    @Test
    fun `stage 4 shows only a visible sentence`() {
        val rojo =
            Es.rojo.copy(
                examples =
                    listOf(
                        Es.rojo.examples[0].copy(units = setOf(BASE_UNIT.id, "es.unbekannt")),
                        Es.rojo.examples[1].copy(units = setOf(BASE_UNIT.id)),
                    ),
            )
        val baseUnlocked = SentenceVisibility(listOf(BASE_UNIT), setOf(BASE_UNIT.id))

        repeat(10) { seed ->
            val task =
                build(rojo, progress(rojo, 4), lastSentenceIndex = 1, visibility = baseUnlocked, random = Random(seed))
            assertEquals(1, (task as ExerciseTask.Gap).sentenceIndex)
        }
    }

    @Test
    fun `stage 3 is never marked as substitute`() {
        assertFalse((build(Es.coche, progress(Es.coche, 3)) as ExerciseTask.Recall).replacesGap)
        assertFalse((build(Es.casa, progress(Es.casa, 4)) as ExerciseTask.Recall).replacesGap)
    }

    @Test
    fun `a verb stored on stage 4 without an infinitive sentence is asked on stage 3`() {
        // doc-11 G11.4, G16.3: the effective stage is the final stage 3, not a substitute for stage 4.
        val task = build(Es.hablar, progress(Es.hablar, 4)) as ExerciseTask.Recall

        assertEquals(3, task.finalStage)
        assertEquals(3, task.stage)
        assertFalse(task.replacesGap)
    }

    @Test
    fun `another form of the word in the gap is a near miss`() {
        // doc-11 G14.4: rojos instead of roja; the word is recalled, the unit checks the form.
        val cells =
            listOf(
                FormCell("m.sg", "rojo", emptySet()),
                FormCell("f.sg", "roja", emptySet()),
                FormCell("m.pl", "rojos", emptySet()),
                FormCell("f.pl", "rojas", emptySet()),
            )
        val gap = build(Es.rojo, progress(Es.rojo, 4), lastSentenceIndex = 0, wordCells = cells) as ExerciseTask.Gap

        assertEquals("roja", gap.sentence.form)
        val grade = builder.grade(gap, "rojas", lexicon)
        assertEquals(AnswerResult.NEAR_MISS, grade.result)
        assertEquals(setOf(AnswerCategory.OTHER_FORM_OF_WORD), grade.categories)
        assertEquals("f.pl", grade.givenCell)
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
        val gap = build(Es.rojo, progress(Es.rojo, 4), lastSentenceIndex = 1)

        assertEquals(AnswerResult.CORRECT, builder.grade(recall, "el coche", lexicon).result)
        assertEquals(AnswerResult.OTHER_MATCHING_WORD, builder.grade(recall, "el auto", lexicon).result)
        assertEquals(AnswerResult.CORRECT, builder.grade(gap, "rojos", lexicon).result)
        assertEquals(AnswerResult.NEAR_MISS, builder.grade(gap, "rojso", lexicon).result)
    }

    @Test
    fun `options are picked anew for every exercise`() {
        val many = (1..20).map { (build(Es.casa, random = Random(it)) as ExerciseTask.Choice).options }

        assertNotEquals(1, many.toSet().size)
        assertNull(many.firstOrNull { it.size != it.toSet().size })
    }

    private companion object {
        val BASE_UNIT = GrammarUnit("es.satz.aussage", "es", "Aussagesatz", UnitType.SYNTAX, UnitLadder.SYNTAX, "A1", 1)
    }

    @Test
    fun poolFillsHiddenGapWithoutRaisingFinalStage() {
        val visibility = SentenceVisibility(listOf(BASE_UNIT), setOf(BASE_UNIT.id))
        val extra = listOf(ExampleSentence("Es [[rojo]].", "Es ist rot.", units = setOf(BASE_UNIT.id)))
        val gap = build(Es.rojo, progress(Es.rojo, 4), visibility = visibility, extra = extra) as ExerciseTask.Gap
        assertEquals(extra.single(), gap.sentence)
        assertEquals(AnswerResult.CORRECT, builder.grade(gap, "rojo", lexicon).result)
        val bare = Es.rojo.copy(examples = emptyList())
        assertEquals(3, build(bare, progress(bare, 4), extra = extra).finalStage)
    }

    @Test
    fun `a wrong choice names the chosen distractor with its word and leaves the grade as it is`() {
        val task = build(Es.perro) as ExerciseTask.Choice
        val chosen = task.distractors.first()

        val grade = builder.grade(task, chosen.meaning, lexicon)

        assertEquals(AnswerResult.WRONG, grade.result)
        assertEquals(task.options.toSet() - task.correctOption, task.distractors.map { it.meaning }.toSet())
        assertEquals(listOf(chosen), builder.confusedWith(task, chosen.meaning, grade, lexicon))
        val right = builder.grade(task, task.correctOption, lexicon)
        assertTrue(builder.confusedWith(task, task.correctOption, right, lexicon).isEmpty())
    }

    @Test
    fun `the distractors of a choice carry display form and speech text of their entries`() {
        val task = build(Es.perro) as ExerciseTask.Choice
        assertTrue(task.distractors.isNotEmpty())
        task.distractors.forEach { other ->
            val entry = Es.all.single { it.id == other.entryId }
            assertEquals(OtherWord.of(entry, language), other)
        }
        assertEquals(OtherWord(Es.casa.id, "la casa", "la casa", "das Haus"), OtherWord.of(Es.casa, language))
    }

    @Test
    fun `typing another entry in stage 3 names its main meaning, a near miss or nonsense names nothing`() {
        val task = build(Es.perro, progress(Es.perro, 3)) as ExerciseTask.Recall

        val wrong = builder.grade(task, "pero", lexicon)
        assertEquals(AnswerResult.WRONG, wrong.result)
        assertEquals(
            listOf(OtherWord(Es.pero.id, "pero", "pero", "aber")),
            builder.confusedWith(task, "pero", wrong, lexicon),
        )
        val withArticle = builder.grade(task, "el pero", lexicon)
        assertEquals(listOf(Es.pero.id), builder.confusedWith(task, "el pero", withArticle, lexicon).map { it.entryId })

        val nearMiss = builder.grade(task, "el perrro", lexicon)
        assertEquals(AnswerResult.NEAR_MISS, nearMiss.result)
        assertTrue(builder.confusedWith(task, "el perrro", nearMiss, lexicon).isEmpty())
        val nonsense = builder.grade(task, "xyz", lexicon)
        assertTrue(builder.confusedWith(task, "xyz", nonsense, lexicon).isEmpty())
        val empty = builder.grade(task, "", lexicon)
        assertTrue(builder.confusedWith(task, "", empty, lexicon).isEmpty())
    }
}
