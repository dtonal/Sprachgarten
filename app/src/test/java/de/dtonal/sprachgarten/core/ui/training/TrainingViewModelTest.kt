package de.dtonal.sprachgarten.core.ui.training

import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechError
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.learner.AnswerGrader
import de.dtonal.sprachgarten.core.learner.AnswerRecorder
import de.dtonal.sprachgarten.core.learner.DistractorPicker
import de.dtonal.sprachgarten.core.learner.Es
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.learner.LadderPolicy
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.UnitAnswerGrader
import de.dtonal.sprachgarten.core.learner.UnitAnswerRecorder
import de.dtonal.sprachgarten.core.learner.UnitLadderPolicy
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.ListeningMode
import de.dtonal.sprachgarten.core.model.NewWordDosage
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.core.session.ExerciseBuilder
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.session.FakeAnswerLog
import de.dtonal.sprachgarten.core.session.FakeDosage
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeSessions
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.FormLabel
import de.dtonal.sprachgarten.core.session.NOW
import de.dtonal.sprachgarten.core.session.NewWordDosageController
import de.dtonal.sprachgarten.core.session.SessionPlanner
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.SessionStarter
import de.dtonal.sprachgarten.core.session.SummaryWord
import de.dtonal.sprachgarten.core.session.WordHolds
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.core.srs.FsrsState
import de.dtonal.sprachgarten.core.ui.FakeSpeechOutput
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
internal class TrainingViewModelTest {
    private val ladderRules = LadderRules.DEFAULT
    private val sessionRules = SessionRules.DEFAULT
    private val scheduler = FsrsScheduler(random = { 0.5 })
    private val clock = MutableClock(NOW)
    private val progress = FakeProgress()
    private val sessions = FakeSessions()
    private val dosage = FakeDosage()
    private val speech = FakeSpeechOutput()
    private val soundSetting = SoundSetting()
    private val unitProgress = FakeUnitProgress()
    private val holds = FakeHolds()
    private val spanish = Locale.forLanguageTag("es-ES")
    private val occasions = mutableListOf<Pair<String, AiRequestOccasion>>()

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel(
        entries: List<LexiconEntry> = Es.all,
        units: List<GrammarUnit> = emptyList(),
        forms: Map<String, List<FormCell>> = emptyMap(),
        lexicon: FakeLexicon = FakeLexicon(entries, units = units, forms = forms),
    ) = TrainingViewModel(
        starter =
            SessionStarter(
                unitProgress = unitProgress,
                ladder = UnitLadderPolicy(LadderRules.DEFAULT, FsrsScheduler(random = { 0.5 })),
                progressRepository = progress,
                answerLog = FakeAnswerLog(progress),
                lexicon = lexicon,
                dosageRepository = dosage,
                sessionRepository = sessions,
                controller = NewWordDosageController(sessionRules),
                planner = SessionPlanner(sessionRules),
                scheduler = scheduler,
                rules = sessionRules,
                clock = clock,
                holds = holds,
            ),
        builder =
            ExerciseBuilder(
                ladderRules,
                ExerciseRules(ladderRules),
                DistractorPicker(ladderRules),
                AnswerGrader(ladderRules),
            ),
        unitRecorder = UnitAnswerRecorder(unitProgress, UnitLadderPolicy(ladderRules, scheduler), ladderRules),
        unitGrader = UnitAnswerGrader(ladderRules),
        unitPolicy = UnitLadderPolicy(ladderRules, scheduler),
        answerLog = FakeAnswerLog(progress),
        recorder = AnswerRecorder(progress, LadderPolicy(ladderRules, scheduler), ladderRules),
        progress = progress,
        unitProgress = unitProgress,
        lexicon = lexicon,
        speech = speech,
        soundSetting = soundSetting,
        rules = sessionRules,
        clock = clock,
        languageModules = LanguageModules(setOf(SpanishLanguageModule)),
        aiContent = { tag, occasion -> occasions += tag to occasion },
        holds = WordHolds(holds, sessionRules, clock),
    )

    /** Only [entries] at [stage] are due, no new words are planned. */
    private fun onlyDue(
        stage: Int,
        vararg entries: LexiconEntry,
    ) {
        dosage.value = NewWordDosage(newWordsPer10Min = 0, lastAdjustedAt = null, lastAdjustmentAnswerId = null)
        entries.forEach {
            progress.stored[it.id] =
                EntryProgress(
                    entryId = it.id,
                    stage = stage,
                    status = LearningStatus.IN_TRAINING,
                    card =
                        FsrsCard(
                            state = FsrsState.REVIEW,
                            step = null,
                            stability = 10.0,
                            difficulty = 5.0,
                            due = NOW.minus(Duration.ofDays(1)),
                            lastReview = NOW.minus(Duration.ofDays(11)),
                        ),
                )
        }
    }

