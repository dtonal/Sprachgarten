package de.dtonal.sprachgarten.core.ui.training

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.Grade
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.ExerciseOccasion
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.session.Exercise
import de.dtonal.sprachgarten.core.session.ExerciseTask
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class SentenceReportTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun fakeSentenceCanBeReportedWithReason() {
        val input =
            """
            {"targets":[{"kind":"entry","id":"w","lemma":"casa","existingSentences":["La [[casa]] es pequeña."]}],
             "knownWords":["Sol"],"unlockedUnits":[{"id":"u"}]}
            """.trimIndent()
        val fake =
            JSONObject(checkNotNull(FakeAiClient.echoGapSentences(input)))
                .getJSONArray("items")
                .getJSONObject(0)
                .getJSONArray("sentences")
                .getJSONObject(0)
        val example = ExampleSentence(fake.getString("text"), fake.getString("translation"))
        val word = LexiconEntry("w", EntryKind.WORD, "casa", null, 1, meanings = listOf("Haus"))
        val task = ExerciseTask.Gap(Exercise("w", ExerciseOccasion.DUE), word, 4, 4, "casa", "casa", 0, example, null)
        var reported: AiReportReason? = null
        compose.setContent {
            SprachgartenTheme {
                TrainingScreen(
                    TrainingUiState.Question(
                        task,
                        Locale.forLanguageTag("es-ES"),
                        emptyList(),
                        Feedback("caso", Grade.WRONG, ai = true),
                    ),
                    TrainingActions({}, {}, {}, {}, {}, {}, {}, onReport = { reported = it }),
                )
            }
        }
        compose.onNodeWithText("Satz von der KI").assertExists()
        compose.onNodeWithText("Satz melden").performScrollTo().performClick()
        compose.onNodeWithText("Lösung falsch").performClick()
        compose.onNodeWithText("Melden").performClick()
        compose.runOnIdle { assertEquals(AiReportReason.SOLUTION_WRONG, reported) }
    }
}
