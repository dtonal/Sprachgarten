package de.dtonal.sprachgarten.core.ui.reading

import androidx.compose.ui.test.junit4.createComposeRule
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.data.content.ArchivedStory
import de.dtonal.sprachgarten.core.learner.CheckedStory
import de.dtonal.sprachgarten.core.learner.ListeningProgress
import de.dtonal.sprachgarten.core.learner.StoryQuestion
import de.dtonal.sprachgarten.core.learner.StorySentence
import de.dtonal.sprachgarten.core.ui.Appearance
import de.dtonal.sprachgarten.core.ui.Screenshots
import de.dtonal.sprachgarten.core.ui.Screenshots.captureScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import java.util.Locale

/** "Erst hören" of a story: hidden text, the controls and the questions answered before (SG-127). */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = Screenshots.DEVICE)
class ListeningScreenshotTest(
    private val appearance: Appearance,
) {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun start() = capture("start", ListeningProgress(sentenceCount = 3), answers = emptyMap())

    @Test
    fun heardSlowly() =
        capture(
            "heard_slowly",
            ListeningProgress(sentenceCount = 3, current = 1, heard = setOf(0, 1), slow = true),
            answers = mapOf(0 to 1),
        )

    private fun capture(
        state: String,
        listening: ListeningProgress,
        answers: Map<Int, Int>,
    ) = compose.captureScreen("reading_listening", state, appearance) {
        ReadingScreen(
            state =
                ReadingUiState(
                    locale = Locale.forLanguageTag("es-ES"),
                    speech = SpeechAvailability.AVAILABLE,
                    open = OpenStory(story = story, sentences = emptyList(), answers = answers, listening = listening),
                ),
            actions = actions,
        )
    }

    companion object {
        private val now = Instant.parse("2026-12-23T12:00:00Z")

        private val story =
            ArchivedStory(
                id = "s",
                language = "es",
                story =
                    CheckedStory(
                        title = "Im Café",
                        sentences =
                            listOf(
                                StorySentence("Ana entra en un café.", "Ana geht in ein Café."),
                                StorySentence("Pide un té.", "Sie bestellt einen Tee."),
                                StorySentence("El té está caliente.", "Der Tee ist heiß."),
                            ),
                        units = emptySet(),
                        names = listOf("Ana"),
                        glossary = emptyList(),
                        questions =
                            listOf(StoryQuestion("Was bestellt Ana?", listOf("Tee", "Kaffee", "Wasser", "Saft"), 0)),
                        targetWordsUsed = emptySet(),
                    ),
                targetWords = emptySet(),
                requestId = 1,
                createdAt = now,
                readAt = now,
            )

        private val actions =
            ReadingActions(
                onNewStory = {},
                onCancelRequest = {},
                onOpen = {},
                onClose = {},
                onBack = {},
                onTapWord = { _, _ -> },
                onDismissWord = {},
                onToggleTranslation = {},
                onReadAloud = {},
                onScrolledToEnd = {},
                onAnswer = { _, _ -> },
                onStartReport = {},
                onCancelReport = {},
                onReport = {},
                onListen = {},
                onStartListening = {},
                listening = ListeningActions({}, {}, {}, {}, {}),
            )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun appearances() = Appearance.entries.map { arrayOf(it) }
    }
}