    private val TrainingViewModel.grammar get() = state.value as TrainingUiState.Grammar

    @Test
    fun `syntax check offers three sentences then two puzzles and accepts an alternative order`() {
        val unit = BASE_UNIT
        onlyDue(2, Es.trabajar)
        val sentences =
            (1..5).map {
                UnitSentence(
                    "Hoy trabajo en casa $it.",
                    "Beispiel",
                    setOf(unit.id),
                    wrongVariants = listOf("Hoy trabajo no en casa $it.", "Hoy en trabajo casa $it."),
                    alternativeOrders = listOf("Trabajo en casa $it hoy."),
                )
            }
        val lexicon =
            FakeLexicon(
                listOf(Es.trabajar),
                units = listOf(unit),
                sentences = mapOf(unit.id to sentences),
                cards = mapOf(unit.id to UnitCard(unit.id, "Rule")),
            )
        val vm = viewModel(lexicon = lexicon)
        vm.start(10)
        vm.introduce(true)
        val choice = checkNotNull(vm.grammar.item)
        assertEquals(3, choice.options.distinct().size)
        vm.choose(checkNotNull(choice.sentence).plainText)
        vm.next()
        val simple = checkNotNull(vm.grammar.item?.puzzle)
        assertEquals(simple.size, simple.tiles.size)
        assertTrue(simple.tiles !in simple.orders)
        vm.submit(simple.orders.last().joinToString(" "))
        vm.next()
        val hard = checkNotNull(vm.grammar.item?.puzzle)
        assertEquals(hard.size + 1, hard.tiles.size)
        assertTrue("no" in hard.tiles)
        vm.submit(hard.orders.first().joinToString(" "))
        assertTrue(
            unitProgress.stored.values
                .single()
                .isSettled,
        )
        vm.end()
        vm.close()
    }

    private fun startUnit(): TrainingViewModel {
        val unit = BASE_UNIT.copy(id = "es.forms", type = UnitType.FORM, ladder = UnitLadder.FORM)
        val word = Es.trabajar
        onlyDue(2, word)
        val cells =
            listOf("trabajo", "trabajas", "trabaja", "trabajamos").mapIndexed {
                i,
                text,
                ->
                FormCell("cell$i", text, setOf(unit.id))
            }
        val sentences = (1..5).map { UnitSentence("Texto $it [[trabajo]].", "Beispiel", setOf(unit.id)) }
        val lexicon =
            FakeLexicon(
                listOf(word),
                units = listOf(unit),
                forms = mapOf(word.id to cells),
                sentences =
                    mapOf(unit.id to sentences),
                cards = mapOf(unit.id to UnitCard(unit.id, "Rule")),
            )
        return viewModel(lexicon = lexicon).also { it.start(10) }
    }

    @Test
    fun `check stores the unit only once all stages have passed and leaves the word untouched`() {
        val vm = startUnit()
        assertEquals(3, vm.grammar.checkSize)
        vm.introduce(true)
        val first = checkNotNull(vm.grammar.item)
        assertEquals(4, first.options.distinct().size)
        vm.choose(first.form.expectedForm)
        vm.next()
        val second = checkNotNull(vm.grammar.item)
        assertTrue(second.form.expectedCell != first.form.expectedCell)
        vm.submit(second.form.expectedForm)
        vm.next()
        assertTrue(unitProgress.stored.isEmpty())
        val third = checkNotNull(vm.grammar.item)
        assertTrue(third.gap!!.contains("_____"))
        vm.submit(third.form.expectedForm)
        assertTrue(
            unitProgress.stored.values
                .single()
                .isSettled,
        )
        assertTrue(progress.log.isEmpty())
        vm.end()
        assertEquals(1, (vm.state.value as TrainingUiState.Finished).summary.knownUnits.size)
        vm.close()
        vm.showRules()
        assertEquals(
            "Rule",
            (vm.state.value as TrainingUiState.Rules)
                .cards
                .single()
                .card.rule,
        )
    }

    @Test
    fun `grammar topics distinguish settled from mastered and include the exact due instant`() {
        val vm = startUnit()
        vm.introduce(false)
        vm.end()
        vm.close()
        vm.showRules()
        val topic = (vm.state.value as TrainingUiState.Rules).cards.single()
        val due = topic.progress.card.due
        assertTrue(!topic.dueNow(due.minusMillis(1)))
        assertTrue(topic.dueNow(due))
        assertTrue(topic.dueNow(due.plusMillis(1)))
        assertTrue(!topic.copy(progress = topic.progress.copy(settledAt = due)).mastered)
        assertTrue(topic.copy(progress = topic.progress.copy(status = LearningStatus.MASTERED)).mastered)
    }

