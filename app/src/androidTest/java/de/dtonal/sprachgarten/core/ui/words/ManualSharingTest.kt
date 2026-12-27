package de.dtonal.sprachgarten.core.ui.words

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.data.personal.ManualSharing
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionResult
import de.dtonal.sprachgarten.core.data.personal.WordSuggestionSource
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ManualSharingTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun onlyExplicitRequestsSendUntilRevoked() {
        val scope = MainScope()
        val queries = mutableListOf<WordSuggestionQuery>()
        val source =
            object : WordSuggestionSource {
                override val keyState = ApiKeyState.SET
                override val provider = AiProvider.FAKE

                override suspend fun suggest(query: WordSuggestionQuery): WordSuggestionResult {
                    queries += query
                    return WordSuggestionResult.Suggested(emptyList())
                }
            }
        var stored = ManualSharing()
        val assist = WordAssist(scope, source, loadSharing = { stored }, saveSharing = { stored = it })
        assist.start(WordDraft(lemma = "mesa", meaning = "der Tisch"))
        val actions =
            WordEditorActions(
                onQuick = assist::setQuick,
                dailyLimit = 100,
                onSubmit = assist::submit,
                onNext = {},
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
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        fun node(id: Int) = compose.onNodeWithText(context.getString(id))

        fun ask() = node(R.string.v_ai_ask).performScrollTo().performClick()
        ask()
        node(R.string.v_ai_dont_send).performClick()
        compose.runOnIdle { assertEquals(0, queries.size) }
        ask()
        node(R.string.v_ai_send).assertExists()
        node(R.string.v_ai_send).performClick()
        compose.runOnIdle { assertEquals(1, queries.size) }
        node(R.string.v_ai_revoke).performScrollTo()
        ask()
        compose.runOnIdle { assertEquals(2, queries.size) }
        node(R.string.v_ai_revoke).performScrollTo().performClick()
        ask()
        node(R.string.v_ai_send).assertExists()
        compose.runOnIdle { assertEquals(2, queries.size) }
        scope.cancel()
    }
}
