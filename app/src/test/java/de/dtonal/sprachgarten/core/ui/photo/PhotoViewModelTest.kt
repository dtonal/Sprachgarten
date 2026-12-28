package de.dtonal.sprachgarten.core.ui.photo

import android.net.Uri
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
import de.dtonal.sprachgarten.core.data.content.PhotoLessonBlock
import de.dtonal.sprachgarten.core.data.content.PhotoLessonService
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.data.photo.CameraTarget
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.core.data.photo.PhotoNotice
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.data.photo.PixelSize
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.Photo
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.CompletableDeferred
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.Duration
import java.time.Instant

/** The area "Foto" with the fake (doc-13 P1 steps 1 to 5, P8, P9.2, P9.3). Robolectric for [Uri]. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
internal class PhotoViewModelTest {
    private val now = Instant.parse("2026-12-28T09:00:00Z")
    private val clock = MutableClock(now)
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()
    private val archive = InMemoryPhotoLessonArchive()
    private val keyStore = InMemoryApiKeyStore("sk-test")
    private var online = true
    private val photos = FakePhotoStore()
    private val notice = FakeNotice()
    private val answers = ArrayDeque<String>()
    private var delayMillis = 0L
    private var client = FakeAiClient()

    init {
        AiEs.known.forEach { progress.stored[it] = EntryProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now)) }
        AiEs.unlocked.forEach {
            units.stored[it] =
                UnitProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now), now.minus(Duration.ofDays(9)))
        }
    }

    /** `casas` read on the photo, in the lexicon. */
    private val market =
        Photo.answer(
            words = listOf(Photo.photoWord("casa", gender = "f", meaning = "das Haus", form = "casas")),
            scene = "Ein Möbelmarkt",
        )

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun viewModel(): PhotoViewModel {
        client =
            FakeAiClient(
                content = { request -> answers.removeFirstOrNull() ?: FakeAiClient.sampleContent(request) },
                delayMillis = delayMillis,
            )
        val service =
            PhotoLessonService(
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
                vocabulary = TrainingVocabulary { TrainingWords(emptyMap(), emptyList()) },
                entryProgress = progress,
                unitProgress = units,
                archive = archive,
                requestLog = InMemoryAiRequestLog(),
                lessonLog = InMemoryPhotoLessonLog(),
                holds = FakeHolds(),
                wordLists = FakePhotoWordLists(),
                reports = InMemoryReadingLog(),
                languages = LanguageModules(setOf(SpanishLanguageModule)),
                sessionRules = SessionRules.DEFAULT,
                rules = PhotoLessonRules.DEFAULT,
                clock = clock,
            )
        return PhotoViewModel(service, photos, notice).apply { refresh() }
    }

    /** A view model with the notice confirmed and a photo from the gallery in the preview. */
    private fun withPreview(): Pair<PhotoViewModel, PendingPhoto> {
        notice.confirmed = true
        val viewModel = viewModel()
        viewModel.choose(PhotoSource.GALLERY)
        viewModel.launched()
        viewModel.picked(Uri.parse("content://media/picked/1"))
        val preview = viewModel.state.value.step as PhotoStep.Preview
        return viewModel to preview.photo
    }

    @Test
    fun `before the first photo the notice comes once, then the camera opens with a target in the cache`() =
        runTest {
            val viewModel = viewModel()

            viewModel.choose(PhotoSource.CAMERA)
            assertTrue(viewModel.state.value.notice)
            assertNull("Nothing opens before Verstanden", viewModel.state.value.launch)

            viewModel.acknowledgeNotice()
            val launch = viewModel.state.value.launch as PhotoLaunch.Camera
            assertFalse(viewModel.state.value.notice)
            assertTrue(notice.confirmed)
            assertEquals(photos.targets.single(), launch.target)
            viewModel.launched()
            assertNull(viewModel.state.value.launch)

            // The camera app is back with a photo: the original goes right after scaling.
            viewModel.captured(true)
            val preview = viewModel.state.value.step as PhotoStep.Preview
            assertEquals(listOf(launch.target), photos.prepared.map { it.second })
            assertTrue(launch.target in photos.discarded)
            assertTrue(photos.kept(preview.photo))

            // The second photo needs no notice.
            viewModel.again()
            viewModel.choose(PhotoSource.GALLERY)
            assertFalse(viewModel.state.value.notice)
            assertEquals(PhotoLaunch.Gallery, viewModel.state.value.launch)
        }

    @Test
    fun `closing the notice without Verstanden opens nothing and the notice comes again`() =
        runTest {
            val viewModel = viewModel()

            viewModel.choose(PhotoSource.GALLERY)
            viewModel.dismissNotice()

            assertNull(viewModel.state.value.launch)
            assertFalse(notice.confirmed)
            viewModel.choose(PhotoSource.GALLERY)
            assertTrue(viewModel.state.value.notice)
        }

    @Test
    fun `a camera that took no photo leaves nothing behind`() =
        runTest {
            notice.confirmed = true
            val viewModel = viewModel()
            viewModel.choose(PhotoSource.CAMERA)
            viewModel.launched()

            viewModel.captured(false)

            assertEquals(photos.targets, photos.discarded)
            assertEquals(PhotoStep.Choose, viewModel.state.value.step)
        }

    @Test
    fun `a photo that cannot be read is pointed out`() =
        runTest {
            notice.confirmed = true
            photos.readable = false
            val viewModel = viewModel()
            viewModel.choose(PhotoSource.GALLERY)
            viewModel.picked(Uri.parse("content://media/picked/1"))

            assertEquals(PhotoStep.Problem(PhotoProblem.UNREADABLE), viewModel.state.value.step)
        }

    @Test
    fun `only Senden sends, the lesson lands unopened in the archive and the photo goes`() =
        runTest {
            answers += market
            val (viewModel, photo) = withPreview()
            assertTrue(archive.latest("es").isEmpty())

            viewModel.send()

            val done = viewModel.state.value.step as PhotoStep.Done
            assertEquals("Ein Möbelmarkt", done.lesson.scene)
            assertEquals(listOf(done.lesson), archive.latest("es"))
            assertNull(done.lesson.openedAt)
            assertFalse(photos.kept(photo))
            assertEquals(listOf(photo.image), client.requests.map { it.image })
        }

    @Test
    fun `Anderes Foto deletes the photo without sending it`() =
        runTest {
            val (viewModel, photo) = withPreview()

            viewModel.again()

            assertEquals(PhotoStep.Choose, viewModel.state.value.step)
            assertFalse(photos.kept(photo))
            assertTrue(archive.latest("es").isEmpty())
        }

    @Test
    fun `leaving the area deletes a photo still waiting in the preview`() =
        runTest {
            val (viewModel, photo) = withPreview()

            viewModel.leave()

            assertEquals(PhotoStep.Choose, viewModel.state.value.step)
            assertFalse(photos.kept(photo))
        }

    @Test
    fun `nothing found and an unsuitable photo end without retry and delete the photo`() =
        runTest {
            keyStore.save("fake-photo-nothing")
            val (first, firstPhoto) = withPreview()
            first.send()
            assertEquals(PhotoStep.Problem(PhotoProblem.NOTHING_FOUND), first.state.value.step)
            assertFalse(photos.kept(firstPhoto))

            keyStore.save("fake-photo-unsuitable")
            val (second, secondPhoto) = withPreview()
            second.send()
            assertEquals(PhotoStep.Problem(PhotoProblem.UNSUITABLE), second.state.value.step)
            assertFalse(photos.kept(secondPhoto))
            assertFalse(PhotoProblem.UNSUITABLE.retry)
        }

    @Test
    fun `after a service error the photo stays for Nochmal versuchen`() =
        runTest {
            keyStore.save("fake-500")
            val (viewModel, photo) = withPreview()

            viewModel.send()
            assertEquals(PhotoStep.Problem(PhotoProblem.SERVICE_FAILED, photo), viewModel.state.value.step)
            assertTrue(photos.kept(photo))

            keyStore.save("sk-test")
            answers += market
            viewModel.send()
            assertTrue(viewModel.state.value.step is PhotoStep.Done)
            assertFalse(photos.kept(photo))
        }

    @Test
    fun `a lost connection and an answer that stays invalid can be retried`() =
        runTest {
            keyStore.save("fake-offline")
            val (offline, offlinePhoto) = withPreview()
            offline.send()
            assertEquals(PhotoStep.Problem(PhotoProblem.NO_CONNECTION, offlinePhoto), offline.state.value.step)

            keyStore.save(FakeAiClient.ERROR_INVALID_JSON)
            val (invalid, invalidPhoto) = withPreview()
            invalid.send()
            assertEquals(PhotoStep.Problem(PhotoProblem.INVALID_ANSWER, invalidPhoto), invalid.state.value.step)
            assertTrue(photos.kept(invalidPhoto))

            // Leaving gives the kept photo up.
            invalid.leave()
            assertFalse(photos.kept(invalidPhoto))
        }

    @Test
    fun `Abbrechen only stops waiting, the lesson still lands in the archive and the photo goes`() =
        runTest {
            delayMillis = 10_000
            answers += market
            val (viewModel, photo) = withPreview()

            viewModel.send()
            assertEquals(PhotoStep.Waiting, viewModel.state.value.step)
            advanceTimeBy(1_000)
            viewModel.cancel()
            assertEquals(PhotoStep.Choose, viewModel.state.value.step)
            assertTrue("The request still runs with the photo", photos.kept(photo))

            advanceUntilIdle()

            assertEquals(PhotoStep.Choose, viewModel.state.value.step)
            val lesson = archive.latest("es").single()
            assertNull(lesson.openedAt)
            assertFalse(photos.kept(photo))
        }

    @Test
    fun `without key, with a rejected key or without network nothing can be chosen`() =
        runTest {
            notice.confirmed = true
            keyStore.clear()
            val viewModel = viewModel()
            assertEquals(PhotoLessonBlock.NO_KEY, viewModel.state.value.block)
            viewModel.choose(PhotoSource.CAMERA)
            assertNull(viewModel.state.value.launch)
            assertTrue(photos.targets.isEmpty())

            keyStore.save("sk-test")
            online = false
            viewModel.onForeground()
            assertEquals(PhotoLessonBlock.NO_NETWORK, viewModel.state.value.block)

            // Back in the app with network: asked again.
            online = true
            viewModel.onForeground()
            assertNull(viewModel.state.value.block)

            keyStore.markRejected("sk-test")
            viewModel.refresh()
            assertEquals(PhotoLessonBlock.KEY_REJECTED, viewModel.state.value.block)
        }

    @Test
    fun `a rejected key during the request disables sending and keeps the photo until the area is left`() =
        runTest {
            keyStore.save("fake-401")
            val (viewModel, photo) = withPreview()

            viewModel.send()

            assertEquals(PhotoStep.Preview(photo), viewModel.state.value.step)
            assertEquals(PhotoLessonBlock.KEY_REJECTED, viewModel.state.value.block)
            assertTrue(photos.kept(photo))

            viewModel.leave()
            assertFalse(photos.kept(photo))
        }

    @Test
    fun `while the network is gone Nochmal versuchen sends nothing and the photo stays`() =
        runTest {
            keyStore.save("fake-offline")
            val (viewModel, photo) = withPreview()
            viewModel.send()
            // The network went away during the request; back in the app the block is known.
            online = false
            viewModel.onForeground()
            val problem = viewModel.state.value.step
            assertEquals(PhotoStep.Problem(PhotoProblem.NO_CONNECTION, photo), problem)
            assertEquals(PhotoLessonBlock.NO_NETWORK, viewModel.state.value.block)
            val sent = client.requests.size

            viewModel.send()

            assertEquals(problem, viewModel.state.value.step)
            assertEquals(sent, client.requests.size)
            assertTrue(photos.kept(photo))

            // Back online: the same photo goes.
            online = true
            keyStore.save("sk-test")
            answers += market
            viewModel.onForeground()
            viewModel.send()
            assertTrue(viewModel.state.value.step is PhotoStep.Done)
            assertFalse(photos.kept(photo))
        }

    @Test
    fun `a photo still being prepared when the area is left is deleted and not shown`() =
        runTest {
            notice.confirmed = true
            val viewModel = viewModel()
            photos.gate = CompletableDeferred()
            viewModel.choose(PhotoSource.GALLERY)
            viewModel.picked(Uri.parse("content://media/picked/1"))
            assertEquals(PhotoStep.Preparing, viewModel.state.value.step)

            viewModel.leave()
            photos.gate?.complete(Unit)

            assertEquals(PhotoStep.Choose, viewModel.state.value.step)
            assertEquals(1, photos.prepared.size)
            assertTrue(photos.keptNone())
        }

    private class FakeNotice : PhotoNotice {
        var confirmed = false

        override fun acknowledged() = confirmed

        override fun acknowledge() {
            confirmed = true
        }
    }

    /** Photos in memory: which ones were prepared, kept and deleted. */
    private class FakePhotoStore : PhotoStore {
        val targets = mutableListOf<CameraTarget>()
        val discarded = mutableListOf<CameraTarget>()
        val prepared = mutableListOf<Pair<Uri, CameraTarget?>>()
        private val keptPhotos = mutableListOf<PendingPhoto>()
        private val all = mutableListOf<PendingPhoto>()
        var readable = true

        /** If set, [prepare] waits for it, like a large photo. */
        var gate: CompletableDeferred<Unit>? = null

        fun kept(photo: PendingPhoto) = photo in keptPhotos

        fun keptNone() = keptPhotos.isEmpty()

        override suspend fun newCameraTarget(): CameraTarget {
            val n = targets.size + 1
            return CameraTarget(File("capture-$n.jpg"), Uri.parse("content://app/capture/$n")).also { targets += it }
        }

        override suspend fun prepare(
            source: Uri,
            target: CameraTarget?,
            maxEdgePx: Int,
        ): PendingPhoto? {
            prepared += source to target
            gate?.await()
            target?.let { discarded += it }
            if (!readable) return null
            val n = all.size + 1
            val photo = PendingPhoto(File("prepared-$n.jpg"), AiImage(byteArrayOf(n.toByte())), PixelSize(4, 3))
            all += photo
            keptPhotos += photo
            return photo
        }

        override suspend fun delete(photo: PendingPhoto) {
            keptPhotos -= photo
        }

        override suspend fun discard(target: CameraTarget) {
            if (target !in discarded) discarded += target
        }

        override suspend fun clear() {
            keptPhotos.clear()
        }
    }
}
