package de.dtonal.sprachgarten.core.ui.ai

import androidx.compose.ui.test.junit4.createComposeRule
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiStatus
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ui.Appearance
import de.dtonal.sprachgarten.core.ui.Screenshots
import de.dtonal.sprachgarten.core.ui.Screenshots.captureScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The AI settings without key, with a working key and with a rejected key (SG-150). */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = Screenshots.DEVICE)
class AiSettingsScreenshotTest(
    private val appearance: Appearance,
) {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun missingKey() = capture("missing_key", AiSettingsUiState(status = status(ApiKeyState.MISSING, usedToday = 0)))

    @Test
    fun keyWorks() =
        capture(
            "key_works",
            AiSettingsUiState(status = status(ApiKeyState.SET, usedToday = 3), test = ConnectionTest.Succeeded),
        )

    @Test
    fun keyRejected() =
        capture(
            "key_rejected",
            AiSettingsUiState(
                status = status(ApiKeyState.REJECTED, usedToday = 20),
                test = ConnectionTest.Failed(AiError.KEY_REJECTED),
            ),
        )

    private fun capture(
        state: String,
        uiState: AiSettingsUiState,
    ) = compose.captureScreen("ai_settings", state, appearance) {
        AiSettingsScreen(
            state = uiState,
            actions = AiSettingsActions(onSaveKey = {}, onRemoveKey = {}, onTestConnection = {}, onBack = {}),
        )
    }

    private fun status(
        keyState: ApiKeyState,
        usedToday: Int,
    ) = AiStatus(keyState = keyState, usedToday = usedToday, dailyLimit = 20, wordsUsedToday = 0, wordLimit = 100)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun appearances() = Appearance.entries.map { arrayOf(it) }
    }
}
