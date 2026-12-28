package de.dtonal.sprachgarten.core.ui.photo

import de.dtonal.sprachgarten.core.ai.AiImage
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.data.content.FakePhotoWordLists
import de.dtonal.sprachgarten.core.data.content.InMemoryAiRequestLog
import de.dtonal.sprachgarten.core.data.content.InMemoryPhotoLessonArchive
import de.dtonal.sprachgarten.core.data.content.InMemoryPhotoLessonLog
import de.dtonal.sprachgarten.core.data.content.InMemoryReadingLog
import de.dtonal.sprachgarten.core.data.content.PhotoLessonResult
import de.dtonal.sprachgarten.core.data.content.PhotoLessonService
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.Photo
import de.dtonal.sprachgarten.core.learner.PhotoWordMatch
import de.dtonal.sprachgarten.core.learner.WordInfo
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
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

/** The list and the result of photo lessons (doc-13 P1 step 6, P3.3, P4, P6.2, P7.3, P11). */
@OptIn(ExperimentalCoroutinesApi::class)
internal class PhotoLessonsViewModelTest {
    private val now = Instant.parse("2026-12-28T09:00:00Z")
    private val clock = MutableClock(now)
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()
    private val archive = InMemoryPhotoLessonArchive()
    private val lessonLog = InMemoryPhotoLessonLog()
    private val personal = mutableMapOf<String, PersonalWord>()
    private val wordLists = FakePhotoWordLists()
    private val speech = FakeSpeechOutput()
    private var online = true
    private val answers = ArrayDeque<String>()

