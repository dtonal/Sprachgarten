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
import de.dtonal.sprachgarten.core.data.content.FakePhotoWordLists
import de.dtonal.sprachgarten.core.data.content.InMemoryAiRequestLog
import de.dtonal.sprachgarten.core.data.content.InMemoryPhotoLessonArchive
import de.dtonal.sprachgarten.core.data.content.InMemoryPhotoLessonLog
import de.dtonal.sprachgarten.core.data.content.InMemoryReadingLog
import de.dtonal.sprachgarten.core.data.content.PhotoLessonService
import de.dtonal.sprachgarten.core.data.content.PhotoPracticeSummary
import de.dtonal.sprachgarten.core.data.learner.AiReportKind
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.Photo
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import de.dtonal.sprachgarten.core.session.PhotoTask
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.Duration
import java.time.Instant

/** A practice of a photo lesson on screen (doc-13 P7, P7.3, P7.4, P10.4). */
@OptIn(ExperimentalCoroutinesApi::class)
internal class PhotoPracticeViewModelTest {
    private val now = Instant.parse("2026-12-28T09:00:00Z")
    private val clock = MutableClock(now)
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()
    private val archive = InMemoryPhotoLessonArchive()
    private val lessonLog = InMemoryPhotoLessonLog()
    private val reports = InMemoryReadingLog()
    private val wordLists = FakePhotoWordLists()
    private val speech = FakeSpeechOutput()
    private val sound = SoundSetting()
    private val answers = ArrayDeque<String>()