    @Test
    fun `wrong check shows solution then rule and cannot unlock twice`() {
        val vm = startUnit()
        vm.introduce(true)
        val first = checkNotNull(vm.grammar.item)
        vm.choose(first.options.first { it != first.form.expectedForm })
        assertEquals(
            AnswerResult.WRONG,
            vm.grammar.feedback
                ?.grade
                ?.result,
        )
        vm.next()
        assertTrue(vm.grammar.review)
        vm.introduce(false)
        assertEquals(
            1,
            unitProgress.stored.values
                .single()
                .stage,
        )
        vm.next()
        assertTrue(vm.state.value is TrainingUiState.Question)
    }

    @Test
    fun `a wrong form choice names chosen and sought form with their cells`() {
        val vm = startUnit()
        vm.introduce(true)
        val first = checkNotNull(vm.grammar.item)
        val wrong = first.options.first { it != first.form.expectedForm }

        vm.choose(wrong)

        val feedback = checkNotNull(vm.grammar.feedback)
        val forms = checkNotNull(feedback.forms)
        val chosenCell =
            first.form.wordCells
                .single { it.form == wrong }
                .cell
        assertEquals(FormLabel(wrong, "trabajar", chosenCell), forms.chosen)
        assertEquals(FormLabel(first.form.expectedForm, "trabajar", first.form.expectedCell), forms.expected)
        assertEquals(chosenCell, feedback.grade.givenCell)
    }

    @Test
    fun `understood unlocks without grading`() {
        val vm = startUnit()
        vm.introduce(false)
        assertEquals(
            1,
            unitProgress.stored.values
                .single()
                .stage,
        )
        assertEquals(
            null,
            unitProgress.stored.values
                .single()
                .card.lastReview,
        )
        assertTrue(vm.state.value is TrainingUiState.Question)
    }

    private val TrainingViewModel.question: TrainingUiState.Question
        get() = state.value as TrainingUiState.Question

    @Test
    fun `starts idle and shows the first new word on stage 1`() {
        val viewModel = viewModel()
        assertEquals(TrainingUiState.Idle, viewModel.state.value)

        viewModel.start(5)

        val task = viewModel.question.task as ExerciseTask.Choice
        assertEquals(Es.casa.id, task.entry.id)
        assertEquals(1, task.stage)
        assertEquals(4, task.options.size)
        assertTrue(task.offersKnownAlready)
        assertEquals(listOf("ñ", "á", "é", "í", "ó", "ú", "ü"), viewModel.question.specialCharacters)
        assertEquals(1, sessions.stored.size)
        // Stage 1: the word is seen and heard (doc-2 #6).
        assertEquals(listOf("la casa" to spanish), speech.spoken)
    }

    @Test
    fun `a chosen option is stored at once and shown with its result`() {
        val viewModel = viewModel()
        viewModel.start(5)
        clock.advance(Duration.ofSeconds(3))

        viewModel.choose("das Haus")

        val feedback = checkNotNull(viewModel.question.feedback)
        assertEquals(AnswerResult.CORRECT, feedback.grade.result)
        val logged = progress.log.single()
        assertEquals(Es.casa.id, logged.entryId)
        assertEquals(1, logged.exerciseStage)
        assertEquals("das Haus", logged.input)
        assertEquals(3_000, logged.responseTimeMillis)
        assertEquals(sessions.stored.single().id, logged.sessionId)
        assertEquals(ExerciseOccasion.NEW_WORD, logged.occasion)
        assertEquals(1, logged.contact)
        assertEquals(2, progress.stored.getValue(Es.casa.id).stage)
    }

    @Test
    fun `a wrong choice is shown as wrong and a second tap is ignored`() {
        val viewModel = viewModel()
        viewModel.start(5)
        val task = viewModel.question.task as ExerciseTask.Choice
        val wrong = task.options.first { it != task.correctOption }

        viewModel.choose(wrong)
        viewModel.choose(task.correctOption)

        assertEquals(
            AnswerResult.WRONG,
            viewModel.question.feedback
                ?.grade
                ?.result,
        )
        assertEquals(wrong, viewModel.question.feedback?.input)
        assertEquals(1, progress.log.size)
    }

    @Test
    fun `a wrong choice names the chosen word, stores the answer unchanged and plays nothing more`() {
        soundSetting.setSoundOff(true)
        val viewModel = viewModel()
        viewModel.start(5)
        val task = viewModel.question.task as ExerciseTask.Choice
        val chosen = task.distractors.first()

        viewModel.choose(chosen.meaning)

        val feedback = checkNotNull(viewModel.question.feedback)
        assertEquals(Grade.WRONG, feedback.grade)
        assertEquals(listOf(chosen), feedback.others)
        val logged = progress.log.single()
        assertEquals(chosen.meaning, logged.input)
        assertEquals(AnswerResult.WRONG, logged.result)
        assertTrue(logged.categories.isEmpty())
        assertEquals(1, progress.stored.getValue(task.entry.id).stage)
        assertTrue(speech.spoken.isEmpty())

        viewModel.readWord(chosen.wordSpeech)
        viewModel.readWord(task.wordSpeech)
        assertEquals(listOf(chosen.wordSpeech to spanish, task.wordSpeech to spanish), speech.spoken)
    }

