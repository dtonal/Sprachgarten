package de.dtonal.sprachgarten.core.ui.words

import android.graphics.Bitmap
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionResult
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionSource
import de.dtonal.sprachgarten.core.learner.WordSuggestionChecker
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

/**
 * The quick mode in the form with the answers of the fake (SG-105): a choice for different readings,
 * the open fields of an incomplete answer. With the instrumentation argument `screenshots=true` the
 * test stores screenshots in the external files folder of the app.
 */
class QuickModeUiTest {
    @get:Rule val compose = createComposeRule()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private val source =
        object : WordSuggestionSource {
            override val keyState = ApiKeyState.SET
            override val provider = AiProvider.FAKE
            private val checker = WordSuggestionChecker(null, emptyList())

            override suspend fun suggest(query: WordSuggestionQuery): WordSuggestionResult {
                val field = if (query.fromGerman) "german" else "lemma"
                val json = FakeAiClient.echoWordSuggestion("""{"language":"es-ES","$field":"${query.lemma}"}""")!!
                val check = checker.check(query, json) ?: return WordSuggestionResult.Failed(AiError.INVALID_RESPONSE)
                return WordSuggestionResult.Suggested(check.items, check.common, check.senses, check.readings)
            }
        }

    private fun node(id: Int) = compose.onNodeWithText(context.getString(id))

    private fun screenshot(name: String) {
        if (InstrumentationRegistry.getArguments().getString("screenshots") != "true") return
        compose.waitForIdle()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        File(context.getExternalFilesDir(null), "$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test
    fun differentReadingsWaitForAChoiceAndIncompleteAnswersNameTheOpenFields() {
        val scope = MainScope()
        val saved = mutableListOf<WordDraft>()
        lateinit var assist: WordAssist
        assist =
            WordAssist(scope, source, quickEnabled = { true }) {
                saved += it
                assist.saved("personal:es:test", it)
            }
        val actions =
            WordEditorActions(
                onQuick = assist::setQuick,
                dailyLimit = 100,
                onSubmit = assist::submit,
                onNext = { assist.start("") },
                onDraft = assist::update,
                onSave = {},
                onRevoke = assist::revoke,
                onAsk = assist::ask,
                onChoose = assist::choose,
                onDismiss = assist::dismiss,
                onSend = assist::send,
                onCancel = assist::cancel,
                onAccept = assist::accept,
                onClose = assist::close,
                onChooseSense = assist::chooseSense,
                onSkipSenses = assist::skipSenses,
            )
        compose.setContent {
            SprachgartenTheme { WordEditor(SearchState(), assist.state.collectAsState().value, actions) }
        }

        compose.runOnIdle { assist.start("banco") }
        node(R.string.v_submit).performClick()
        node(R.string.v_quick_choose).assertExists()
        compose.onNodeWithText("die Sitzbank").assertExists()
        compose.runOnIdle { assertTrue(saved.isEmpty()) }
        screenshot("01-auswahl-bedeutung")

        compose.onNodeWithText("die Sitzbank").performClick()
        compose.runOnIdle { assertEquals("die Sitzbank", saved.single().meaning) }
        node(R.string.v_quick_saved).assertExists()
        screenshot("02-gespeichert-nach-auswahl")

        compose.runOnIdle { assist.start("agua") }
        node(R.string.v_submit).performClick()
        val open = context.getString(R.string.v_quick_missing, context.getString(R.string.v_field_meaning))
        compose.onNodeWithText(open).performScrollTo().assertExists()
        compose.runOnIdle {
            assertEquals(1, saved.size)
            assertEquals("la", assist.state.value.draft.article)
        }
        screenshot("03-offene-felder")
        compose.runOnIdle { assist.start(WordDraft(meaning = "Bank")) }
        node(R.string.v_translate_save).performScrollTo().performClick()
        node(R.string.v_ai_send).performClick()
        node(R.string.v_translate_choose).assertExists()
        compose.runOnIdle { assertEquals(1, saved.size) }
        screenshot("05-bank")
        compose.onNodeWithText("das Geldinstitut").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals("banco", saved.last().lemma)
            assertEquals("das Geldinstitut", saved.last().meaning)
        }

        compose.runOnIdle { assist.start(WordDraft(meaning = "Haus")) }
        node(R.string.v_translate_save).performScrollTo().performClick()
        screenshot("06-freigabe")
        node(R.string.v_ai_send).performClick()
        node(R.string.v_quick_saved).assertExists()
        compose.runOnIdle {
            assertEquals("casa", saved.last().lemma)
            assertEquals("das Haus", saved.last().meaning)
        }
        screenshot("07-haus")
        scope.cancel()
    }
}