    init {
        AiEs.known.forEach { progress.stored[it] = EntryProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now)) }
        AiEs.unlocked.forEach {
            units.stored[it] =
                UnitProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now), now.minus(Duration.ofDays(9)))
        }
    }

    /** 0 waiter (new), 1 house (known), 2 table (not in the lexicon). */
    private val cafe =
        Photo.answer(
            words =
                listOf(
                    Photo.photoWord("camarero", gender = "m", meaning = "der Kellner"),
                    Photo.photoWord("casa", gender = "f", meaning = "das Haus"),
                    Photo.photoWord("mesa", gender = "f", meaning = "der Tisch"),
                ),
            texts = listOf(Photo.text("El camarero", translation = "Der Kellner")),
            sentences = listOf(Photo.sentence("mesa", "La [[mesa]] es roja.", fromPhoto = true)),
            scene = "Ein Café",
        )

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private val service =
        PhotoLessonService(
            ai =
                AiService(
                    FakeAiClient(content = { request ->
                        answers.removeFirstOrNull()
                            ?: FakeAiClient.sampleContent(request)
                    }),
                    InMemoryApiKeyStore("sk-test"),
                    AiRequestQuota(InMemoryQuotaStore(), clock, SessionRules.DEFAULT.dayStartHour, AiLimits()),
                    Dispatchers.Unconfined,
                ),
            network = { online },
            prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
            lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables),
            vocabulary = TrainingVocabulary { TrainingWords(personal, wordLists.reserved) },
            entryProgress = progress,
            unitProgress = units,
            archive = archive,
            requestLog = InMemoryAiRequestLog(),
            lessonLog = lessonLog,
            holds = FakeHolds(),
            wordLists = wordLists,
            reports = InMemoryReadingLog(),
            languages = LanguageModules(setOf(SpanishLanguageModule)),
            sessionRules = SessionRules.DEFAULT,
            rules = PhotoLessonRules.DEFAULT,
            clock = clock,
        )

    private fun viewModel() = PhotoLessonsViewModel(service, speech, LanguageModules(setOf(SpanishLanguageModule)))

    private suspend fun sendCafe(): String {
        answers += cafe
        return (service.send("es-ES", AiImage(byteArrayOf(1))) as PhotoLessonResult.Ready).lesson.id
    }

    @Test
    fun `the list shows the archive without network and opens a result`() =
        runTest {
            val id = sendCafe()
            online = false
            val model = viewModel()

            model.refresh()
            assertEquals(
                listOf(id),
                model.state.value.lessons
                    ?.map { it.id },
            )
            assertNull(
                model.state.value.lessons!!
                    .single()
                    .openedAt,
            )

            model.open(id)
            val open = model.state.value.open
            assertNotNull(open)
            assertEquals(setOf(0), open!!.selection.reserve)
            assertEquals(setOf(2), open.selection.collect)
            assertNotNull(
                "Opened now",
                model.state.value.lessons!!
                    .single()
                    .openedAt,
            )
        }

    @Test
    fun `ticks change nothing until later takes them over`() =
        runTest {
            val id = sendCafe()
            val model = viewModel()
            model.open(id)

            model.setCollect(2, false)
            model.setPractised(1, false)
            assertTrue("Nothing reserved yet", wordLists.reserved.isEmpty())
            assertTrue(lessonLog.stored.isEmpty())

            model.later()

            assertNull(model.state.value.open)
            assertEquals(PhotoLessonsMessage.Taken(reserved = 1, collected = 0), model.state.value.message)
            assertEquals(listOf(AiEs.camarero.id), wordLists.reserved)
            assertTrue(wordLists.collected.isEmpty())
            assertEquals(setOf(1), archive.lesson(id)!!.excluded)
            assertEquals(1, lessonLog.stored.size)

            model.open(id)
            val again = model.state.value.open!!
            assertFalse("Not practised last time", 1 in again.selection.practised)
            assertTrue(
                "Reserved, keeps its place",
                again.opened.review.entries
                    .getValue(AiEs.camarero.id)
                    .reserved,
            )
        }

    @Test
    fun `starting the exercises takes over the same way and asks for the practice`() =
        runTest {
            val id = sendCafe()
            val model = viewModel()
            model.open(id)

            model.startPractice()

            assertNull(model.state.value.message)
            assertEquals(id, model.state.value.practice)
            model.practiceShown()
            assertNull(model.state.value.practice)
            val finding = wordLists.collected.single()
            assertEquals("mesa", finding.lemma)
            assertEquals("The sentence of the lesson goes along", "La [[mesa]] es roja.", finding.example?.text)
        }

    @Test
    fun `closing the result takes nothing over`() =
        runTest {
            val id = sendCafe()
            val model = viewModel()
            model.open(id)

            model.close()

            assertNull(model.state.value.open)
            assertTrue(wordLists.reserved.isEmpty())
            assertTrue(lessonLog.stored.isEmpty())
        }

    @Test
    fun `an own word is asked for with the lesson sentence and found after saving`() =
        runTest {
            val id = sendCafe()
            val model = viewModel()
            model.open(id)
            model.setReserve(0, false)

            model.takeOverOwnWord(2)
            val request = model.state.value.ownWord!!
            assertEquals("mesa", request.lemma)
            assertEquals(PartOfSpeech.NOUN, request.partOfSpeech)
            assertEquals(Gender.FEMININE, request.gender)
            assertEquals("La [[mesa]] es roja.", request.sentence?.text)
            model.ownWordShown()
            assertNull(model.state.value.ownWord)

            // Saving the form reserves the own word (doc-3 E20) and reports its id.
            personal[OWN] = PersonalWord("mesa", PartOfSpeech.NOUN, listOf("der Tisch"), gender = Gender.FEMININE)
            wordLists.reserved += OWN
            model.ownWordSaved(request.lessonId, request.number, OWN)
            model.refresh()

            val open = model.state.value.open!!
            assertEquals(
                PhotoWordMatch.Found(OWN),
                open.opened.lesson.words[2]
                    .match,
            )
            assertTrue(open.opened.review.ownWord(2))
            assertFalse("The untick stays", 0 in open.selection.reserve)
            assertTrue(2 in open.selection.reserve)
            assertEquals(Triple("mesa", PartOfSpeech.NOUN, OWN), wordLists.links.single())
        }

    @Test
    fun `texts show their translation, are read aloud and words can be tapped`() =
        runTest {
            val id = sendCafe()
            val model = viewModel()
            model.open(id)

            model.toggleTranslation(0)
            assertEquals(
                setOf(0),
                model.state.value.open!!
                    .translations,
            )
            model.toggleTranslation(0)
            assertTrue(
                model.state.value.open!!
                    .translations
                    .isEmpty(),
            )

            model.readAloud(0)
            assertEquals("El camarero", speech.spoken.single().first)

            model.tapWord(0, 1)
            val info =
                model.state.value.open!!
                    .selected!!
                    .info
            assertTrue(info is WordInfo.Lexicon && info.meaning == "der Kellner")
            model.dismissWord()
            assertNull(
                model.state.value.open!!
                    .selected,
            )
        }

    @Test
    fun `a lesson that no longer passes the check is removed with a note`() =
        runTest {
            val broken = archive.add("es", "Kaputt", "{}", 1, now)
            val model = viewModel()

            model.open(broken.id)

            assertNull(model.state.value.open)
            assertEquals(PhotoLessonsMessage.Removed, model.state.value.message)
            assertTrue(
                model.state.value.lessons!!
                    .isEmpty(),
            )
        }

    private companion object {
        const val OWN = "personal:es:mesa"
    }
}
