package de.dtonal.sprachgarten.core.ui.words

import androidx.compose.ui.test.junit4.createComposeRule
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.learner.LexiconWish
import de.dtonal.sprachgarten.core.learner.WishOrigin
import de.dtonal.sprachgarten.core.model.PartOfSpeech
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

/** The lexicon wishes empty, with two wishes and after a failed load (SG-150). */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = Screenshots.DEVICE)
class LexiconWishesScreenshotTest(
    private val appearance: Appearance,
) {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun empty() = capture("empty", LexiconWishesState(wishes = emptyList()))

    @Test
    fun filled() = capture("filled", LexiconWishesState(wishes = wishes))

    @Test
    fun loadFailed() = capture("load_failed", LexiconWishesState(message = R.string.wishes_failure))

    private fun capture(
        state: String,
        uiState: LexiconWishesState,
    ) = compose.captureScreen("lexicon_wishes", state, appearance) {
        LexiconWishesScreen(state = uiState, actions = LexiconWishesActions({}, {}, {}, {}, {}))
    }

    companion object {
        // Noon UTC is the same day in every time zone of the CI and the developer's machine.
        private val seen = Instant.parse("2026-12-23T12:00:00Z")

        // Words from the test lexicon (tools/lexicon/testlexicon/es.json), no personal data.
        private val wishes =
            listOf(
                wish("1", "el coche", "das Auto", finds = 3, exported = null, personalWordId = null),
                wish("2", "el agua", "das Wasser", finds = 1, exported = seen, personalWordId = "personal:es:test"),
            )

        private fun wish(
            id: String,
            lemma: String,
            meaning: String,
            finds: Int,
            exported: Instant?,
            personalWordId: String?,
        ) = LexiconWish(
            id = id,
            language = "es",
            lemma = lemma,
            partOfSpeech = PartOfSpeech.NOUN,
            gender = null,
            meaning = meaning,
            example = null,
            origin = WishOrigin.PHOTO,
            firstSeen = seen,
            lastSeen = seen,
            finds = finds,
            lastExportedAt = exported,
            personalWordId = personalWordId,
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun appearances() = Appearance.entries.map { arrayOf(it) }
    }
}
