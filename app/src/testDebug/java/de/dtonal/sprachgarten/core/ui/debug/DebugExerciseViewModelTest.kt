package de.dtonal.sprachgarten.core.ui.debug

import de.dtonal.sprachgarten.core.learner.AnswerGrader
import de.dtonal.sprachgarten.core.learner.AnswerRecorder
import de.dtonal.sprachgarten.core.learner.DistractorPicker
import de.dtonal.sprachgarten.core.learner.Es
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.session.ExerciseBuilder
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.ui.FakeSpeechOutput
import de.dtonal.sprachgarten.core.ui.training.TrainingUiState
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class DebugExerciseViewModelTest {
    private val rules = LadderRules.DEFAULT
    private val exerciseRules = ExerciseRules(rules)
    private val speech = FakeSpeechOutput()

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel() =
        DebugExerciseViewModel(
            exercises =
                DebugExercises(
                    rules,
                    exerciseRules,
                    ExerciseBuilder(rules, exerciseRules, DistractorPicker(rules), AnswerGrader(rules)),
                ),
            lexicon = FakeLexicon(Es.all),
            speech = speech,
            languageModules = LanguageModules(setOf(SpanishLanguageModule)),
        )

    private val DebugExerciseViewModel.question: TrainingUiState.Question
        get() = training.value as TrainingUiState.Question

    @Test
    fun `the picker lists the candidates of the selected stage`() {
        val viewModel = viewModel()
        assertFalse(viewModel.picker.value.loading)
        assertEquals(Es.all.size, viewModel.picker.value.candidateCount)

        viewModel.selectStage(4)
        assertEquals(listOf(Es.trabajar, Es.hablar, Es.tenerGanas), viewModel.picker.value.matches)

        viewModel.updateQuery("habl")
        assertEquals(listOf(Es.hablar), viewModel.picker.value.matches)
    }

    @Test
    fun `starts stage 4 directly with the chosen entry`() {
        val viewModel = viewModel()

        viewModel.startWith(4, DebugFeedback.REAL, "hablar")

        val task = viewModel.question.task as ExerciseTask.Gap
        assertEquals(Es.hablar.id, task.entry.id)
        assertEquals(4, task.stage)
    }

    @Test
    fun `an entry without a usable sentence is not found on stage 4`() {
        val viewModel = viewModel()

        viewModel.startWith(4, DebugFeedback.REAL, "casa")

        assertEquals(TrainingUiState.Idle, viewModel.training.value)
        assertTrue(viewModel.picker.value.notFound)
    }

    @Test
    fun `forced feedback is shown for any answer, next picks again and end returns to the picker`() {
        val viewModel = viewModel()
        viewModel.startWith(3, DebugFeedback.NEAR_MISS, "casa")

        viewModel.submit("whatever")
        assertEquals(
            AnswerResult.NEAR_MISS,
            viewModel.question.feedback
                ?.grade
                ?.result,
        )

        viewModel.next()
        assertEquals(null, viewModel.question.feedback)
        assertEquals(Es.casa.id, viewModel.question.task.entry.id)

        viewModel.end()
        assertEquals(TrainingUiState.Idle, viewModel.training.value)
    }

    @Test
    fun `stage 2 is heard first`() {
        val viewModel = viewModel()

        viewModel.startWith(2, DebugFeedback.REAL, "perro")

        assertTrue((viewModel.question.task as ExerciseTask.Choice).audioOnly)
        assertEquals("el perro", speech.spoken.single().first)
    }

    @Test
    fun `the debug mode cannot write the learner database`() {
        // Answers in the debug mode must not change learning progress or the answer log (SG-44).
        val forbidden = "de.dtonal.sprachgarten.core.data.learner"
        val parameters = DebugExerciseViewModel::class.java.constructors.flatMap { it.parameterTypes.toList() }

        assertTrue(parameters.isNotEmpty())
        assertTrue(parameters.none { it.name.startsWith(forbidden) || it == AnswerRecorder::class.java })
    }
}
