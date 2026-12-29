package de.dtonal.sprachgarten.core.ui.anki

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import de.dtonal.sprachgarten.core.data.anki.AnkiAvailability
import de.dtonal.sprachgarten.core.data.anki.AnkiImportResult
import de.dtonal.sprachgarten.core.data.anki.AnkiImportStatus
import de.dtonal.sprachgarten.core.data.anki.AnkiImportSummary
import de.dtonal.sprachgarten.core.model.AnkiDeck
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class AnkiFeedbackTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun manualImportShowsProgressThenCounts() {
        val state =
            mutableStateOf(
                AnkiSettingsUiState(
                    enabled = true,
                    availability = AnkiAvailability.READY,
                    decks = listOf(AnkiDeck(1, "Spanisch")),
                    chosenDeckIds = setOf(1),
                ),
            )
        compose.setContent {
            SprachgartenTheme {
                AnkiSettingsScreen(
                    state.value,
                    AnkiSettingsActions(
                        onSetEnabled = {},
                        onRequestPermission = {},
                        onPermissionAnswered = {},
                        onChooseDeck = { _, _ -> },
                        onImport = { state.value = state.value.copy(takeover = AnkiImportStatus(running = true)) },
                        onBack = {},
                    ),
                )
            }
        }
        compose.onNodeWithText("bei jedem App-Start", substring = true).assertIsDisplayed()
        val button = compose.onNodeWithText("Jetzt übernehmen")
        button.performClick()
        button.assertIsNotEnabled()
        compose.onNodeWithText("Übernahme läuft …").assertIsDisplayed()
        val summary = AnkiImportSummary(Instant.now(), AnkiImportResult.Done(12, 4, 3, 2, 1))
        compose.runOnIdle { state.value = state.value.copy(takeover = AnkiImportStatus(last = summary)) }
        compose.onNodeWithText("Mit Lernstand übernommen: 12", substring = true).assertIsDisplayed()
        if (InstrumentationRegistry.getArguments().getString("pauseForScreenshot") == "true") {
            Thread.sleep(5000)
        }
    }
}
