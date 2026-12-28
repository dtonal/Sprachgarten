package de.dtonal.sprachgarten.core.ui.photo

import android.net.Uri
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.data.content.FakeReadingPhotoStore
import de.dtonal.sprachgarten.core.data.content.InMemoryAiRequestLog
import de.dtonal.sprachgarten.core.data.content.InMemoryReadingTextArchive
import de.dtonal.sprachgarten.core.data.content.TextReadingBlock
import de.dtonal.sprachgarten.core.data.content.TextReadingService
import de.dtonal.sprachgarten.core.data.photo.PhotoMode
import de.dtonal.sprachgarten.core.data.photo.TextReadingPreferences
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.Instant

/**
 * The mode "Text lesen" up to the stored text, with the fake (doc-15 T1, T6.2, T6.4, T7, T8).
 * Robolectric for [Uri].
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
internal class TextReadingViewModelTest {
    private val clock = MutableClock(Instant.parse("2026-12-28T09:00:00Z"))
    private val archive = InMemoryReadingTextArchive()
    private val keyStore = InMemoryApiKeyStore("sk-test")
    private val photos = FakeReadingPhotoStore()
    private val preferences = FakePreferences()
    private var online = true
    private var delayMillis = 0L
    private var client = FakeAiClient()

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel(rules: ReadingRules = ReadingRules.DEFAULT): TextReadingViewModel {
        client = FakeAiClient(delayMillis = delayMillis)
        val service =
            TextReadingService(
                ai =
                    AiService(
                        client,
                        keyStore,
                        AiRequestQuota(InMemoryQuotaStore(), clock, SessionRules.DEFAULT.dayStartHour, AiLimits()),
                        Dispatchers.Unconfined,
                    ),
                network = { online },
                prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
                lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables),
                entryProgress = FakeProgress(),
                unitProgress = FakeUnitProgress(),
                archive = archive,
                requestLog = InMemoryAiRequestLog(),
                photos = photos,
                languages = LanguageModules(setOf(SpanishLanguageModule)),
                sessionRules = SessionRules.DEFAULT,
                rules = rules,
                clock = clock,
            )
        return TextReadingViewModel(service, photos, preferences, rules).apply { refresh() }
    }

    @Test
    fun `the mode chosen last stays on the device`() =
        runTest {
            assertEquals(PhotoMode.LESSONS, viewModel().state.value.mode)

            viewModel().setMode(PhotoMode.READING)

            assertEquals(PhotoMode.READING, preferences.stored)
            assertEquals(PhotoMode.READING, viewModel().state.value.mode)
        }

    @Test
    fun `before the first text the own notice comes once, then the clipboard is read`() =
        runTest {
            val viewModel = viewModel()

            viewModel.choose(ReadingInputSource.PASTE)
            assertTrue(viewModel.state.value.notice)
            assertNull(viewModel.state.value.launch)

            viewModel.acknowledgeNotice()
            assertTrue(preferences.acknowledged)
            assertEquals(ReadingLaunch.Clipboard, viewModel.state.value.launch)
            viewModel.launched()

            viewModel.pasted(null)
            assertEquals("", (viewModel.state.value.step as TextReadingStep.Paste).text)
            viewModel.again()

            viewModel.choose(ReadingInputSource.GALLERY)
            assertFalse(viewModel.state.value.notice)
            assertEquals(ReadingLaunch.Gallery, viewModel.state.value.launch)
        }

    @Test
    fun `closing the notice opens nothing and it comes again`() =
        runTest {
            val viewModel = viewModel()

            viewModel.choose(ReadingInputSource.CAMERA)
            viewModel.dismissNotice()

            assertNull(viewModel.state.value.launch)
            assertFalse(preferences.acknowledged)
            viewModel.choose(ReadingInputSource.CAMERA)
            assertTrue(viewModel.state.value.notice)
        }

    @Test
    fun `the field replaces e-mail addresses and phone numbers and counts them and the characters`() =
        runTest {
            preferences.acknowledged = true
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.PASTE)

            viewModel.pasted("Escribe a ana@example.com o llama al 612 345 678.")

            val step = viewModel.state.value.step as TextReadingStep.Paste
            assertEquals("Escribe a [E-Mail] o llama al [Telefon].", step.text)
            assertEquals(2, step.replacements)
            assertEquals(step.text.length, step.chars)
            assertTrue(step.canSend)

            viewModel.editText(step.text + " Mi número: +34 699 111 222 hoy")
            assertEquals(3, (viewModel.state.value.step as TextReadingStep.Paste).replacements)
        }

    @Test
    fun `a word being typed is not replaced half-way, Text lesen first shows the replacement`() =
        runTest {
            preferences.acknowledged = true
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted(null)

            viewModel.editText("Escribe a ana@example.co")
            assertEquals("Escribe a ana@example.co", (viewModel.state.value.step as TextReadingStep.Paste).text)
            viewModel.editText("Escribe a ana@example.com hoy")
            assertEquals("Escribe a [E-Mail] hoy", (viewModel.state.value.step as TextReadingStep.Paste).text)

            viewModel.editText("Escribe a [E-Mail] hoy o a pepe@example.com")
            viewModel.send()

            assertEquals(
                "Escribe a [E-Mail] hoy o a [E-Mail]",
                (viewModel.state.value.step as TextReadingStep.Paste).text,
            )
            assertTrue("Nothing went out yet", client.requests.isEmpty())
            viewModel.send()
            assertEquals(1, client.requests.size)
        }

    @Test
    fun `a phone number typed in groups is replaced whole, without a rest`() =
        runTest {
            preferences.acknowledged = true
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted(null)

            viewModel.editText("Llama al 0049 171 1234 ")
            assertEquals("Llama al 0049 171 1234 ", (viewModel.state.value.step as TextReadingStep.Paste).text)
            viewModel.editText("Llama al 0049 171 1234 5678")
            viewModel.editText("Llama al 0049 171 1234 5678 hoy")

            assertEquals("Llama al [Telefon] hoy", (viewModel.state.value.step as TextReadingStep.Paste).text)
        }

    @Test
    fun `a text over the limit cannot be sent`() =
        runTest {
            preferences.acknowledged = true
            val viewModel = viewModel(ReadingRules(readingMaxPastedChars = 10))
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted("Hola, ¿qué tal?")

            val step = viewModel.state.value.step as TextReadingStep.Paste
            assertTrue(step.tooLong)
            assertFalse(step.canSend)
            viewModel.send()

            assertEquals(step, viewModel.state.value.step)
            assertTrue(client.requests.isEmpty())
        }

    @Test
    fun `a sent text lands in the list and opens, the raw text is not stored`() =
        runTest {
            preferences.acknowledged = true
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted("En la casa hay agua.")

            viewModel.send()

            val text = archive.stored.single()
            assertEquals(ReadingSource.TEXT, text.source)
            assertEquals(text.id, viewModel.state.value.opening)
            assertEquals(TextReadingStep.Choose, viewModel.state.value.step)
            assertEquals(
                listOf(text.id),
                viewModel.state.value.texts
                    ?.map { it.id },
            )
            assertFalse("En la casa hay agua." in text.answer)
            assertNull(client.requests.single().image)
            viewModel.openingShown()
            assertNull(viewModel.state.value.opening)
        }

    @Test
    fun `an image goes from the preview, the copy is deleted afterwards`() =
        runTest {
            preferences.acknowledged = true
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.GALLERY)
            viewModel.launched()
            viewModel.picked(Uri.parse("content://media/picked/1"))
            val photo = (viewModel.state.value.step as TextReadingStep.Preview).photo
            assertEquals(listOf(ReadingRules.DEFAULT.readingMaxImageEdgePx), photos.edges)

            viewModel.send()

            assertEquals(ReadingSource.IMAGE, archive.stored.single().source)
            assertTrue(photos.deleted(photo))
        }

    @Test
    fun `Abbrechen only stops waiting, the text lands unopened in the list`() =
        runTest {
            preferences.acknowledged = true
            delayMillis = 10_000
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted("En la casa hay agua.")

            viewModel.send()
            assertEquals(TextReadingStep.Waiting, viewModel.state.value.step)
            advanceTimeBy(1_000)
            viewModel.cancel()
            assertEquals(TextReadingStep.Choose, viewModel.state.value.step)

            advanceUntilIdle()

            assertNull("Nothing opens after Abbrechen", viewModel.state.value.opening)
            val text = archive.stored.single()
            assertNull(text.openedAt)
            assertEquals(
                listOf(text.id),
                viewModel.state.value.texts
                    ?.map { it.id },
            )
        }

    @Test
    fun `nothing found and unsuitable end without retry`() =
        runTest {
            preferences.acknowledged = true
            keyStore.save("fake-reading-nothing")
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted("Hello there.")
            viewModel.send()
            assertEquals(
                TextReadingStep.Problem(ReadingProblem.NOTHING_FOUND, fromText = true),
                viewModel.state.value.step,
            )

            viewModel.again()
            keyStore.save("fake-reading-unsuitable")
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted("Mi contraseña es secreta.")
            viewModel.send()
            val problem = viewModel.state.value.step as TextReadingStep.Problem
            assertEquals(ReadingProblem.UNSUITABLE, problem.problem)
            assertNull(problem.input)
            assertTrue(archive.stored.isEmpty())
        }

    @Test
    fun `a failed request keeps the text for Nochmal versuchen`() =
        runTest {
            preferences.acknowledged = true
            keyStore.save("fake-timeout")
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.PASTE)
            viewModel.pasted("En la casa hay agua.")
            viewModel.send()

            val problem = viewModel.state.value.step as TextReadingStep.Problem
            assertTrue(problem.problem.retry)
            assertEquals(ReadingInput.Text("En la casa hay agua."), problem.input)

            keyStore.save("sk-test")
            viewModel.send()

            assertNotNull(viewModel.state.value.opening)
        }

    @Test
    fun `without key or network the sources are off, the list stays usable`() =
        runTest {
            preferences.acknowledged = true
            archive.add("es", "Ein Schild", ReadingSource.IMAGE, "{}", 1, clock.instant())
            keyStore.clear()
            val viewModel = viewModel()

            assertEquals(TextReadingBlock.NO_KEY, viewModel.state.value.block)
            assertEquals(
                listOf("Ein Schild"),
                viewModel.state.value.texts
                    ?.map { it.title },
            )
            viewModel.choose(ReadingInputSource.PASTE)
            assertNull(viewModel.state.value.launch)

            keyStore.save("sk-test")
            online = false
            viewModel.onForeground()
            assertEquals(TextReadingBlock.NO_NETWORK, viewModel.state.value.block)
            assertEquals(
                1,
                viewModel.state.value.texts
                    ?.size,
            )
        }

    @Test
    fun `Löschen removes a text from the list`() =
        runTest {
            val text = archive.add("es", "Ein Schild", ReadingSource.IMAGE, "{}", 1, clock.instant())
            val viewModel = viewModel()

            viewModel.delete(text.id)

            assertTrue(archive.stored.isEmpty())
            assertEquals(
                emptyList<String>(),
                viewModel.state.value.texts
                    ?.map { it.id },
            )
        }

    @Test
    fun `leaving deletes an image still waiting in the preview`() =
        runTest {
            preferences.acknowledged = true
            val viewModel = viewModel()
            viewModel.choose(ReadingInputSource.GALLERY)
            viewModel.picked(Uri.parse("content://media/picked/1"))
            val photo = (viewModel.state.value.step as TextReadingStep.Preview).photo

            viewModel.leave()

            assertEquals(TextReadingStep.Choose, viewModel.state.value.step)
            assertTrue(photos.deleted(photo))
        }

    /** The device's preferences in memory. */
    private class FakePreferences : TextReadingPreferences {
        var stored = PhotoMode.LESSONS
        var acknowledged = false

        override fun mode() = stored

        override fun setMode(mode: PhotoMode) {
            stored = mode
        }

        override fun noticeAcknowledged() = acknowledged

        override fun acknowledgeNotice() {
            acknowledged = true
        }
    }
}
