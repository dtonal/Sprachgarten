package de.dtonal.sprachgarten.core.ui.start

import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechOutput
import de.dtonal.sprachgarten.core.model.EntryKind
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
internal class StartViewModelTest {
    private val speech = FakeSpeechOutput()
    private val spanish = Locale.forLanguageTag("es-ES")

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    @Test
    fun `shows the most frequent entry with an example sentence`() =
        runTest {
            val state = viewModel(entry("es-000001", rank = 1), noun("es-000002", rank = 2)).state.value

            assertEquals("la casa", state.word)
            assertEquals("Mi casa es pequeña.", state.sentence)
            assertEquals(spanish, state.locale)
        }

    @Test
    fun `checks the voice of the language taught on start`() =
        runTest {
            speech.availability = SpeechAvailability.MISSING_DATA

            val state = viewModel(noun("es-000001", rank = 1)).state.value

            assertEquals(listOf(spanish), speech.checked)
            assertEquals(SpeechAvailability.MISSING_DATA, state.speech)
        }

    @Test
    fun `speaks word and sentence in the language taught`() =
        runTest {
            val viewModel = viewModel(noun("es-000001", rank = 1))

            viewModel.speakWord()
            viewModel.speakSentence()

            assertEquals(listOf("la casa" to spanish, "Mi casa es pequeña." to spanish), speech.spoken)
        }

    @Test
    fun `a failed output updates the hint`() =
        runTest {
            val viewModel = viewModel(noun("es-000001", rank = 1))
            speech.availability = SpeechAvailability.UNAVAILABLE

            viewModel.speakWord()

            assertEquals(SpeechAvailability.UNAVAILABLE, viewModel.state.value.speech)
        }

    @Test
    fun `without a sample nothing is spoken`() =
        runTest {
            val viewModel = viewModel(entry("es-000001", rank = 1))

            viewModel.speakWord()
            viewModel.speakSentence()

            assertNull(viewModel.state.value.word)
            assertTrue(speech.spoken.isEmpty())
        }

    private fun viewModel(vararg entries: LexiconEntry) =
        StartViewModel(speech, FakeLexicon(entries.toList()), LanguageModules(setOf(SpanishLanguageModule)))

    private fun entry(
        id: String,
        rank: Int,
    ) = LexiconEntry(
        id = id,
        kind = EntryKind.WORD,
        lemma = "de",
        partOfSpeech = null,
        rank = rank,
        meanings = listOf("von"),
    )

    private fun noun(
        id: String,
        rank: Int,
    ) = LexiconEntry(
        id = id,
        kind = EntryKind.WORD,
        lemma = "casa",
        partOfSpeech = PartOfSpeech.NOUN,
        rank = rank,
        genders = listOf(Gender.FEMININE),
        meanings = listOf("Haus"),
        examples = listOf(ExampleSentence("Mi [[casa]] es pequeña.", "Mein Haus ist klein.")),
    )

    private class FakeSpeechOutput : SpeechOutput {
        var availability = SpeechAvailability.AVAILABLE
        val checked = mutableListOf<Locale>()
        val spoken = mutableListOf<Pair<String, Locale>>()

        override suspend fun availability(locale: Locale): SpeechAvailability {
            checked += locale
            return availability
        }

        override suspend fun speak(
            text: String,
            locale: Locale,
        ): SpeechAvailability {
            if (availability.canSpeak) spoken += text to locale
            return availability
        }

        override fun stop() = Unit
    }
}
