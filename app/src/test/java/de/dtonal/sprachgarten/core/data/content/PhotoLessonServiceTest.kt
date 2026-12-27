package de.dtonal.sprachgarten.core.data.content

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
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.Photo
import de.dtonal.sprachgarten.core.learner.PhotoLessonStatus
import de.dtonal.sprachgarten.core.learner.PhotoPart
import de.dtonal.sprachgarten.core.learner.PhotoRejection
import de.dtonal.sprachgarten.core.learner.PhotoWordMatch
import de.dtonal.sprachgarten.core.learner.word
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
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
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Duration
import java.time.Instant

/** The way from a prepared photo to a stored photo lesson, with the fake (doc-13 P2, P3, P8, P10.3, P11). */
class PhotoLessonServiceTest {
    private val now = Instant.parse("2026-12-27T09:00:00Z")
    private val clock = MutableClock(now)
    private var lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables)
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()
    private val archive = InMemoryPhotoLessonArchive()
    private val requestLog = InMemoryAiRequestLog()
    private val keyStore = InMemoryApiKeyStore("sk-test")
    private val quotaStore = InMemoryQuotaStore()
    private val personal = mutableMapOf<String, PersonalWord>()
    private val reserved = mutableListOf<String>()
    private var online = true
    private val image = AiImage(byteArrayOf(1, 2, 3))

    /** Scripted answers, one per request; the fake's sample lesson when empty. */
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

    private fun service(rules: PhotoLessonRules = PhotoLessonRules.DEFAULT) =
        PhotoLessonService(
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
            vocabulary = TrainingVocabulary { TrainingWords(personal, reserved) },
            entryProgress = progress,
            unitProgress = units,
            archive = archive,
            requestLog = requestLog,
            languages = LanguageModules(setOf(SpanishLanguageModule)),
            sessionRules = SessionRules.DEFAULT,
            rules = rules,
            clock = clock,
        )

    /** `casas` read on the photo (in the lexicon), a table in the image (not), one sentence on the table. */
    private val market =
        Photo.answer(
            words =
                listOf(
                    Photo.photoWord("casa", gender = "f", meaning = "das Haus", form = "casas"),
                    Photo.photoWord("mesa", gender = "f", meaning = "der Tisch"),
                ),
            texts = listOf(Photo.text("Casas y mesas")),
            sentences = listOf(Photo.sentence("mesa", "La [[mesa]] es roja.", fromPhoto = true)),
            scene = "Ein Möbelmarkt",
        )

    @Test
    fun `a photo goes with the known words and becomes an unopened lesson in the archive`() =
        runTest {
            answers += market

            val result = service().send("es-ES", image)

            val lesson = (result as PhotoLessonResult.Ready).lesson
            assertEquals("Ein Möbelmarkt", lesson.scene)
            assertEquals(market, lesson.answer)
            assertNull("Not opened yet", lesson.openedAt)
            assertEquals(listOf(lesson), archive.latest("es"))

            val request = client.requests.single()
            assertEquals(AiRequestKind.PHOTO_LESSON, request.kind)
            assertEquals(image, request.image)
            assertEquals(
                File("src/main/assets/ai/v${AiPrompts.PROMPT_VERSION}/photo-lesson.schema.json").readText(),
                request.jsonSchema,
            )
            assertTrue(request.instructions.contains("unsuitable"))
            assertTrue("Spanish notes follow", request.instructions.contains("Language notes for Spanish"))
            val input = Json.parseToJsonElement(request.input).jsonObject
            assertEquals(
                setOf("language", "maxWords", "maxTexts", "maxSentences", "knownWords", "unlockedUnits"),
                input.keys,
            )
            assertEquals(12, input.getValue("maxWords").jsonPrimitive.int)
            val known = input.getValue("knownWords").jsonArray.map { it.jsonPrimitive.content }
            assertTrue(known.containsAll(listOf("casa", "ser", "rojo")))
            assertTrue("Unknown entries are not sent", "camarero" !in known)
            assertEquals(
                AiEs.unlocked,
                input
                    .getValue(
                        "unlockedUnits",
                    ).jsonArray
                    .map {
                        it.jsonObject
                            .getValue("id")
                            .jsonPrimitive.content
                    }.toSet(),
            )

            val record = requestLog.records.single()
            assertEquals(AiRequestOccasion.ON_DEMAND, record.occasion)
            assertEquals(AiRequestOutcome.SUCCESS, record.outcome)
            assertEquals(2, record.delivered)
            assertEquals(2, record.accepted)
            assertEquals(record.id, lesson.requestId)
            val details = record.photo!!
            assertEquals(PhotoLessonStatus.OK, details.status)
            assertEquals(1, details.wordsFromText)
            assertEquals(1, details.wordsFromImage)
            assertEquals(1, details.texts)
            assertEquals(1, details.sentences)
            assertEquals(1, details.sentencesFromPhoto)
            assertEquals(1, details.foundInLexicon)
            assertEquals(0, details.foundOwnWords)
            assertEquals(1, details.notFound)
            assertEquals(1, details.acceptedSentences)
        }

    @Test
    fun `nothing found and unsuitable photos store nothing and are not retried`() =
        runTest {
            mapOf(
                "nothing_found" to PhotoLessonResult.NothingFound,
                "unsuitable" to PhotoLessonResult.Unsuitable,
            ).forEach { (status, expected) ->
                answers += Photo.answer(emptyList(), status = status, scene = "")

                assertEquals(expected, service().send("es-ES", image))
            }

            assertEquals(2, client.requests.size)
            assertEquals(emptyList<ArchivedPhotoLesson>(), archive.latest("es"))
            assertEquals(
                listOf(PhotoLessonStatus.NOTHING_FOUND, PhotoLessonStatus.UNSUITABLE),
                requestLog.records.map { it.photo?.status },
            )
            assertTrue(requestLog.records.all { it.outcome == AiRequestOutcome.SUCCESS })
        }

    @Test
    fun `an answer whose words all fail is no lesson and its reasons are logged without text`() =
        runTest {
            answers += Photo.answer(listOf(Photo.photoWord("rojo", pos = "adjective", gender = "m")))

            assertEquals(PhotoLessonResult.NoWords, service().send("es-ES", image))

            assertEquals(1, client.requests.size)
            assertEquals(emptyList<ArchivedPhotoLesson>(), archive.latest("es"))
            val record = requestLog.records.single()
            assertEquals(1, record.delivered)
            assertEquals(0, record.accepted)
            assertEquals(
                listOf(PhotoRejection(PhotoPart.WORD, 0, AiRejectReason.FIELD_MISMATCH)),
                record.photo?.rejections,
            )
        }

    @Test
    fun `an answer outside the schema is retried once and both requests count`() =
        runTest {
            answers += "Hier ist deine Lektion."
            answers += market

            val result = service().send("es-ES", image)

            assertTrue(result is PhotoLessonResult.Ready)
            assertEquals(2, client.requests.size)
            assertEquals(
                listOf(
                    AiRequestOccasion.ON_DEMAND to AiRequestOutcome.INVALID_FORMAT,
                    AiRequestOccasion.AUTO_RETRY to AiRequestOutcome.SUCCESS,
                ),
                requestLog.records.map { it.occasion to it.outcome },
            )
            assertNull(
                "No status without a readable answer",
                requestLog.records
                    .first()
                    .photo
                    ?.status,
            )
            assertEquals(2, quotaStore.record?.count)
        }

    @Test
    fun `after the retry fails too the caller can try again`() =
        runTest {
            answers += "kein JSON"
            answers += Photo.answer(listOf(Photo.photoWord("casa")), formatVersion = 2)

            assertEquals(PhotoLessonResult.InvalidAnswer, service().send("es-ES", image))

            assertEquals(2, client.requests.size)
            assertEquals(emptyList<ArchivedPhotoLesson>(), archive.latest("es"))
        }

    @Test
    fun `errors of the service are logged and not retried`() =
        runTest {
            keyStore.save("fake-timeout")
            assertEquals(PhotoLessonResult.Failed(AiError.TIMEOUT), service().send("es-ES", image))

            keyStore.save("fake-offline")
            assertEquals(PhotoLessonResult.Failed(AiError.NO_NETWORK), service().send("es-ES", image))

            keyStore.save("fake-401")
            assertEquals(PhotoLessonResult.Blocked(PhotoLessonBlock.KEY_REJECTED), service().send("es-ES", image))

            assertEquals(3, client.requests.size)
            assertEquals(
                listOf(AiRequestOutcome.TIMEOUT, AiRequestOutcome.NO_NETWORK, AiRequestOutcome.KEY_REJECTED),
                requestLog.records.map { it.outcome },
            )
        }

    @Test
    fun `the fake answers a photo with its status keys`() =
        runTest {
            keyStore.save("fake-photo-nothing")
            assertEquals(PhotoLessonResult.NothingFound, service().send("es-ES", image))

            keyStore.save("fake-photo-unsuitable")
            assertEquals(PhotoLessonResult.Unsuitable, service().send("es-ES", image))
        }

    @Test
    fun `without network, key or requests left nothing is sent`() =
        runTest {
            online = false
            assertEquals(PhotoLessonBlock.NO_NETWORK, service().block())
            assertEquals(PhotoLessonResult.Blocked(PhotoLessonBlock.NO_NETWORK), service().send("es-ES", image))

            online = true
            keyStore.clear()
            assertEquals(PhotoLessonResult.Blocked(PhotoLessonBlock.NO_KEY), service().send("es-ES", image))
            assertTrue(client.requests.isEmpty())
            assertTrue(requestLog.records.isEmpty())

            keyStore.save("sk-test")
            repeat(3) { service().send("es-ES", image) }
            assertEquals(PhotoLessonBlock.DAILY_LIMIT, service().block())
            assertEquals(PhotoLessonResult.Blocked(PhotoLessonBlock.DAILY_LIMIT), service().send("es-ES", image))
            assertEquals(3, client.requests.size)
        }

    @Test
    fun `a request runs to the end when the caller stops waiting`() =
        runTest {
            client = client(delayMillis = 10_000)
            answers += market
            val service = service()

            val waiting = launch { service.send("es-ES", image) }
            advanceTimeBy(1_000)
            waiting.cancel()
            advanceUntilIdle()

            val lesson = archive.latest("es").single()
            assertNull("The lesson waits unopened", lesson.openedAt)
            assertEquals(AiRequestOutcome.SUCCESS, requestLog.records.single().outcome)
        }

    @Test
    fun `an opened lesson is matched again with the current lexicon, also offline`() =
        runTest {
            answers += market
            val sent = (service().send("es-ES", image) as PhotoLessonResult.Ready).lesson
            val mesa = word("es-115", "mesa", PartOfSpeech.NOUN, listOf("der Tisch"), genders = listOf(Gender.FEMININE))
            lexicon = FakeLexicon(entries = AiEs.entries + mesa, units = AiEs.catalog, forms = AiEs.tables)
            online = false
            clock.now = now.plusSeconds(60)

            val opened = service().open("es-ES", sent.id)

            assertNotNull(opened)
            assertEquals(
                listOf(
                    PhotoWordMatch.Found(AiEs.casa.id),
                    PhotoWordMatch.Found(mesa.id),
                ),
                opened!!.lesson.words.map {
                    it.match
                },
            )
            assertEquals(now.plusSeconds(60), opened.archived.openedAt)
            assertEquals(now.plusSeconds(60), archive.lesson(sent.id)?.openedAt)
            assertEquals(1, client.requests.size)
        }

    @Test
    fun `an own word learned or put aside goes before the lexicon and a pick is kept`() =
        runTest {
            answers += market
            val sent = (service().send("es-ES", image) as PhotoLessonResult.Ready).lesson
            val mesa = word("es-115", "mesa", PartOfSpeech.NOUN, listOf("der Tisch"), genders = listOf(Gender.FEMININE))
            lexicon = FakeLexicon(entries = AiEs.entries + mesa, units = AiEs.catalog, forms = AiEs.tables)
            personal[OWN_MESA] = PersonalWord("mesa", PartOfSpeech.NOUN, listOf("der Tisch"), gender = Gender.FEMININE)

            val ambiguous = tableMatch(sent.id)
            assertEquals(
                "Two readings without own progress",
                setOf(mesa.id, OWN_MESA),
                (ambiguous as PhotoWordMatch.Ambiguous).entryIds.toSet(),
            )

            archive.updateSelection(sent.id, mapOf(1 to mesa.id), emptySet())
            assertEquals(PhotoWordMatch.Found(mesa.id), tableMatch(sent.id))

            archive.updateSelection(sent.id, emptyMap(), emptySet())
            reserved += OWN_MESA
            assertEquals(PhotoWordMatch.Found(OWN_MESA), tableMatch(sent.id))
        }

    /** The match of the table, the second word of [market], after opening the lesson again. */
    private suspend fun tableMatch(id: String): PhotoWordMatch =
        service()
            .open("es-ES", id)!!
            .lesson
            .words[1]
            .match

    @Test
    fun `a lesson that is gone cannot be opened`() =
        runTest {
            assertNull(service().open("es-ES", "missing"))
        }

    private companion object {
        const val OWN_MESA = "personal:es:mesa"
    }
}