    @Test
    fun `stage 3 names the meaning of another word typed, the grade stays wrong`() {
        onlyDue(3, Es.perro)
        val viewModel = viewModel()
        viewModel.start(5)

        viewModel.submit("el pero")

        val feedback = checkNotNull(viewModel.question.feedback)
        assertEquals(AnswerResult.WRONG, feedback.grade.result)
        assertEquals(listOf("aber"), feedback.others.map { it.meaning })
        assertEquals("el pero", progress.log.single().input)
        assertEquals(AnswerResult.WRONG, progress.log.single().result)
        assertEquals(2, progress.stored.getValue(Es.perro.id).stage)
    }

    @Test
    fun `a word of the feedback is read only after the answer`() {
        val viewModel = viewModel()
        viewModel.start(5)
        speech.spoken.clear()

        viewModel.readWord("pero")

        assertTrue(speech.spoken.isEmpty())
    }

    @Test
    fun `next shows the next exercise without feedback`() {
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.choose("das Haus")

        viewModel.next()

        assertNull(viewModel.question.feedback)
        assertEquals(Es.perro.id, viewModel.question.task.entry.id)
    }

    @Test
    fun `kenne ich schon is stored and the next exercise follows directly`() {
        val viewModel = viewModel()
        viewModel.start(5)

        viewModel.knownAlready()

        assertEquals(AnswerResult.KNOWN_ALREADY, progress.log.single().result)
        assertEquals(3, progress.stored.getValue(Es.casa.id).stage)
        assertNull(viewModel.question.feedback)
        // The next unknown word by rank takes its place (doc-8 S4.4).
        assertEquals(Es.coche.id, viewModel.question.task.entry.id)
    }

    @Test
    fun `stage 2 is only heard and played automatically`() {
        onlyDue(2, Es.casa)
        val viewModel = viewModel()

        viewModel.start(5)

        val task = viewModel.question.task as ExerciseTask.Choice
        assertEquals(2, task.stage)
        assertTrue(task.audioOnly)
        assertFalse(task.offersKnownAlready)
        assertEquals(listOf("la casa" to spanish), speech.spoken)
    }

    @Test
    fun `a heard stage-2 answer is logged as heard`() {
        onlyDue(2, Es.casa)
        val viewModel = viewModel()

        viewModel.start(5)
        viewModel.choose("das Haus")

        assertEquals(2 to ListeningMode.HEARD, progress.log.single().let { it.exerciseStage to it.listeningMode })
    }

    @Test
    fun `with the sound off stage 2 is shown like stage 1, graded as stage 2 and nothing is played`() {
        onlyDue(2, Es.casa)
        soundSetting.setSoundOff(true)
        val viewModel = viewModel()

        viewModel.start(5)

        val task = viewModel.question.task as ExerciseTask.Choice
        assertFalse(task.audioOnly)
        assertTrue(viewModel.question.soundOff)
        assertTrue(speech.spoken.isEmpty())
        viewModel.choose("das Haus")
        val logged = progress.log.single()
        assertEquals(2 to ListeningMode.SOUND_OFF, logged.exerciseStage to logged.listeningMode)
        assertEquals(3, progress.stored.getValue(Es.casa.id).stage)
    }

    @Test
    fun `with the sound off stage 1 is not played, but read aloud on request`() {
        soundSetting.setSoundOff(true)
        val viewModel = viewModel()

        viewModel.start(5)
        assertTrue(speech.spoken.isEmpty())
        assertTrue(viewModel.question.canReadAloud)
        viewModel.readAloud()

        assertEquals(listOf(viewModel.question.task.wordSpeech to spanish), speech.spoken)
        assertNull(progress.log.singleOrNull()?.listeningMode)
    }

    @Test
    fun `with the sound off the sentence of stage 4 is not read after the answer`() {
        onlyDue(4, Es.trabajar)
        soundSetting.setSoundOff(true)
        val viewModel = viewModel()
        viewModel.start(5)

        viewModel.submit("trabajar")

        assertEquals(
            AnswerResult.CORRECT,
            viewModel.question.feedback
                ?.grade
                ?.result,
        )
        assertTrue(speech.spoken.isEmpty())
        assertNull(progress.log.single().listeningMode)
    }

