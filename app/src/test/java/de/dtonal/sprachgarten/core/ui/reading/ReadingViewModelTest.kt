package de.dtonal.sprachgarten.core.ui.reading

import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.audio.SoundSetting
import de.dtonal.sprachgarten.core.audio.SpeechAvailability
import de.dtonal.sprachgarten.core.audio.SpeechRate
import de.dtonal.sprachgarten.core.data.content.StoryBlock
import de.dtonal.sprachgarten.core.data.content.StoryFixture
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.learner.WordInfo
import de.dtonal.sprachgarten.core.session.StoryRules
import de.dtonal.sprachgarten.core.ui.FakeSpeechOutput
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import java.time.Duration

/** The area "Lesen" with the fake (doc-12 I3, I8.3, I11.2). */
@OptIn(ExperimentalCoroutinesApi::class)
internal class ReadingViewModelTest {
    private val fixture = StoryFixture()
    private val speech = FakeSpeechOutput()
    private val sound = SoundSetting()

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel(rules: StoryRules = StoryRules(storyMinKnownWords = 20)) =
        ReadingViewModel(
            stories = fixture.service(rules),
            readingLog = fixture.readingLog,
            speech = speech,
            sound = sound,
            clock = fixture.clock,
            languageModules = LanguageModules(setOf(SpanishLanguageModule)),
        )

    private fun later(seconds: Long) {
        fixture.clock.now = fixture.clock.now.plus(Duration.ofSeconds(seconds))
    }

    @Test
    fun `before unlocking only the progress is shown`() =
        runTest {
            val viewModel = viewModel(StoryRules(storyMinKnownWords = 150))
            viewModel.refresh()

            val overview = requireNotNull(viewModel.state.value.overview)
            assertFalse(overview.unlock.unlocked)
            assertEquals(22, overview.unlock.knownWords)
        }

    @Test
    fun `a new story opens and an opening is logged`() =
        runTest {
            val viewModel = viewModel()
            viewModel.refresh()
            viewModel.newStory()

            val open = requireNotNull(viewModel.state.value.open)
            assertEquals(StoryRequestState.Idle, viewModel.state.value.request)
            assertEquals(open.story.story.sentences.size, open.sentences.size)
            val reading = fixture.readingLog.stored.single()
            assertEquals(open.story.id, reading.storyId)
            assertEquals(open.story.requestId, reading.requestId)
            assertEquals(listOf(open.story), requireNotNull(viewModel.state.value.overview).archive)
        }

    @Test
    fun `without network new stories are disabled with the reason`() =
        runTest {
            fixture.online = false
            val viewModel = viewModel()
            viewModel.refresh()

            assertEquals(
                StoryBlock.NO_NETWORK,
                viewModel.state.value.overview
                    ?.block,
            )
        }

    @Test
    fun `taps, translations, reading aloud and the end of the story are counted`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            val open = requireNotNull(viewModel.state.value.open)

            viewModel.tapWord(0, 0)
            viewModel.toggleTranslation(0)
            viewModel.toggleTranslation(0)
            viewModel.toggleTranslation(1)
            viewModel.readAloud(0)
            viewModel.readAloud(null)
            viewModel.scrolledToEnd()
            later(90)
            viewModel.close()

