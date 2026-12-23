package de.dtonal.sprachgarten.core.ui.training

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import de.dtonal.sprachgarten.core.learner.FormTask
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.UnitAnswerGrader
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.model.UnitType
import de.dtonal.sprachgarten.core.session.SentencePuzzle
import de.dtonal.sprachgarten.core.session.UnitExercise
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class SentencePuzzleTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun partialAnswerShowsOriginalSentenceAndAllTilesCanBeSelected() {
        val unit = GrammarUnit("u", "es", "Fragen", UnitType.SYNTAX, UnitLadder.SYNTAX, "A1", 1)
        val sentence = UnitSentence("¿Vas hoy a casa de Ana?", "Gehst du heute zu Ana?", setOf(unit.id))
        val order = listOf("vas", "hoy", "a", "casa", "de", "Ana")
        val puzzle = SentencePuzzle(listOf("Ana", "hoy", "vas", "a", "de", "casa", "no"), listOf(order))
        val item = UnitExercise(3, FormTask(sentence.plainText), sentence = sentence, puzzle = puzzle)
        val feedback = mutableStateOf<Feedback?>(null)
        val submit = { input: String ->
            val grade = UnitAnswerGrader(LadderRules.DEFAULT).gradePuzzle(puzzle.orders, input.split(' '))
            feedback.value = Feedback(input, grade)
        }
        compose.setContent {
            SprachgartenTheme {
                GrammarScreen(
                    TrainingUiState.Grammar(
                        unit,
                        UnitCard(unit.id, "Regel"),
                        Locale.forLanguageTag("es-ES"),
                        emptyList(),
                        item,
                        0,
                        feedback = feedback.value,
                    ),
                    TrainingActions({}, {}, submit, {}, {}, {}, {}),
                )
            }
        }
        val check = compose.onNodeWithText("Prüfen")
        check.assertIsNotEnabled()
        compose.onNodeWithText("Dein Satz · Zum Entfernen antippen").assertExists()
        order.forEach {
            compose.onNodeWithText(it).performClick()
            check.assertIsEnabled()
        }
        compose.onNodeWithText("no").assertIsEnabled().performClick()
        (order.drop(3) + "no").forEach {
            compose.onNode(hasText(it) and isEnabled()).performClick()
        }
        check.performClick()
        compose.onNodeWithText("Falsch").assertExists()
        compose.onNodeWithText("vas hoy a").assertExists()
        compose.onNodeWithText("Lösung: ¿Vas hoy a casa de Ana?").assertExists()
    }
}