    @Test
    fun `switching the sound off during a listening exercise stops it and shows the word`() {
        onlyDue(2, Es.casa, Es.coche)
        val viewModel = viewModel()
        viewModel.start(5)
        assertTrue((viewModel.question.task as ExerciseTask.Choice).audioOnly)
        val stoppedBefore = speech.stopped

        viewModel.setSoundOff(true)

        val task = viewModel.question.task as ExerciseTask.Choice
        assertTrue(soundSetting.soundOff.value)
        assertTrue(viewModel.question.soundOff)
        assertFalse(task.audioOnly)
        assertEquals(ListeningMode.SOUND_OFF, task.listening)
        assertEquals(stoppedBefore + 1, speech.stopped)
        viewModel.choose(task.correctOption)
        assertEquals(ListeningMode.SOUND_OFF, progress.log.single().listeningMode)
    }

    @Test
    fun `switching the sound on again keeps the word shown and the next exercise is heard`() {
        onlyDue(2, Es.casa, Es.coche)
        soundSetting.setSoundOff(true)
        val viewModel = viewModel()
        viewModel.start(5)

        viewModel.setSoundOff(false)

        val first = viewModel.question.task as ExerciseTask.Choice
        assertFalse(viewModel.question.soundOff)
        assertEquals(ListeningMode.SOUND_OFF, first.listening)
        assertTrue(speech.spoken.isEmpty())
        viewModel.choose(first.correctOption)
        viewModel.next()
        val second = viewModel.question.task as ExerciseTask.Choice
        assertTrue(second.audioOnly)
        assertEquals(listOf(second.wordSpeech to spanish), speech.spoken)
        assertEquals(ListeningMode.SOUND_OFF, progress.log.single().listeningMode)
    }

    @Test
    fun `stage 2 without a voice is shown like stage 1 and graded as stage 2`() {
        onlyDue(2, Es.casa)
        speech.availability = SpeechAvailability.MISSING_DATA
        val viewModel = viewModel()

        viewModel.start(5)
        viewModel.choose("das Haus")

        val task = viewModel.question.task as ExerciseTask.Choice
        assertFalse(task.audioOnly)
        assertFalse(viewModel.question.canReadAloud)
        assertEquals(SpeechAvailability.MISSING_DATA, viewModel.question.speech)
        assertEquals(2, progress.log.single().exerciseStage)
        assertEquals(ListeningMode.NO_VOICE, progress.log.single().listeningMode)
    }

    @Test
    fun `stage 2 is shown if the voice fails while the session runs`() {
        onlyDue(2, Es.casa)
        speech.speakResult = SpeechAvailability.UNAVAILABLE
        val viewModel = viewModel()

        viewModel.start(5)

        assertEquals(SpeechAvailability.UNAVAILABLE, viewModel.question.speech)
        assertFalse((viewModel.question.task as ExerciseTask.Choice).audioOnly)
    }

    @Test
    fun `stage 3 grades the typed word and reads it aloud only after the answer`() {
        onlyDue(3, Es.coche)
        val viewModel = viewModel()
        viewModel.start(5)
        assertTrue(viewModel.question.task is ExerciseTask.Recall)
        assertFalse(viewModel.question.canReadAloud)

        viewModel.submit("el auto")

        assertEquals(
            AnswerResult.OTHER_MATCHING_WORD,
            viewModel.question.feedback
                ?.grade
                ?.result,
        )
        assertEquals("el auto", progress.log.single().input)
        viewModel.readAloud()
        assertEquals(listOf("el coche" to spanish), speech.spoken)
    }

    @Test
    fun `stage 4 reads the sentence aloud only after the answer`() {
        onlyDue(4, Es.trabajar)
        val viewModel = viewModel()
        viewModel.start(5)
        val task = viewModel.question.task as ExerciseTask.Gap
        assertTrue(speech.spoken.isEmpty())
        viewModel.readAloud()
        assertTrue(speech.spoken.isEmpty())

        viewModel.submit("trabjar")

        assertEquals(
            AnswerResult.NEAR_MISS,
            viewModel.question.feedback
                ?.grade
                ?.result,
        )
        assertEquals(task.sentenceIndex, progress.log.single().sentenceIndex)
        assertEquals(listOf("Hoy no quiero trabajar." to spanish), speech.spoken)
    }

    @Test
    fun `stage 4 without a visible sentence asks the word and logs the answer as stage 4`() {
        // doc-11 G11.2, G11.4: after the update no unit is unlocked, so no sentence is visible.
        val trabajar = withUnits(Es.trabajar, setOf(BASE_UNIT.id))
        onlyDue(4, trabajar)
        val viewModel = viewModel(entries = Es.all - Es.trabajar + trabajar, units = listOf(BASE_UNIT))
        viewModel.start(5)
        val task = viewModel.question.task as ExerciseTask.Recall
        assertEquals(4, task.stage)
        assertTrue(task.replacesGap)

        viewModel.submit("trabajar")

        val answer = progress.log.single()
        assertEquals(AnswerResult.CORRECT, answer.result)
        assertEquals(4, answer.exerciseStage)
        assertNull(answer.sentenceIndex)
        assertEquals(4, progress.stored.getValue(trabajar.id).stage)
    }

