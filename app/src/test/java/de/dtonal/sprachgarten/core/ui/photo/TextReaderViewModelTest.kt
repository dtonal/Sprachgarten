package de.dtonal.sprachgarten.core.ui.photo

import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechRate
import de.dtonal.sprachgarten.core.data.content.FakePhotoWordLists
import de.dtonal.sprachgarten.core.data.content.FakeReadingPhotoStore
import de.dtonal.sprachgarten.core.data.content.InMemoryAiRequestLog
import de.dtonal.sprachgarten.core.data.content.InMemoryReadingLog
import de.dtonal.sprachgarten.core.data.content.InMemoryReadingTextArchive
import de.dtonal.sprachgarten.core.data.content.InMemoryTextReadingLog
import de.dtonal.sprachgarten.core.data.content.TextReaderService
import de.dtonal.sprachgarten.core.data.content.TextReadingService
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.ReadingDisplay
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingWordAction
import de.dtonal.sprachgarten.core.learner.ReadingWordState
import de.dtonal.sprachgarten.core.learner.ReadingWordTarget
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.ui.FakeSpeechOutput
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.Duration
import java.time.Instant

/** The reading view of "Text lesen" with the fake's sample text (doc-15 T4, T5, T9.2, T9.3). */
@OptIn(ExperimentalCoroutinesApi::class)
internal class TextReaderViewModelTest {
    private val clock = MutableClock(Instant.parse("2026-12-28T09:00:00Z"))
    private val archive = InMemoryReadingTextArchive()
    private val lists = FakePhotoWordLists()
    private val log = InMemoryTextReadingLog()
    private val reports = InMemoryReadingLog()
    private val speech = FakeSpeechOutput()
    private val sound = SoundSetting()
    private val lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables)
    private val languages = LanguageModules(setOf(SpanishLanguageModule))

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel(): TextReaderViewModel {
        val texts =
            TextReadingService(
                ai =
                    AiService(
                        FakeAiClient(),
                        InMemoryApiKeyStore("sk-test"),
                        AiRequestQuota(InMemoryQuotaStore(), clock, SessionRules.DEFAULT.dayStartHour, AiLimits()),
                        Dispatchers.Unconfined,
                    ),
                network = { true },
                prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
                lexicon = lexicon,
                entryProgress = FakeProgress(),
                unitProgress = FakeUnitProgress(),
                archive = archive,
                requestLog = InMemoryAiRequestLog(),
                photos = FakeReadingPhotoStore(),
                languages = languages,
                sessionRules = SessionRules.DEFAULT,
                rules = ReadingRules.DEFAULT,
                clock = clock,
            )
        val reader =
            TextReaderService(
                texts = texts,
                lexicon = lexicon,
                vocabulary = TrainingVocabulary { TrainingWords(emptyMap(), lists.reserved) },
                entryProgress = FakeProgress(),
                unitProgress = FakeUnitProgress(),
                holds = FakeHolds(),
                wordLists = lists,
                archive = archive,
                textLog = log,
                reports = reports,
                languages = languages,
                sessionRules = SessionRules.DEFAULT,
                rules = ReadingRules.DEFAULT,
                clock = clock,
            )
        return TextReaderViewModel(reader, log, speech, sound, clock, languages)
    }

    private suspend fun opened(): Pair<TextReaderViewModel, OpenReadingText> {
        val text =
            archive.add(
                "es",
                "Schild",
                ReadingSource.IMAGE,
                FakeAiClient.SAMPLE_TEXT_READING,
                3,
                clock.instant(),
            )
        val viewModel = viewModel()
        viewModel.open(text.id)
        return viewModel to requireNotNull(viewModel.state.value.open)
    }

    /** Sentence number and word index of the first word with [form]. */
    private fun OpenReadingText.find(form: String): Pair<Int, Int> {
        page.words.sentences.forEach { sentence ->
            val index = sentence.words.indexOfFirst { it.form == form }
            if (index >= 0) return sentence.sentence to index
        }
        error("No word $form")
    }

    @Test
    fun `opening logs a reading and shows nothing revealed`() =
        runTest {
            val (_, open) = opened()

            assertEquals(open.page.archived.id, log.stored.single().readingTextId)
            assertEquals(3L, log.stored.single().requestId)
            assertTrue(open.translations.isEmpty())
            assertFalse(open.allShown)
        }

    @Test
    fun `a missing text is pointed out`() =
        runTest {
            val viewModel = viewModel()

            viewModel.open("gone")

            assertTrue(viewModel.state.value.gone)
            assertNull(viewModel.state.value.open)
            assertTrue(log.stored.isEmpty())
        }

    @Test
    fun `translations open one by one or all at once and count`() =
        runTest {
            val (viewModel, open) = opened()
            val first =
                open.page.opened.text.sentences
                    .first()
                    .number

            viewModel.toggleTranslation(first)
            viewModel.toggleTranslation(first)
            viewModel.toggleTranslation(first)
            assertEquals(
                setOf(first),
                viewModel.state.value.open
                    ?.translations,
            )

            viewModel.toggleAll()
            assertTrue(
                viewModel.state.value.open!!
                    .allShown,
            )
            viewModel.toggleAll()
            assertTrue(
                viewModel.state.value.open!!
                    .translations
                    .isEmpty(),
            )

            val reading = log.stored.single()
            assertEquals(2, reading.translationsShown)
            assertTrue(reading.allTranslationsShown)
        }

    @Test
    fun `tapping logs the target without the form and reserving shows the waiting list`() =
        runTest {
            val (viewModel, open) = opened()
            val (sentence, word) = open.find("casa")

            viewModel.tapWord(sentence, word)

            val target = ReadingWordTarget.Entry(AiEs.casa.id)
            assertEquals(target, log.tapList.single().target)
            assertEquals(
                TappedReadingWord(sentence, word),
                viewModel.state.value.open
                    ?.selected,
            )

            viewModel.act(ReadingWordAction.RESERVE, target, fromSuggestions = false)

            val after = requireNotNull(viewModel.state.value.open)
            assertEquals(1, after.waiting)
            assertEquals(ReadingWordState.RESERVED_HERE, after.page.card(target).state)
            assertEquals(listOf(target.entryId), lists.reserved)
        }

    @Test
    fun `the own word request carries the glossary data and is linked when saved`() =
        runTest {
            val (viewModel, open) = opened()
            val (sentence, word) = open.find("barra")
            viewModel.tapWord(sentence, word)

            viewModel.takeOverOwn()

            val request = requireNotNull(viewModel.state.value.ownWord)
            assertEquals("barra", request.word.lemma)
            assertFalse(request.fromSuggestions)
            viewModel.ownWordShown()
            assertNull(viewModel.state.value.ownWord)

            viewModel.ownWordSaved(request, "personal:es:9")

            assertEquals("personal:es:9", archive.text(open.page.archived.id)?.ownWords?.get("barra"))
            assertEquals(ReadingWordAction.TAKE_OVER_AS_OWN, log.actionList.single().action)
        }

    @Test
    fun `reading aloud leaves placeholders out and counts`() =
        runTest {
            val (viewModel, open) = opened()
            val last =
                open.page.opened.text.sentences
                    .last()

            viewModel.readAloud(last.number)
            viewModel.readAloud(null)

            assertEquals("Pregunta por en la barra grande.", speech.spoken.first().first)
            assertFalse(speech.spoken.any { "[Name]" in it.first })
            assertEquals(2, log.stored.single().readAlouds)
        }

    @Test
    fun `a reported explanation goes, the sentence stays marked`() =
        runTest {
            val (viewModel, open) = opened()
            val noted =
                open.page.opened.text.sentences
                    .first { it.notes.isNotEmpty() }

            viewModel.startReport(ReadingReportTarget.Sentence(noted.number))
            viewModel.report(AiReportReason.NOTE_WRONG)

            val after = requireNotNull(viewModel.state.value.open)
            assertNull(after.reporting)
            assertTrue(
                after.page.opened.text
                    .sentence(noted.number)!!
                    .notes
                    .isEmpty(),
            )
            assertTrue(noted.number in after.page.archived.reportedSentences)
            assertEquals(1, reports.reportList.size)
        }

    @Test
    fun `reporting the whole text keeps it open`() =
        runTest {
            val (viewModel, _) = opened()

            viewModel.startReport(ReadingReportTarget.Text)
            viewModel.report(null)

            assertTrue(
                viewModel.state.value.open!!
                    .textReported,
            )
            assertEquals(1, archive.stored.size)
        }

    @Test
    fun `active time counts in the foreground only and deleting closes the text`() =
        runTest {
            val (viewModel, open) = opened()
            clock.now = clock.now.plus(Duration.ofSeconds(30))
            viewModel.onBackground()
            clock.now = clock.now.plus(Duration.ofMinutes(5))
            viewModel.onForeground()
            clock.now = clock.now.plus(Duration.ofSeconds(10))

            var deleted = false
            viewModel.delete { deleted = true }

            assertTrue(deleted)
            assertNull(viewModel.state.value.open)
            assertNotNull(log.stored.single())
            assertEquals(40_000L, log.stored.single().activeMillis)
            assertNull(archive.text(open.page.archived.id))
        }

    @Test
    fun `a reading text can be heard first, sentence by sentence, and revealed`() =
        runTest {
            val text =
                archive.add("es", "Schild", ReadingSource.IMAGE, FakeAiClient.SAMPLE_TEXT_READING, 3, clock.instant())
            val viewModel = viewModel()

            viewModel.open(text.id, listen = true)
            val open = requireNotNull(viewModel.state.value.open)
            val sentences = open.page.opened.text.sentences
            viewModel.toggleSlow()
            viewModel.nextSentence()
            viewModel.reveal()

            assertEquals(sentences.size, requireNotNull(open.listening).sentenceCount)
            assertEquals(
                sentences.take(2).map { ReadingDisplay.spoken(it.text) },
                speech.spoken.map { it.first },
            )
            assertEquals(listOf(SpeechRate.NORMAL, SpeechRate.SLOW), speech.rates)
            assertNull(
                viewModel.state.value.open
                    ?.listening,
            )
            val reading = log.stored.single()
            assertTrue(reading.listenedFirst)
            assertEquals(2, reading.revealedAfterSentences)
            assertEquals(0, reading.readAlouds)
        }

    @Test
    fun `without sound a reading text is hidden but not played`() =
        runTest {
            sound.setSoundOff(true)
            val (viewModel, _) = opened()

            viewModel.startListening()

            assertNotNull(
                viewModel.state.value.open
                    ?.listening,
            )
            assertTrue(speech.spoken.isEmpty())
        }

    @Test
    fun `without a voice the list and the text offer no listening`() =
        runTest {
            speech.availability = SpeechAvailability.NOT_SUPPORTED
            val (viewModel, _) = opened()
            viewModel.checkSpeech()

            viewModel.startListening()

            assertEquals(SpeechAvailability.NOT_SUPPORTED, viewModel.state.value.speech)
            assertNull(
                viewModel.state.value.open
                    ?.listening,
            )
            assertFalse(log.stored.single().listenedFirst)
        }
}
