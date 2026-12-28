package de.dtonal.sprachgarten.core.data.content

import android.net.Uri
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiImage
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.data.learner.AiReadingRequestDetails
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.photo.CameraTarget
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.data.photo.PixelSize
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.ReadingAnswerCounts
import de.dtonal.sprachgarten.core.learner.ReadingAnswers
import de.dtonal.sprachgarten.core.learner.ReadingPart
import de.dtonal.sprachgarten.core.learner.ReadingRejection
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.learner.ReadingSource
import de.dtonal.sprachgarten.core.learner.ReadingStatus
import de.dtonal.sprachgarten.core.learner.ReadingTakeovers
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.Duration
import java.time.Instant

/**
 * The way from an image or a pasted text to a stored reading text, with the fake (doc-15 T2, T3, T7,
 * T8, T9.1). Robolectric only for [Uri] in [TextReadingService.prepareImage].
 */
@RunWith(RobolectricTestRunner::class)
internal class TextReadingServiceTest {
    private val now = Instant.parse("2026-12-28T09:00:00Z")
    private val clock = MutableClock(now)
    private val lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables)
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()
    private val archive = InMemoryReadingTextArchive()
    private val requestLog = InMemoryAiRequestLog()
    private val keyStore = InMemoryApiKeyStore("sk-test")
    private val quotaStore = InMemoryQuotaStore()
    private val photos = FakePhotoStore()
    private var online = true
    private val photo = PendingPhoto(File("prepared-1.jpg"), AiImage(byteArrayOf(1, 2, 3)), PixelSize(4, 3))

    /** Scripted answers, one per request; the fake's sample reading text when empty. */
    private val answers = ArrayDeque<String>()
    private var client = client()

    private fun client(delayMillis: Long = 0) =
        FakeAiClient(
            content = { request -> answers.removeFirstOrNull() ?: FakeAiClient.sampleContent(request) },
            delayMillis = delayMillis,
        )

    init {
        AiEs.known.forEach { progress.stored[it] = EntryProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now)) }
        AiEs.unlocked.forEach {
            units.stored[it] =
                UnitProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now), now.minus(Duration.ofDays(9)))
        }
    }

    private fun service(rules: ReadingRules = ReadingRules.DEFAULT) =
        TextReadingService(
            ai =
                AiService(
                    client,
                    keyStore,
                    AiRequestQuota(
                        quotaStore,
                        clock,
                        SessionRules.DEFAULT.dayStartHour,
                        AiLimits(dailyRequestLimit = 3),
                    ),
                    Dispatchers.Unconfined,
                ),
            network = { online },
            prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
            lexicon = lexicon,
            entryProgress = progress,
            unitProgress = units,
            archive = archive,
            requestLog = requestLog,
            photos = photos,
            languages = LanguageModules(setOf(SpanishLanguageModule)),
            sessionRules = SessionRules.DEFAULT,
            rules = rules,
            clock = clock,
        )

    @Test
    fun `an image goes with limits and unlocked units and becomes an unopened text in the archive`() =
        runTest {
            val result = service().sendImage("es-ES", photo)

            val text = (result as TextReadingResult.Ready).text
            assertEquals("Schild vor einem Café", text.title)
            assertEquals(ReadingSource.IMAGE, text.source)
            assertEquals(FakeAiClient.SAMPLE_TEXT_READING, text.answer)
            assertNull(text.openedAt)
            assertEquals(listOf(text), archive.stored)

            val request = client.requests.single()
            assertEquals(AiRequestKind.TEXT_READING, request.kind)
            assertEquals(photo.image, request.image)
            assertEquals(ReadingRules.DEFAULT.readingMaxOutputTokens, request.maxOutputTokens)
            val input = Json.parseToJsonElement(request.input).jsonObject
            assertEquals("image", input.getValue("source").jsonPrimitive.content)
            assertEquals("40", input.getValue("maxSentences").jsonPrimitive.content)
            assertEquals(
                AiEs.unlocked.toSet(),
                input
                    .getValue("unlockedUnits")
                    .jsonArray
                    .map {
                        it.jsonObject
                            .getValue("id")
                            .jsonPrimitive.content
                    }.toSet(),
            )
            assertFalse("No known words go out (T2.1)", "knownWords" in input)
            assertFalse("text" in input)

            assertTrue("The image is deleted after the text (T6.3)", photos.deleted(photo))
        }

    @Test
    fun `the request log gets the counts of T9_1 without text`() =
        runTest {
            val text = (service().sendImage("es-ES", photo) as TextReadingResult.Ready).text

            val record = requestLog.records.single()
            assertEquals(text.requestId, record.id)
            assertEquals(AiRequestKind.TEXT_READING, record.kind)
            assertEquals(AiRequestOccasion.ON_DEMAND, record.occasion)
            assertEquals(AiRequestOutcome.SUCCESS, record.outcome)
            assertEquals("es", record.language)
            assertEquals(FakeAiClient.MODEL, record.model)
            assertEquals(AiPrompts.PROMPT_VERSION, record.promptVersion)
            assertEquals(4, record.delivered)
            assertEquals(4, record.accepted)
            assertEquals(
                AiReadingRequestDetails(
                    source = ReadingSource.IMAGE,
                    status = ReadingStatus.OK,
                    truncated = false,
                    delivered = ReadingAnswerCounts(sentences = 4, notes = 2, glossaryWords = 1),
                    acceptedSentences = 4,
                    acceptedNotes = 2,
                    acceptedGlossaryWords = 1,
                    // [Name] in the text and in the translation.
                    placeholders = 2,
                    pastedChars = null,
                    pastedReplacements = null,
                ),
                record.reading,
            )
            assertNull(record.photo)
        }

    @Test
    fun `a pasted text goes after the replacement without image and logs its length and replacements`() =
        runTest {
            val pasted = "  Escribe a ana@example.org o llama al 612 345 678. [Telefon] está libre.  "

            val text = (service().sendText("es-ES", pasted) as TextReadingResult.Ready).text

            assertEquals(ReadingSource.TEXT, text.source)
            val request = client.requests.single()
            assertNull(request.image)
            val sent =
                Json
                    .parseToJsonElement(request.input)
                    .jsonObject
                    .getValue("text")
                    .jsonPrimitive.content
            assertEquals("Escribe a [E-Mail] o llama al [Telefon]. [Telefon] está libre.", sent)
            assertEquals(
                "text",
                Json
                    .parseToJsonElement(request.input)
                    .jsonObject
                    .getValue("source")
                    .jsonPrimitive.content,
            )
            val details = requestLog.records.single().reading!!
            assertEquals(ReadingSource.TEXT, details.source)
            assertEquals(sent.length, details.pastedChars)
            // Two replaced now, one already shown in the field before.
            assertEquals(3, details.pastedReplacements)
            assertFalse("The raw text is never stored (T6.3)", text.answer.contains("example.org"))
        }

    @Test
    fun `a pasted text longer than the limit is not sent`() =
        runTest {
            val result = service(ReadingRules(readingMaxPastedChars = 10)).sendText("es-ES", "Hola, ¿qué tal estás?")

            assertEquals(TextReadingResult.TooLong(chars = 21, maxChars = 10), result)
            assertTrue(result.keepsInput)
            assertEquals(emptyList<Any>(), client.requests)
            assertEquals(emptyList<Any>(), requestLog.records)
        }

    @Test
    fun `the limit counts the text after the replacement`() =
        runTest {
            // 27 characters raw, 14 with the placeholder: within a limit of 20.
            val result =
                service(
                    ReadingRules(readingMaxPastedChars = 20),
                ).sendText("es-ES", "Mail: ana.lopez@example.org")

            assertTrue(result is TextReadingResult.Ready)
        }

    @Test
    fun `an answer that does not fit is retried once automatically`() =
        runTest {
            answers += "{\"formatVersion\":1,\"status\":\"ok\"}"

            val result = service().sendImage("es-ES", photo)

            assertTrue(result is TextReadingResult.Ready)
            assertEquals(2, client.requests.size)
            assertEquals(
                listOf(
                    AiRequestOccasion.ON_DEMAND to AiRequestOutcome.INVALID_FORMAT,
                    AiRequestOccasion.AUTO_RETRY to AiRequestOutcome.SUCCESS,
                ),
                requestLog.records.map { it.occasion to it.outcome },
            )
            val invalid = requestLog.records.first().reading!!
            assertEquals(AiReadingRequestDetails(source = ReadingSource.IMAGE, status = null), invalid)
            assertEquals((result as TextReadingResult.Ready).text.requestId, requestLog.records.last().id)
        }

    @Test
    fun `after the retry fails too, the image stays for Nochmal versuchen`() =
        runTest {
            answers += listOf("kein JSON", "{\"formatVersion\":2}")

            val result = service().sendImage("es-ES", photo)

            assertEquals(TextReadingResult.InvalidAnswer, result)
            assertTrue(result.retry)
            assertEquals(2, client.requests.size)
            assertTrue(requestLog.records.all { it.outcome == AiRequestOutcome.INVALID_FORMAT })
            assertEquals(emptyList<ArchivedReadingText>(), archive.stored)
            assertFalse("Kept for the retry", photos.deleted(photo))
        }

    @Test
    fun `a cut off answer is retried automatically like one that does not fit`() =
        runTest {
            keyStore.save("fake-cut-off")

            val result = service().sendImage("es-ES", photo)

            assertEquals(TextReadingResult.InvalidAnswer, result)
            assertEquals(
                listOf(AiRequestOccasion.ON_DEMAND, AiRequestOccasion.AUTO_RETRY),
                requestLog.records.map { it.occasion },
            )
            assertTrue(requestLog.records.all { it.outcome == AiRequestOutcome.INVALID_FORMAT })
        }

    @Test
    fun `the number of automatic retries is configurable`() =
        runTest {
            answers += listOf("a", "b", "c")

            val result = service(ReadingRules(readingAutoRetries = 0)).sendImage("es-ES", photo)

            assertEquals(TextReadingResult.InvalidAnswer, result)
            assertEquals(1, client.requests.size)
        }

    @Test
    fun `nothing_found and unsuitable store nothing, are not retried and delete the image`() =
        runTest {
            mapOf(
                "fake-reading-nothing" to TextReadingResult.NothingFound,
                "fake-reading-unsuitable" to TextReadingResult.Unsuitable,
            ).forEach { (key, expected) ->
                keyStore.save(key)
                val image = PendingPhoto(File("$key.jpg"), AiImage(byteArrayOf(4)), PixelSize(1, 1))

                val result = service().sendImage("es-ES", image)

                assertEquals(key, expected, result)
                assertFalse(result.keepsInput)
                assertTrue(key, photos.deleted(image))
            }
            assertEquals(2, client.requests.size)
            assertEquals(emptyList<ArchivedReadingText>(), archive.stored)
            assertEquals(
                listOf(ReadingStatus.NOTHING_FOUND, ReadingStatus.UNSUITABLE),
                requestLog.records.map { it.reading?.status },
            )
        }

    @Test
    fun `an answer without any sentence that passes is shown like nothing_found and its rejections are logged`() =
        runTest {
            answers +=
                ReadingAnswers.answer(
                    listOf(ReadingAnswers.paragraph(ReadingAnswers.sentence("Hola.", translation = " "))),
                )

            val result = service().sendText("es-ES", "Hola.")

            assertEquals(TextReadingResult.NoSentences, result)
            assertEquals(1, client.requests.size)
            val details = requestLog.records.single().reading!!
            assertEquals(ReadingStatus.OK, details.status)
            assertEquals(1, details.delivered.sentences)
            assertEquals(0, details.acceptedSentences)
            assertEquals(listOf(ReadingRejection(ReadingPart.SENTENCE, 0, AiRejectReason.SCHEMA)), details.rejections)
        }

    @Test
    fun `a truncated text is stored and logged as truncated`() =
        runTest {
            keyStore.save(FakeAiClient.READING_TRUNCATED)

            val text = (service().sendImage("es-ES", photo) as TextReadingResult.Ready).text

            assertEquals(FakeAiClient.SAMPLE_TEXT_READING_TRUNCATED, text.answer)
            assertTrue(
                requestLog.records
                    .single()
                    .reading!!
                    .truncated,
            )
            assertTrue(service().open("es-ES", text.id)!!.text.truncated)
        }

    @Test
    fun `errors of the service and the network keep the image for Nochmal versuchen and are not retried`() =
        runTest {
            mapOf(
                "fake-offline" to AiError.NO_NETWORK,
                "fake-timeout" to AiError.TIMEOUT,
                "fake-429" to AiError.RATE_LIMITED,
            ).forEach { (key, error) ->
                keyStore.save(key)
                quotaStore.record = null

                val result = service().sendImage("es-ES", photo)

                assertEquals(key, TextReadingResult.Failed(error), result)
                assertTrue(result.retry)
            }
            assertEquals(3, client.requests.size)
            assertEquals(
                listOf(AiRequestOutcome.NO_NETWORK, AiRequestOutcome.TIMEOUT, AiRequestOutcome.RATE_LIMITED),
                requestLog.records.map { it.outcome },
            )
            assertFalse(photos.deleted(photo))
        }

    @Test
    fun `a rejected key blocks and is logged`() =
        runTest {
            keyStore.save("fake-401")

            val result = service().sendImage("es-ES", photo)

            assertEquals(TextReadingResult.Blocked(TextReadingBlock.KEY_REJECTED), result)
            assertEquals(AiRequestOutcome.KEY_REJECTED, requestLog.records.single().outcome)
            assertEquals(TextReadingBlock.KEY_REJECTED, service().block())
        }

    @Test
    fun `without key, network or with the daily limit reached nothing is sent, and the preview stays`() =
        runTest {
            online = false
            assertEquals(TextReadingResult.Blocked(TextReadingBlock.NO_NETWORK), service().sendImage("es-ES", photo))

            online = true
            repeat(3) { service().sendText("es-ES", "Hola.") }
            assertEquals(TextReadingBlock.DAILY_LIMIT, service().block())
            assertEquals(TextReadingResult.Blocked(TextReadingBlock.DAILY_LIMIT), service().sendText("es-ES", "Hola."))

            keyStore.clear()
            assertEquals(TextReadingResult.Blocked(TextReadingBlock.NO_KEY), service().sendImage("es-ES", photo))

            assertEquals("Only the three sent count", 3, client.requests.size)
            assertEquals(3, requestLog.records.size)
            assertFalse(photos.deleted(photo))
        }

    @Test
    fun `every request sent counts against the daily limit, also the automatic retry`() =
        runTest {
            answers += listOf("kein JSON", "kein JSON")
            service().sendImage("es-ES", photo)
            service().sendText("es-ES", "Hola.")

            assertEquals(TextReadingBlock.DAILY_LIMIT, service().block())
        }

    @Test
    fun `the request runs to the end and stores the text when the caller stops waiting`() =
        runTest {
            client = client(delayMillis = 5_000)
            val service = service()
            val waiting = launch { service.sendImage("es-ES", photo) }

            advanceTimeBy(1_000)
            waiting.cancel()
            advanceUntilIdle()

            assertEquals(1, archive.stored.size)
            assertNull(archive.stored.single().openedAt)
            assertEquals(1, requestLog.records.size)
            assertTrue(photos.deleted(photo))
        }

    @Test
    fun `an image is prepared with the edge of a reading text and can be discarded`() =
        runTest {
            val target = CameraTarget(File("capture.jpg"), Uri.parse("content://app/capture/1"))

            val prepared = service().prepareImage(Uri.parse("content://gallery/1"), target)!!

            assertEquals(listOf(2048), photos.edges)
            assertEquals(listOf(target), photos.targets)
            service().discardImage(prepared)
            assertTrue(photos.deleted(prepared))
        }

    @Test
    fun `texts come opened last first, opening moves a text up and checks it again without reported notes`() =
        runTest {
            val first = (service().sendImage("es-ES", photo) as TextReadingResult.Ready).text
            clock.now = clock.now.plus(Duration.ofMinutes(1))
            val second = (service().sendText("es-ES", "Hola.") as TextReadingResult.Ready).text
            assertEquals(listOf(second.id, first.id), service().texts("es-ES").map { it.id })

            archive.markNoteReported(first.id, ReadingNoteRef(sentence = 1, note = 0))
            archive.updateTakeovers(first.id, ReadingTakeovers(reserved = setOf("es-110")))
            clock.now = clock.now.plus(Duration.ofMinutes(1))
            val opened = service().open("es-ES", first.id)!!

            assertEquals(clock.instant(), opened.archived.openedAt)
            assertEquals(ReadingTakeovers(reserved = setOf("es-110")), opened.archived.takeovers)
            assertEquals(listOf(first.id, second.id), service().texts("es-ES").map { it.id })
            assertEquals(4, opened.text.sentences.size)
            assertEquals(emptyList<Any>(), opened.text.sentence(1)!!.notes)
            assertEquals(
                listOf("Se puede"),
                opened.text
                    .sentence(2)!!
                    .notes
                    .map { it.phrase },
            )
            assertEquals(listOf("barra"), opened.text.glossary.map { it.lemma })
        }

    @Test
    fun `a text that is gone or no longer passes the check opens as null, a broken one leaves the archive`() =
        runTest {
            assertNull(service().open("es-ES", "gone"))
            val broken = archive.add("es", "Kaputt", ReadingSource.TEXT, "{}", 1, now)

            assertNull(service().open("es-ES", broken.id))
            assertEquals(emptyList<ArchivedReadingText>(), archive.stored)
        }

    @Test
    fun `a text can be deleted`() =
        runTest {
            val text = (service().sendImage("es-ES", photo) as TextReadingResult.Ready).text

            service().delete(text.id)

            assertEquals(emptyList<ArchivedReadingText>(), service().texts("es-ES"))
        }

    @Test
    fun `the archive keeps only the latest texts`() =
        runTest {
            val kept = InMemoryReadingTextArchive(size = 2)
            repeat(
                3,
            ) { kept.add("es", "Text $it", ReadingSource.TEXT, "{}", it.toLong(), now.plusSeconds(it.toLong())) }

            assertEquals(listOf("Text 2", "Text 1"), kept.latest("es").map { it.title })
        }

    /** Reading text archive in memory, opened last first; a text never opened counts from its creation. */
    private class InMemoryReadingTextArchive(
        private val size: Int = ReadingRules.DEFAULT.readingArchiveSize,
    ) : ReadingTextArchiveRepository {
        val stored = mutableListOf<ArchivedReadingText>()

        override suspend fun latest(language: String) =
            stored.filter { it.language == language }.sortedByDescending { it.openedAt ?: it.createdAt }

        override suspend fun text(id: String) = stored.find { it.id == id }

        override suspend fun add(
            language: String,
            title: String,
            source: ReadingSource,
            answer: String,
            requestId: Long,
            now: Instant,
        ): ArchivedReadingText {
            val text =
                ArchivedReadingText("reading-${stored.size + 1}", language, title, source, answer, requestId, now, null)
            stored += text
            latest(language).drop(size).forEach { old -> stored.removeAll { it.id == old.id } }
            return text
        }

        override suspend fun markOpened(
            id: String,
            now: Instant,
        ) = update(id) { it.copy(openedAt = now) }

        override suspend fun updateTakeovers(
            id: String,
            takeovers: ReadingTakeovers,
        ) = update(id) { it.copy(reserved = takeovers.reserved, collected = takeovers.collected) }

        override suspend fun markOwnWord(
            id: String,
            form: String,
            entryId: String,
        ) = update(id) { it.copy(ownWords = it.ownWords + (form to entryId)) }

        override suspend fun markSentenceReported(
            id: String,
            number: Int,
        ) = update(id) { it.copy(reportedSentences = it.reportedSentences + number) }

        override suspend fun markNoteReported(
            id: String,
            note: ReadingNoteRef,
        ) = update(id) { it.copy(reportedNotes = it.reportedNotes + note) }

        override suspend fun delete(id: String) {
            stored.removeAll { it.id == id }
        }

        private fun update(
            id: String,
            change: (ArchivedReadingText) -> ArchivedReadingText,
        ) {
            val index = stored.indexOfFirst { it.id == id }
            if (index >= 0) stored[index] = change(stored[index])
        }
    }

    /** Photos in memory: the edge they were prepared with and which ones were deleted. */
    private class FakePhotoStore : PhotoStore {
        val edges = mutableListOf<Int>()
        val targets = mutableListOf<CameraTarget?>()
        private val deletedPhotos = mutableListOf<PendingPhoto>()

        fun deleted(photo: PendingPhoto) = photo in deletedPhotos

        override suspend fun newCameraTarget(): CameraTarget = error("not used")

        override suspend fun prepare(
            source: Uri,
            target: CameraTarget?,
            maxEdgePx: Int,
        ): PendingPhoto {
            edges += maxEdgePx
            targets += target
            return PendingPhoto(File("prepared-${edges.size}.jpg"), AiImage(byteArrayOf(9)), PixelSize(2, 1))
        }

        override suspend fun delete(photo: PendingPhoto) {
            deletedPhotos += photo
        }

        override suspend fun discard(target: CameraTarget) = Unit

        override suspend fun clear() = Unit
    }
}
