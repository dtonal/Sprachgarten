package de.dtonal.sprachgarten.core.ui.photo

import androidx.compose.ui.test.junit4.createComposeRule
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.content.ArchivedReadingText
import de.dtonal.sprachgarten.core.data.content.OpenedReadingText
import de.dtonal.sprachgarten.core.data.content.ReadingTextPage
import de.dtonal.sprachgarten.core.learner.CheckedReadingText
import de.dtonal.sprachgarten.core.learner.ListeningProgress
import de.dtonal.sprachgarten.core.learner.ReadingParagraph
import de.dtonal.sprachgarten.core.learner.ReadingSentence
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingSuggestions
import de.dtonal.sprachgarten.core.learner.ReadingTextWords
import de.dtonal.sprachgarten.core.ui.Appearance
import de.dtonal.sprachgarten.core.ui.Screenshots
import de.dtonal.sprachgarten.core.ui.Screenshots.captureScreen
import de.dtonal.sprachgarten.core.ui.reading.ListeningActions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import java.util.Locale

/** "Erst hören" of a reading text: the text hidden, only source and controls (SG-127, doc-15 T4.4). */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = Screenshots.DEVICE)
class TextListeningScreenshotTest(
    private val appearance: Appearance,
) {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun lastSentence() =
        compose.captureScreen("text_reader_listening", "last_sentence", appearance) {
            TextReaderScreen(
                open = OpenReadingText(page, listening = ListeningProgress(3, current = 2, heard = setOf(0, 2))),
                state =
                    TextReaderUiState(
                        locale = Locale.forLanguageTag("es-ES"),
                        speech = SpeechAvailability.AVAILABLE,
                    ),
                actions = actions,
            )
        }

    companion object {
        private val archived =
            ArchivedReadingText(
                id = "1",
                language = "es",
                title = "Schild vor einem Café",
                source = ReadingSource.IMAGE,
                answer = "{}",
                requestId = 1,
                createdAt = Instant.parse("2026-12-23T12:00:00Z"),
                openedAt = null,
            )

        private val sentences =
            listOf(
                ReadingSentence(0, "¡Buenos días!", "Guten Tag!", emptyList()),
                ReadingSentence(1, "En la casa hay agua.", "Im Haus gibt es Wasser.", emptyList()),
                ReadingSentence(2, "Pregunta por [Name].", "Frag nach [Name].", emptyList()),
            )

        private val page =
            ReadingTextPage(
                opened =
                    OpenedReadingText(
                        archived,
                        CheckedReadingText("Schild", false, listOf(ReadingParagraph(sentences)), emptyList()),
                    ),
                words = ReadingTextWords(emptyList(), emptyMap()),
                suggestions = ReadingSuggestions(emptyList(), emptyList()),
                states = emptyMap(),
            )

        private val actions =
            TextReaderActions(
                onClose = {},
                onToggleTranslation = {},
                onToggleAll = {},
                onTapWord = { _, _ -> },
                onDismissWord = {},
                onAct = { _, _, _ -> },
                onOwnWord = {},
                onOwnWordSuggestion = {},
                onReadAloud = {},
                onScrolledToEnd = {},
                onStartReport = {},
                onCancelReport = {},
                onReport = {},
                onStartDelete = {},
                onCancelDelete = {},
                onDelete = {},
                onStartListening = {},
                listening = ListeningActions({}, {}, {}, {}, {}),
            )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun appearances() = Appearance.entries.map { arrayOf(it) }
    }
}