    @Test
    fun `stage 4 shows the sentence once its units are unlocked`() {
        val trabajar = withUnits(Es.trabajar, setOf(BASE_UNIT.id))
        onlyDue(4, trabajar)
        unitProgress.stored[BASE_UNIT.id] =
            UnitProgress(BASE_UNIT.id, 1, LearningStatus.IN_TRAINING, FsrsCard.new(NOW), unlockedAt = NOW)
        val viewModel = viewModel(entries = Es.all - Es.trabajar + trabajar, units = listOf(BASE_UNIT))
        viewModel.start(5)

        assertTrue(viewModel.question.task is ExerciseTask.Gap)
    }

    @Test
    fun `another form of the word in the gap is a near miss`() {
        // doc-11 G14.4: the form table of the entry comes from the lexicon.
        onlyDue(4, Es.trabajar)
        val forms = listOf(FormCell("inf", "trabajar", emptySet()), FormCell("pres.1sg", "trabajo", emptySet()))
        val viewModel = viewModel(forms = mapOf(Es.trabajar.id to forms))
        viewModel.start(5)

        viewModel.submit("trabajo")

        val grade = checkNotNull(viewModel.question.feedback).grade
        assertEquals(AnswerResult.NEAR_MISS, grade.result)
        assertEquals(setOf(AnswerCategory.OTHER_FORM_OF_WORD), grade.categories)
    }

    @Test
    fun `a word blocked before its answer is dropped unrated and the next unknown word takes its place`() {
        val viewModel = viewModel()
        viewModel.start(5)
        assertEquals(listOf(7, 30, 90), viewModel.pauseDurationsDays)

        viewModel.blockWord()

        assertEquals(HoldKind.BLOCKED, holds.stored.getValue(Es.casa.id).kind)
        assertEquals(emptyList<Any>(), progress.log)
        assertNull(progress.stored[Es.casa.id])
        assertNull(viewModel.question.feedback)
        assertEquals(Es.coche.id, viewModel.question.task.entry.id)

        viewModel.end()
        viewModel.close()
        viewModel.start(5)
        // The next session starts with the next word by rank instead of the blocked one.
        assertEquals(Es.perro.id, viewModel.question.task.entry.id)
    }

    @Test
    fun `a word paused after its answer keeps the answer, gets no repetition and returns after the pause`() {
        onlyDue(3, Es.casa, Es.perro)
        val viewModel = viewModel()
        viewModel.start(5)
        val first = viewModel.question.task.entry.id
        viewModel.submit("falsch")
        val stored = progress.stored.getValue(first)

        viewModel.pauseWord(7)

        assertEquals(1, progress.log.size)
        assertEquals(stored, progress.stored.getValue(first))
        val other = viewModel.question.task.entry.id
        assertTrue(other != first)
        viewModel.submit(if (other == Es.casa.id) "la casa" else "el perro")
        viewModel.next()
        // Without the repetition after "falsch" nothing is left (doc-8 S2.3).
        assertTrue((viewModel.state.value as TrainingUiState.Finished).finishedForToday)

        viewModel.close()
        clock.advance(Duration.ofDays(8))
        viewModel.start(5)
        assertEquals(first, viewModel.question.task.entry.id)
    }

    @Test
    fun `nothing left to practise ends the session with fertig fuer heute`() {
        onlyDue(3, Es.casa)
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.submit("la casa")

        viewModel.next()

        val finished = viewModel.state.value as TrainingUiState.Finished
        assertTrue(finished.finishedForToday)
        assertEquals(SessionEndReason.COMPLETED, finished.reason)
        assertEquals(1, finished.answered)
        assertEquals(SessionEndReason.COMPLETED, sessions.stored.single().endReason)
    }

    @Test
    fun `no new exercise starts once the time is up, the current one is answered first`() {
        val viewModel = viewModel()
        viewModel.start(5)
        clock.advance(Duration.ofMinutes(6))

        viewModel.choose("das Haus")
        assertNotNull(viewModel.question.feedback)
        viewModel.next()

        val finished = viewModel.state.value as TrainingUiState.Finished
        assertFalse(finished.finishedForToday)
        assertEquals(SessionEndReason.COMPLETED, finished.reason)
        assertEquals(360_000L, sessions.stored.single().activeMillis)
    }

    @Test
    fun `the end of a session starts the background generation of gap sentences`() {
        val viewModel = viewModel()
        viewModel.start(5)
        assertEquals(emptyList<Pair<String, AiRequestOccasion>>(), occasions)

        viewModel.end()

        assertEquals(listOf("es-ES" to AiRequestOccasion.SESSION_END), occasions)
    }