    init {
        AiEs.known.forEach { progress.stored[it] = EntryProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now)) }
        AiEs.unlocked.forEach {
            units.stored[it] =
                UnitProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now), now.minus(Duration.ofDays(9)))
        }
    }

    /** 0 waiter (new), 1 house (known), 2 table (not in the lexicon, with a sentence). */
    private val cafe =
        Photo.answer(
            words =
                listOf(
                    Photo.photoWord("camarero", gender = "m", meaning = "der Kellner"),
                    Photo.photoWord("casa", gender = "f", meaning = "das Haus"),
                    Photo.photoWord("mesa", gender = "f", meaning = "der Tisch"),
                ),
            sentences = listOf(Photo.sentence("mesa", "La [[mesa]] es roja.", fromPhoto = true)),
            scene = "Ein Café",
        )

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
            network = { false },
            prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
            lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables),
            vocabulary = TrainingVocabulary { TrainingWords(emptyMap(), wordLists.reserved) },
            entryProgress = progress,
            unitProgress = units,
            archive = archive,
            requestLog = InMemoryAiRequestLog(),
            lessonLog = lessonLog,
            holds = FakeHolds(),
            wordLists = wordLists,
            reports = reports,
            languages = LanguageModules(setOf(SpanishLanguageModule)),
            sessionRules = SessionRules.DEFAULT,
            rules = PhotoLessonRules.DEFAULT,
            clock = clock,
        )

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel() =
        PhotoPracticeViewModel(service, speech, sound, clock, LanguageModules(setOf(SpanishLanguageModule)))

    /** The cafe lesson in the archive, taken over with its first ticks (stored without network). */
    private suspend fun takenCafe(): String {
        val id = archive.add("es", "Ein Café", cafe, 1, now).id
        val opened = service.open("es-ES", id)!!
        service.take(opened, opened.initialSelection())
        return id
    }

    private val PhotoPracticeViewModel.question get() = state.value.step as PhotoPracticeStep.Question

    /** Answers the exercise shown right. */
    private fun PhotoPracticeViewModel.answerRight() {
        when (val task = question.task) {
            is PhotoTask.Recognize -> choose(task.correctOption)
            is PhotoTask.Recall -> submit(task.word)
            is PhotoTask.Sentence -> submit(task.sentence.form)
        }
    }

    @Test
    fun `the practice starts with recognizing, grades, logs, reads aloud and moves on`() =
        runTest {
            val id = takenCafe()
            val model = viewModel()

            model.start(id)
            assertEquals("Ein Café", model.state.value.scene)
            val first = model.question.task as PhotoTask.Recognize
            assertEquals(0, first.exercise.word)
            assertEquals("el camarero", first.word)
            clock.now = now.plusMillis(1500)

            model.choose(first.correctOption)

            assertEquals(
                AnswerResult.CORRECT,
                model.question.feedback!!
                    .grade.result,
            )
            val answer = lessonLog.answers(id).single()
            assertEquals(PhotoExerciseKind.RECOGNIZE, answer.kind)
            assertEquals(1500, answer.responseMillis)
            assertEquals(first.wordSpeech, speech.spoken.single().first)
            model.choose(first.correctOption)
            assertEquals("A second answer is ignored", 1, lessonLog.answers(id).size)

            model.next()
            assertEquals(1, model.question.task.exercise.word)
            assertNull(model.question.feedback)
            assertTrue("No learning progress", progress.log.isEmpty())
        }

    @Test
    fun `with the sound off nothing is read aloud by itself`() =
        runTest {
            val id = takenCafe()
            sound.setSoundOff(true)
            val model = viewModel()
            model.start(id)

            model.answerRight()

            assertTrue(speech.spoken.isEmpty())
            model.readAloud()
            assertEquals(1, speech.spoken.size)
        }

    @Test
    fun `the end shows the line without points and the next start begins from the beginning`() =
        runTest {
            val id = takenCafe()
            val model = viewModel()
            model.start(id)
            model.question.task.let { first ->
                model.choose(
                    (first as PhotoTask.Recognize).options.first {
                        it !=
                            first.correctOption
                    },
                )
            }
            model.next()
            while (model.state.value.step is PhotoPracticeStep.Question) {
                model.answerRight()
                model.next()
            }

            assertEquals(PhotoPracticeStep.Finished(PhotoPracticeSummary(3, 1, 1)), model.state.value.step)
            val logged = lessonLog.answers(id)
            assertEquals("Three words, a sentence, a retry", 8, logged.size)
            assertEquals(AnswerResult.WRONG, logged.first().result)

            model.close()
            assertNull(model.state.value.lessonId)
            model.start(id)
            assertEquals(0, model.question.task.exercise.word)
            assertTrue(model.question.task is PhotoTask.Recognize)
        }

    @Test
    fun `a reported word does not come again, a reported sentence goes alone`() =
        runTest {
            val id = takenCafe()
            val model = viewModel()
            model.start(id)
            val seen = mutableListOf<PhotoTask>()
            while (model.state.value.step is PhotoPracticeStep.Question) {
                val task = model.question.task
                seen += task
                model.answerRight()
                if (task is PhotoTask.Sentence) model.report(AiReportReason.TRANSLATION_WRONG)
                if (task.exercise.word == 0 &&
                    task is PhotoTask.Recognize
                ) {
                    model.report(AiReportReason.WORD_MISRECOGNIZED)
                }
                if (model.question.feedback!!.reported) {
                    model.report(AiReportReason.OTHER)
                }
                model.next()
            }

            assertEquals("The waiter comes only once", 1, seen.count { it.exercise.word == 0 })
            assertEquals(
                listOf(AiReportKind.PHOTO_WORD, AiReportKind.PHOTO_SENTENCE),
                reports.reportList.map { it.kind },
            )
            assertTrue("Its reservation is taken back", wordLists.reserved.isEmpty())
            assertEquals(PhotoPracticeStep.Finished(PhotoPracticeSummary(2, 0, 1)), model.state.value.step)
            assertTrue(archive.lesson(id)!!.reportedSentences.contains(2))
        }

    @Test
    fun `a lesson that is gone says so`() =
        runTest {
            val model = viewModel()

            model.start("missing")

            assertEquals(PhotoPracticeStep.Gone, model.state.value.step)
            assertEquals("missing", model.state.value.lessonId)
        }
}
