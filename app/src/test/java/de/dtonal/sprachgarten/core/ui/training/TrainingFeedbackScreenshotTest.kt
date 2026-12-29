package de.dtonal.sprachgarten.core.ui.training

import androidx.compose.ui.test.junit4.createComposeRule
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.app.TrainingEffects
import de.dtonal.sprachgarten.core.learner.FormTask
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.core.session.Exercise
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.session.FormContrast
import de.dtonal.sprachgarten.core.session.FormLabel
import de.dtonal.sprachgarten.core.session.OtherWord
import de.dtonal.sprachgarten.core.session.UnitExercise
import de.dtonal.sprachgarten.core.ui.Appearance
import de.dtonal.sprachgarten.core.ui.Screenshots
import de.dtonal.sprachgarten.core.ui.Screenshots.captureScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/**
 * The feedback to a wrong answer that sets the confused word against the sought one (SG-126,
 * doc-17 D3): a chosen distractor in stage 1, another word typed in stage 3 and a wrong form choice
 * of a grammar unit.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = Screenshots.DEVICE)
class TrainingFeedbackScreenshotTest(
    private val appearance: Appearance,
) {
    @get:Rule
    val compose = createComposeRule()

    private val spanish = Locale.forLanguageTag("es-ES")
    private val perro =
        LexiconEntry(
            id = "es-000002",
            kind = EntryKind.WORD,
            lemma = "perro",
            partOfSpeech = PartOfSpeech.NOUN,
            rank = 2,
            meanings = listOf("der Hund"),
            genders = listOf(Gender.MASCULINE),
        )
    private val pero = OtherWord("es-000003", "pero", "pero", "aber")
    private val exercise = Exercise(perro.id, ExerciseOccasion.DUE)

    @Test
    fun choiceNamesTheChosenWord() =
        capture(
            "choice_other_word",
            TrainingUiState.Question(
                task =
                    ExerciseTask.Choice(
                        exercise = exercise,
                        entry = perro,
                        stage = 1,
                        finalStage = 4,
                        word = "el perro",
                        wordSpeech = "el perro",
                        options = listOf("aber", "der Hund", "das Haus", "groß"),
                        listening = null,
                        offersKnownAlready = false,
                        distractors = listOf(pero),
                    ),
                locale = spanish,
                specialCharacters = emptyList(),
                feedback = Feedback("aber", Grade.WRONG, others = listOf(pero)),
                speech = SpeechAvailability.AVAILABLE,
            ),
        )

    @Test
    fun recallNamesTheTypedWord() =
        capture(
            "recall_other_word",
            TrainingUiState.Question(
                task =
                    ExerciseTask.Recall(
                        exercise = exercise,
                        entry = perro,
                        stage = 3,
                        finalStage = 4,
                        word = "el perro",
                        wordSpeech = "el perro",
                        meaning = "der Hund",
                        hint = null,
                        withArticle = true,
                    ),
                locale = spanish,
                specialCharacters = listOf("ñ", "á"),
                feedback = Feedback("el pero", Grade.WRONG, others = listOf(pero)),
                speech = SpeechAvailability.AVAILABLE,
            ),
        )

    @Test
    fun formChoiceNamesBothCells() {
        val hablar =
            LexiconEntry("es-000010", EntryKind.WORD, "hablar", PartOfSpeech.VERB, 10, meanings = listOf("sprechen"))
        val unit =
            GrammarUnit("es.verb.indefinido", "es", "Indefinido", UnitType.FORM, UnitLadder.FORM, "A2", 30)
        val form = FormTask("habló", expectedCell = "indef.3sg", entry = hablar)
        capture(
            "form_choice_cells",
            TrainingUiState.Grammar(
                unit = unit,
                card = UnitCard(unit.id, "Rule"),
                locale = spanish,
                specialCharacters = emptyList(),
                item = UnitExercise(2, form, options = listOf("habló", "hablo", "hablé", "hablaba")),
                checkSize = 0,
                feedback =
                    Feedback(
                        "hablo",
                        Grade(AnswerResult.WRONG, setOf(AnswerCategory.FORM_CONFUSION), "pres.1sg"),
                        forms =
                            FormContrast(
                                FormLabel("hablo", "hablar", "yo · Präsens"),
                                FormLabel("habló", "hablar", "él / ella / usted · Indefinido"),
                            ),
                    ),
                cell = "él / ella / usted · Indefinido",
            ),
        )
    }

    @Test
    fun formChoiceInASentenceKeepsTheSentence() {
        val hablar =
            LexiconEntry("es-000010", EntryKind.WORD, "hablar", PartOfSpeech.VERB, 10, meanings = listOf("sprechen"))
        val unit =
            GrammarUnit("es.verb.indefinido", "es", "Indefinido", UnitType.FORM, UnitLadder.FORM, "A2", 30)
        val form = FormTask("habló", expectedCell = "indef.3sg", entry = hablar)
        capture(
            "form_choice_sentence",
            TrainingUiState.Grammar(
                unit = unit,
                card = UnitCard(unit.id, "Rule"),
                locale = spanish,
                specialCharacters = emptyList(),
                item =
                    UnitExercise(
                        3,
                        form,
                        options = listOf("habló", "hablo", "hablé", "hablaba"),
                        sentence =
                            UnitSentence(
                                "Ayer Ana [[habló]] con su madre.",
                                "Gestern sprach Ana mit ihrer Mutter.",
                                setOf(unit.id),
                            ),
                    ),
                checkSize = 0,
                feedback =
                    Feedback(
                        "hablo",
                        Grade(AnswerResult.WRONG, setOf(AnswerCategory.FORM_CONFUSION), "pres.1sg"),
                        forms =
                            FormContrast(
                                FormLabel("hablo", "hablar", "yo · Präsens"),
                                FormLabel("habló", "hablar", "él / ella / usted · Indefinido"),
                            ),
                    ),
            ),
        )
    }

    private fun capture(
        state: String,
        uiState: TrainingUiState,
    ) = compose.captureScreen("training_feedback", state, appearance) {
        TrainingScreen(
            state = uiState,
            actions = TrainingActions({}, {}, {}, {}, {}, {}, {}, onSetSoundOff = {}),
            effects = TrainingEffects(animations = false, sounds = false),
        )
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun appearances() = Appearance.entries.map { arrayOf(it) }
    }
}