    @Test
    fun `the learner can end the session, the open exercise is dropped`() {
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.choose("das Haus")
        viewModel.next()

        viewModel.end()

        val finished = viewModel.state.value as TrainingUiState.Finished
        assertEquals(SessionEndReason.ENDED_BY_LEARNER, finished.reason)
        assertEquals(1, finished.answered)
        assertEquals(1, progress.log.size)
        assertNotNull(sessions.stored.single().endedAt)

        viewModel.close()
        assertEquals(TrainingUiState.Idle, viewModel.state.value)
    }

    @Test
    fun `time in the background does not count`() {
        val viewModel = viewModel()
        viewModel.start(5)
        clock.advance(Duration.ofMinutes(1))
        viewModel.onBackground()
        clock.advance(Duration.ofMinutes(9))
        viewModel.onForeground()
        clock.advance(Duration.ofMinutes(1))

        viewModel.end()

        assertEquals(120_000L, sessions.stored.single().activeMillis)
        assertTrue(speech.stopped > 0)
    }

    @Test
    fun `a long time in the background ends the session`() {
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.choose("das Haus")
        viewModel.onBackground()
        clock.advance(Duration.ofMinutes(11))

        viewModel.onForeground()

        val finished = viewModel.state.value as TrainingUiState.Finished
        assertEquals(SessionEndReason.BACKGROUND_TIMEOUT, finished.reason)
        assertEquals(SessionEndReason.BACKGROUND_TIMEOUT, sessions.stored.single().endReason)
    }

    @Test
    fun `ended early without an answer goes straight back to the start`() {
        val viewModel = viewModel()
        viewModel.start(5)

        viewModel.end()

        assertEquals(TrainingUiState.Idle, viewModel.state.value)
        assertEquals(SessionEndReason.ENDED_BY_LEARNER, sessions.stored.single().endReason)
    }

    @Test
    fun `a long time in the background without an answer goes straight back to the start`() {
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.onBackground()
        clock.advance(Duration.ofMinutes(11))

        viewModel.onForeground()

        assertEquals(TrainingUiState.Idle, viewModel.state.value)
        assertEquals(SessionEndReason.BACKGROUND_TIMEOUT, sessions.stored.single().endReason)
    }

    @Test
    fun `the summary names the new words and the words answered wrong with their meaning`() {
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.choose("das Haus")
        viewModel.next()
        val task = viewModel.question.task as ExerciseTask.Choice
        viewModel.choose(task.options.first { it != task.correctOption })
        clock.advance(Duration.ofMinutes(6))

        viewModel.next()

        val summary = (viewModel.state.value as TrainingUiState.Finished).summary
        val casa = SummaryWord(Es.casa.id, "la casa", "das Haus")
        val perro = SummaryWord(Es.perro.id, "el perro", "der Hund")
        assertEquals(2, summary.answers)
        assertEquals(2, summary.practisedWords)
        assertEquals(listOf(casa, perro), summary.newWords)
        assertEquals(listOf(perro), summary.needPractice)
        assertEquals(emptyList<SummaryWord>(), summary.knownAlready)
    }

    @Test
    fun `the summary lists words marked kenne ich schon apart`() {
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.knownAlready()

        viewModel.end()

        val summary = (viewModel.state.value as TrainingUiState.Finished).summary
        assertEquals(listOf(SummaryWord(Es.casa.id, "la casa", "das Haus")), summary.knownAlready)
        assertEquals(emptyList<SummaryWord>(), summary.newWords)
    }

    @Test
    fun `the summary names a due word that sits after the session`() {
        // Without example sentences stage 3 is the final stage of the word.
        onlyDue(3, Es.casa)
        progress.stored[Es.casa.id] =
            progress.stored.getValue(Es.casa.id).let { it.copy(card = it.card.copy(stability = 30.0)) }
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.submit("la casa")

        viewModel.next()

        val summary = (viewModel.state.value as TrainingUiState.Finished).summary
        assertEquals(LearningStatus.MASTERED, progress.stored.getValue(Es.casa.id).status)
        assertEquals(listOf(Es.casa.id), summary.nowMastered.map { it.entryId })
        assertEquals(emptyList<SummaryWord>(), summary.newWords)
    }

    @Test
    fun `a voice installed in the background can read aloud at once`() {
        onlyDue(3, Es.coche)
        speech.availability = SpeechAvailability.MISSING_DATA
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.submit("el coche")
        assertFalse(viewModel.question.canReadAloud)

        viewModel.onBackground()
        speech.availability = SpeechAvailability.AVAILABLE
        viewModel.onForeground()

        assertEquals(SpeechAvailability.AVAILABLE, viewModel.question.speech)
        assertTrue(viewModel.question.canReadAloud)
        viewModel.readAloud()
        assertEquals(listOf("el coche" to spanish), speech.spoken)
    }

