package de.dtonal.sprachgarten.core.ui.training

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.app.TrainingEffects
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.model.AnswerCategory
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.SessionEndReason
import de.dtonal.sprachgarten.core.session.Exercise
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.core.session.SessionSummary
import de.dtonal.sprachgarten.core.ui.start.EffectSwitch
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.Locale

class GardenFeedbackTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun feedbackAndPetalsMove() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SprachgartenTheme {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 48.dp)) {
                    GardenFeedback(Feedback("", Grade(AnswerResult.CORRECT)), true) { Text("Richtig") }
                    val near = Grade(AnswerResult.NEAR_MISS, setOf(AnswerCategory.TYPO))
                    GardenFeedback(Feedback("", near), true) { Text("Fast richtig") }
                    GardenFeedback(Feedback("", Grade.WRONG), true) { Text("Falsch") }
                    GardenFeedback(Feedback("", Grade(AnswerResult.CORRECT), bloom = true), true) { Text("Blüte") }
                    FallingPetals()
                }
            }
        }
        compose.mainClock.advanceTimeBy(80)
        val first = frame("01-start")
        compose.mainClock.advanceTimeBy(250)
        assertFalse(first.sameAs(frame("02-growth")))
        compose.mainClock.advanceTimeBy(520)
        val bloom = frame("03-bloom")
        compose.mainClock.advanceTimeBy(1200)
        assertFalse(bloom.sameAs(frame("04-end")))
    }

    @Test
    fun switchesAreIndependent() {
        var settings by mutableStateOf(TrainingEffects())
        compose.setContent {
            SprachgartenTheme {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 48.dp)) {
                    EffectSwitch("Klänge", settings.sounds) { settings = settings.copy(sounds = it) }
                    EffectSwitch("Animationen", settings.animations) { settings = settings.copy(animations = it) }
                }
            }
        }
        val sounds = compose.onNodeWithText("Klänge")
        val animations = compose.onNodeWithText("Animationen")
        sounds.performClick().assertIsOff()
        animations.assertIsOn().performClick().assertIsOff()
        sounds.performClick().assertIsOn()
        animations.assertIsOff()
        frame("05-switches")
    }

    @Test
    fun canAdvanceDuringBloom() {
        val entry =
            LexiconEntry(
                id = "es-000001",
                kind = EntryKind.WORD,
                lemma = "hablar",
                partOfSpeech = PartOfSpeech.VERB,
                rank = 1,
                meanings = listOf("sprechen"),
                examples =
                    listOf(
                        ExampleSentence("[[Hablo]].", "Ich spreche."),
                    ),
            )

        val question =
            TrainingUiState.Question(
                task =
                    ExerciseTask.Choice(
                        exercise = Exercise(entry.id, ExerciseOccasion.NEW_WORD, 1),
                        entry = entry,
                        stage = 1,
                        finalStage = 4,
                        word = "hablar",
                        wordSpeech = "hablar",
                        options = listOf("essen", "sprechen", "gehen", "schlafen"),
                        listening = null,
                        offersKnownAlready = true,
                    ),
                locale = Locale.forLanguageTag("es-ES"),
                specialCharacters = listOf("ñ", "á"),
                feedback = Feedback("sprechen", Grade(AnswerResult.CORRECT), bloom = true),
                speech = SpeechAvailability.AVAILABLE,
            )
        val finished =
            TrainingUiState.Finished(
                reason = SessionEndReason.COMPLETED,
                finishedForToday = false,
                summary = SessionSummary(5, 1, emptyList(), emptyList(), emptyList(), emptyList()),
            )
        var state by mutableStateOf<TrainingUiState>(question)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SprachgartenTheme {
                TrainingScreen(state, TrainingActions({}, {}, {}, { state = finished }, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(480)
        val next = compose.onNodeWithText("Weiter")
        next.performScrollTo()
        compose.mainClock.advanceTimeBy(64)
        frame("06-training")
        next.performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithText("Sitzung beendet").assertExists()
        frame("07-finished")
    }

    private fun frame(name: String): Bitmap {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val screen = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        val bounds = compose.onRoot().fetchSemanticsNode().boundsInWindow
        val bitmap =
            Bitmap.createBitmap(
                screen,
                bounds.left.toInt(),
                bounds.top.toInt(),
                bounds.width.toInt(),
                bounds.height.toInt(),
            )
        if (InstrumentationRegistry.getArguments().getString("screenshots") != "true") return bitmap
        val context = instrumentation.targetContext
        File(context.cacheDir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bitmap
    }
}