            val info = requireNotNull(open.sentences[0].words[0].info) as WordInfo.Lexicon
            val tap = fixture.readingLog.tapList.single()
            assertEquals(open.sentences[0].words[0].form, tap.form)
            assertEquals(info.entryId, tap.entryId)
            assertEquals(info.target, tap.targetWord)
            assertFalse(tap.glossaryWord)
            val reading = fixture.readingLog.stored.single()
            assertEquals(2, reading.translationsShown)
            assertEquals(2, reading.readAlouds)
            assertTrue(reading.scrolledToEnd)
            assertEquals(90_000, reading.activeMillis)
            val story = open.story.story
            assertEquals(
                listOf(
                    story.sentences[0].text,
                    story.sentences.joinToString(" ") {
                        it.text
                    },
                ),
                speech.spoken.map { it.first },
            )
            assertNull(viewModel.state.value.open)
        }

    @Test
    fun `time in the background does not count as reading time`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            later(10)
            viewModel.onBackground()
            later(600)
            viewModel.onForeground()
            later(5)
            viewModel.close()

            assertEquals(
                15_000,
                fixture.readingLog.stored
                    .single()
                    .activeMillis,
            )
        }

    @Test
    fun `a question is answered once and logged without changing progress`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            val question = requireNotNull(viewModel.state.value.open).story.story.questions[0]
            val wrong = (question.correct + 1) % question.options.size
            later(12)

            viewModel.answer(0, wrong)
            viewModel.answer(0, question.correct)

            assertEquals(
                mapOf(0 to wrong),
                viewModel.state.value.open
                    ?.answers,
            )
            val answer = fixture.readingLog.answerList.single()
            assertEquals(wrong, answer.chosenOption)
            assertFalse(answer.correct)
            assertEquals(12_000, answer.responseMillis)
        }

    @Test
    fun `an archived story opens again with the questions offered anew`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.answer(0, 0)
            val id = requireNotNull(viewModel.state.value.open).story.id
            viewModel.close()

            viewModel.open(id)

            assertEquals(
                emptyMap<Int, Int>(),
                viewModel.state.value.open
                    ?.answers,
            )
            assertEquals(2, fixture.readingLog.stored.size)
        }

    @Test
    fun `a reported story leaves the archive and the list says so`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.startReport()
            assertTrue(requireNotNull(viewModel.state.value.open).reporting)

            viewModel.report(AiReportReason.OTHER)

            assertNull(viewModel.state.value.open)
            assertTrue(viewModel.state.value.reported)
            assertEquals(
                AiReportReason.OTHER,
                fixture.readingLog.reportList
                    .single()
                    .reason,
            )
            assertEquals(emptyList<Any>(), requireNotNull(viewModel.state.value.overview).archive)
        }

    @Test
    fun `a failed request offers a new try`() =
        runTest {
            fixture.keyStore.save("fake-500")
            val viewModel = viewModel()

            viewModel.newStory()

            assertEquals(StoryRequestState.Failed(noNetwork = false), viewModel.state.value.request)
            assertNull(viewModel.state.value.open)
        }

    @Test
    fun `a cancelled request runs on, is logged and lands in the archive without opening`() =
        runTest {
            fixture.client = FakeAiClient(delayMillis = 5_000)
            val viewModel = viewModel()
            viewModel.newStory()
            assertEquals(StoryRequestState.Waiting, viewModel.state.value.request)

            viewModel.cancelRequest()
            assertEquals(StoryRequestState.Idle, viewModel.state.value.request)
            advanceUntilIdle()

            assertNull(viewModel.state.value.open)
            assertEquals(StoryRequestState.Idle, viewModel.state.value.request)
            assertEquals(1, fixture.requestLog.records.size)
            assertEquals(1, requireNotNull(viewModel.state.value.overview).archive.size)
        }

    @Test
    fun `a story read from the archive while waiting stays open and keeps its reading time`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.close()
            val archived = requireNotNull(viewModel.state.value.overview).archive.single()
            fixture.client = FakeAiClient(delayMillis = 5_000)
            val waiting = viewModel()
            waiting.newStory()

            waiting.open(archived.id)
            later(30)
            advanceUntilIdle()

            assertEquals(
                archived.id,
                waiting.state.value.open
                    ?.story
                    ?.id,
            )
            assertEquals(2, requireNotNull(waiting.state.value.overview).archive.size)
            waiting.close()
            assertEquals(
                30_000L,
                fixture.readingLog.stored
                    .last()
                    .activeMillis,
            )
        }

    @Test
    fun `asking again while a cancelled request runs waits for that one`() =
        runTest {
            fixture.client = FakeAiClient(delayMillis = 5_000)
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.cancelRequest()

            viewModel.newStory()
            assertEquals(StoryRequestState.Waiting, viewModel.state.value.request)
            advanceUntilIdle()

            assertNotNull(viewModel.state.value.open)
            assertEquals(1, fixture.requestLog.records.size)
        }

    @Test
    fun `listening first hides the story and plays the first sentence`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.close()
            val id =
                requireNotNull(viewModel.state.value.overview)
                    .archive
                    .single()
                    .id
            speech.spoken.clear()

            viewModel.open(id, listen = true)

            val open = requireNotNull(viewModel.state.value.open)
            val listening = requireNotNull(open.listening)
            assertEquals(0, listening.current)
            assertEquals(open.story.story.sentences.size, listening.sentenceCount)
            assertEquals(
                listOf(
                    open.story.story.sentences[0]
                        .text,
                ),
                speech.spoken.map { it.first },
            )
            assertEquals(listOf(SpeechRate.NORMAL), speech.rates)
            assertTrue(
                fixture.readingLog.stored
                    .last()
                    .listenedFirst,
            )
            assertNull(
                fixture.readingLog.stored
                    .last()
                    .revealedAfterSentences,
            )
        }

    @Test
    fun `next, back, again and the slower rate play the sentences`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.startListening()
            val sentences =
                requireNotNull(viewModel.state.value.open)
                    .story.story.sentences
                    .map { it.text }

            viewModel.nextSentence()
            viewModel.toggleSlow()
            viewModel.repeatSentence()
            viewModel.previousSentence()
            viewModel.previousSentence()

            assertEquals(
                listOf(
                    sentences[0],
                    sentences[1],
                    sentences[1],
                    sentences[0],
                    sentences[0],
                ),
                speech.spoken.map {
                    it.first
                },
            )
            assertEquals(
                listOf(SpeechRate.NORMAL, SpeechRate.NORMAL, SpeechRate.SLOW, SpeechRate.SLOW, SpeechRate.SLOW),
                speech.rates,
            )
            val listening =
                requireNotNull(
                    viewModel.state.value.open
                        ?.listening,
                )
            assertEquals(0, listening.current)
            assertEquals(2, listening.heardCount)
            // Playing in "Erst hören" is no "Vorlese-Aufruf" (I11.2).
            assertEquals(
                0,
                fixture.readingLog.stored
                    .single()
                    .readAlouds,
            )
        }

    @Test
    fun `revealing shows the text and keeps after how many sentences, once per opening`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.startListening()
            viewModel.nextSentence()
            viewModel.nextSentence()

            viewModel.reveal()
            viewModel.startListening()
            viewModel.reveal()

            assertNull(
                viewModel.state.value.open
                    ?.listening,
            )
            val reading = fixture.readingLog.stored.single()
            assertTrue(reading.listenedFirst)
            assertEquals(3, reading.revealedAfterSentences)
        }

    @Test
    fun `questions can be answered before revealing`() =
        runTest {
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.startListening()

            viewModel.answer(0, 0)

            val open = requireNotNull(viewModel.state.value.open)
            assertNotNull(open.listening)
            assertEquals(mapOf(0 to 0), open.answers)
            assertEquals(1, fixture.readingLog.answerList.size)
        }

    @Test
    fun `without sound nothing plays by itself, but the buttons still play`() =
        runTest {
            sound.setSoundOff(true)
            val viewModel = viewModel()
            viewModel.newStory()
            viewModel.startListening()

            assertNotNull(
                viewModel.state.value.open
                    ?.listening,
            )
            assertTrue(speech.spoken.isEmpty())

            viewModel.repeatSentence()
            assertEquals(1, speech.spoken.size)
        }

    @Test
    fun `without a voice listening is not started and the reason is known`() =
        runTest {
            speech.availability = SpeechAvailability.MISSING_DATA
            val viewModel = viewModel()
            viewModel.refresh()
            assertEquals(SpeechAvailability.MISSING_DATA, viewModel.state.value.speech)
            viewModel.newStory()

            viewModel.startListening()

            assertNull(
                viewModel.state.value.open
                    ?.listening,
            )
            assertFalse(
                fixture.readingLog.stored
                    .single()
                    .listenedFirst,
            )
        }
}