    @Test
    fun `the next exercise uses a voice installed in the background`() {
        onlyDue(2, Es.casa, Es.coche)
        speech.availability = SpeechAvailability.MISSING_DATA
        val viewModel = viewModel()
        viewModel.start(5)
        assertFalse((viewModel.question.task as ExerciseTask.Choice).audioOnly)

        viewModel.onBackground()
        speech.availability = SpeechAvailability.AVAILABLE
        viewModel.onForeground()
        val first = viewModel.question.task as ExerciseTask.Choice
        viewModel.choose(first.options.first())
        viewModel.next()

        val second = viewModel.question.task as ExerciseTask.Choice
        assertTrue(second.audioOnly)
    }

    @Test
    fun `a voice removed in the background shows the hint and stage 2 like stage 1`() {
        onlyDue(2, Es.casa)
        val viewModel = viewModel()
        viewModel.start(5)
        assertTrue((viewModel.question.task as ExerciseTask.Choice).audioOnly)

        viewModel.onBackground()
        speech.availability = SpeechAvailability.MISSING_DATA
        viewModel.onForeground()

        assertEquals(SpeechAvailability.MISSING_DATA, viewModel.question.speech)
        assertFalse((viewModel.question.task as ExerciseTask.Choice).audioOnly)
        assertFalse(viewModel.question.canReadAloud)
    }

    @Test
    fun `an error while speaking shows the hint and the heard word like stage 1`() {
        onlyDue(2, Es.casa)
        val viewModel = viewModel()
        viewModel.start(5)
        assertTrue((viewModel.question.task as ExerciseTask.Choice).audioOnly)

        speech.failWhileSpeaking(SpeechError.NEEDS_NETWORK)
        viewModel.choose("das Haus")

        assertEquals(SpeechError.NEEDS_NETWORK, viewModel.question.speechError)
        assertFalse((viewModel.question.task as ExerciseTask.Choice).audioOnly)
        assertEquals(2, progress.log.single().exerciseStage)
        assertEquals(ListeningMode.NO_VOICE, progress.log.single().listeningMode)
    }

    @Test
    fun `after an error while speaking the next exercises are not only heard, reading aloud stays possible`() {
        onlyDue(2, Es.casa, Es.coche)
        val viewModel = viewModel()
        viewModel.start(5)
        speech.failWhileSpeaking(SpeechError.FAILED)
        val first = viewModel.question.task as ExerciseTask.Choice

        viewModel.choose(first.options.first())
        viewModel.next()

        val second = viewModel.question.task as ExerciseTask.Choice
        assertFalse(second.audioOnly)
        assertEquals(ListeningMode.NO_VOICE, second.listening)
        assertEquals(SpeechError.FAILED, viewModel.question.speechError)
        assertTrue(viewModel.question.canReadAloud)
        speech.spoken.clear()
        viewModel.readAloud()
        assertEquals(listOf(second.wordSpeech to spanish), speech.spoken)
    }

    @Test
    fun `an error while speaking is forgotten once the voice is checked again`() {
        onlyDue(2, Es.casa, Es.coche)
        val viewModel = viewModel()
        viewModel.start(5)
        speech.failWhileSpeaking(SpeechError.NOT_INSTALLED_YET)

        viewModel.onBackground()
        viewModel.onForeground()
        assertNull(viewModel.question.speechError)
        val first = viewModel.question.task as ExerciseTask.Choice
        viewModel.choose(first.options.first())
        viewModel.next()

        assertTrue((viewModel.question.task as ExerciseTask.Choice).audioOnly)
    }

    @Test
    fun `an error while speaking after the session changes nothing`() {
        onlyDue(1, Es.casa)
        val viewModel = viewModel()
        viewModel.start(5)
        viewModel.end()
        val ended = viewModel.state.value

        speech.failWhileSpeaking(SpeechError.FAILED)

        assertEquals(ended, viewModel.state.value)
    }

    @Test
    fun `foreground and background without a session change nothing`() {
        val viewModel = viewModel()

        viewModel.onBackground()
        viewModel.onForeground()

        assertEquals(TrainingUiState.Idle, viewModel.state.value)
    }

    /** [entry] with every example sentence presupposing [units] (doc-11 G11.1). */
    private fun withUnits(
        entry: LexiconEntry,
        units: Set<String>,
    ) = entry.copy(examples = entry.examples.map { it.copy(units = units) })

    private class MutableClock(
        private var now: Instant,
        private val zone: ZoneId = ZoneId.of("Europe/Berlin"),
    ) : Clock() {
        fun advance(duration: Duration) {
            now = now.plus(duration)
        }

        override fun getZone(): ZoneId = zone

        override fun withZone(zone: ZoneId): Clock = MutableClock(now, zone)

        override fun instant(): Instant = now
    }

    private companion object {
        val BASE_UNIT = GrammarUnit("es.satz.aussage", "es", "Aussagesatz", UnitType.SYNTAX, UnitLadder.SYNTAX, "A1", 1)
    }
}
