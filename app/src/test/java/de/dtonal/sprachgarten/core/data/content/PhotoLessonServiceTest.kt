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
import de.dtonal.sprachgarten.core.data.learner.AiReportKind
import de.dtonal.sprachgarten.core.data.learner.AiReportReason
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.Photo
import de.dtonal.sprachgarten.core.learner.PhotoLessonReview
import de.dtonal.sprachgarten.core.learner.PhotoLessonStatus
import de.dtonal.sprachgarten.core.learner.PhotoPart
import de.dtonal.sprachgarten.core.learner.PhotoRejection
import de.dtonal.sprachgarten.core.learner.PhotoWordGroup
import de.dtonal.sprachgarten.core.learner.PhotoWordMark
import de.dtonal.sprachgarten.core.learner.PhotoWordMatch
import de.dtonal.sprachgarten.core.learner.WordInfo
import de.dtonal.sprachgarten.core.learner.word
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.PhotoExerciseKind
import de.dtonal.sprachgarten.core.session.PhotoLessonRules
import de.dtonal.sprachgarten.core.session.PhotoLessonSession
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
    private val lessonLog = InMemoryPhotoLessonLog()
    private val holds = FakeHolds()
    private val wordLists = FakePhotoWordLists(reserved)
    private val reports = InMemoryReadingLog()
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
            lessonLog = lessonLog,
            holds = holds,
            wordLists = wordLists,
            reports = reports,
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

    /** A waiter (in the lexicon, not learned yet), a house (known) and a table (not in the lexicon). */
    private val cafe =
        Photo.answer(
            words =
                listOf(
                    Photo.photoWord("camarero", gender = "m", meaning = "der Kellner", form = "camarero"),
                    Photo.photoWord("casa", gender = "f", meaning = "das Haus"),
                    Photo.photoWord("mesa", gender = "f", meaning = "der Tisch"),
                ),
            texts = listOf(Photo.text("El camarero y la mesa", translation = "Der Kellner und der Tisch")),
            sentences = listOf(Photo.sentence("mesa", "La [[mesa]] es roja.", fromPhoto = true)),
            scene = "Ein Café",
        )

    private suspend fun openCafe(): OpenedPhotoLesson {
        answers += cafe
        val sent = (service().send("es-ES", image) as PhotoLessonResult.Ready).lesson
        return service().open("es-ES", sent.id)!!
    }

    @Test
    fun `the result groups the words with their learning state and splits the texts`() =
        runTest {
            val opened = openCafe()
            val review = opened.review
            val words = opened.lesson.words

            assertEquals(
                listOf(PhotoWordGroup.NEW, PhotoWordGroup.KNOWN, PhotoWordGroup.NOT_IN_LEXICON),
                words.map { review.group(it, opened.initialSelection()) },
            )
            val waiter = review.entries.getValue(AiEs.camarero.id)
            assertEquals("der Kellner", waiter.meaning)
            assertTrue(waiter.reservable)
            assertEquals(LearningStatus.IN_TRAINING, review.entries.getValue(AiEs.casa.id).status)

            val selection = opened.initialSelection()
            assertEquals(setOf(0, 1, 2), selection.practised)
            assertEquals("A new word is ticked for reserving", setOf(0), selection.reserve)
            assertEquals("A word not in the lexicon is ticked for collecting", setOf(2), selection.collect)

            val text = opened.texts.single()
            val tokens = text.tokens.filter { it.word != null }.map { it.text }
            assertEquals(listOf("El", "camarero", "y", "la", "mesa"), tokens)
            val infos = text.words.map { it.info }
            assertTrue(infos.any { it is WordInfo.Lexicon && it.baseForm.contains("camarero") })
            assertTrue("The table comes from the lesson", infos.any { it is WordInfo.Glossary && it.lemma == "mesa" })
        }

    @Test
    fun `taking over reserves behind the waiting list, collects with the lesson sentence and logs`() =
        runTest {
            reserved += AiEs.sol.id
            val opened = openCafe()
            clock.now = now.plusSeconds(120)

            service().take(opened, opened.initialSelection())

            assertEquals("Reserved behind the reservations there are", listOf(AiEs.sol.id, AiEs.camarero.id), reserved)
            val finding = wordLists.collected.single()
            assertEquals("mesa", finding.lemma)
            assertEquals(PartOfSpeech.NOUN, finding.partOfSpeech)
            assertEquals(Gender.FEMININE, finding.gender)
            assertEquals("La [[mesa]] es roja.", finding.example?.text)
            assertEquals(now.plusSeconds(120), finding.at)
            assertTrue("No learning progress changes", progress.log.isEmpty())

            val take = lessonLog.stored.single()
            assertEquals(opened.archived.id, take.lessonId)
            assertEquals(opened.archived.requestId, take.requestId)
            assertEquals(listOf(AiEs.camarero.id, AiEs.casa.id, null), take.words.map { it.entryId })
            assertEquals(listOf(true, true, true), take.words.map { it.practised })
            assertEquals(listOf(true, false, false), take.words.map { it.reserved })
            assertEquals(listOf(false, true, false), take.words.map { it.known })
            assertEquals(listOf(false, false, true), take.words.map { it.collected })
            assertEquals(listOf(false, false, false), take.words.map { it.ownWord })
        }

    @Test
    fun `a word not practised is stored as excluded and neither reserved nor collected`() =
        runTest {
            val opened = openCafe()
            val review = opened.review
            val selection = review.withPractised(review.withPractised(opened.initialSelection(), 0, false), 2, false)

            service().take(opened, selection)

            assertTrue(reserved.isEmpty())
            assertTrue(wordLists.collected.isEmpty())
            assertEquals(setOf(0, 2), archive.lesson(opened.archived.id)!!.excluded)
            assertEquals(
                listOf(false, true, false),
                lessonLog.stored
                    .single()
                    .words
                    .map { it.practised },
            )
        }

    @Test
    fun `catching up later starts from the latest taking over and keeps the places`() =
        runTest {
            val first = openCafe()
            val unticked =
                first.review.withCollect(
                    first.review.withReserve(first.initialSelection(), 0, false),
                    2,
                    false,
                )
            service().take(first, unticked)
            assertTrue(reserved.isEmpty())

            val again = service().open("es-ES", first.archived.id)!!
            val selection = again.initialSelection()
            assertTrue("Not reserved last time, not ticked now", selection.reserve.isEmpty())
            assertTrue(selection.collect.isEmpty())

            reserved += AiEs.sol.id
            service().take(again, again.review.withReserve(selection, 0, true))
            reserved += AiEs.hoy.id
            val third = service().open("es-ES", first.archived.id)!!
            assertTrue(
                third.review.entries
                    .getValue(AiEs.camarero.id)
                    .reserved,
            )
            service().take(third, third.initialSelection())

            assertEquals(
                "A reserved word keeps its place",
                listOf(AiEs.sol.id, AiEs.camarero.id, AiEs.hoy.id),
                reserved,
            )
            assertEquals(3, lessonLog.stored.size)
            assertEquals(
                true,
                lessonLog.stored
                    .last()
                    .words[0]
                    .reserved,
            )
        }

    @Test
    fun `paused, blocked and ignored words are marked and not reserved`() =
        runTest {
            holds.hold(EntryHold(AiEs.camarero.id, HoldKind.PAUSED, now.minusSeconds(60), now.plus(Duration.ofDays(7))))
            val opened = openCafe()
            val waiter = opened.review.entries.getValue(AiEs.camarero.id)

            assertEquals(PhotoWordMark.PAUSED, waiter.mark)
            assertTrue(opened.initialSelection().reserve.isEmpty())
            service().take(opened, opened.review.withReserve(opened.initialSelection(), 0, true))

            assertTrue("Not reactivated", reserved.isEmpty())
            assertEquals(PhotoWordMark.IGNORED, PhotoLessonReview.mark(LearningStatus.IGNORED, null))
            assertEquals(PhotoWordMark.BLOCKED, PhotoLessonReview.mark(LearningStatus.UNKNOWN, HoldKind.BLOCKED))
        }

    @Test
    fun `an own word taken over is found from then on and the wish points to it`() =
        runTest {
            val opened = openCafe()
            personal[OWN_MESA] = PersonalWord("mesa", PartOfSpeech.NOUN, listOf("der Tisch"), gender = Gender.FEMININE)

            service().linkOwnWord("es-ES", opened.archived.id, 2, OWN_MESA)

            assertEquals(Triple("mesa", PartOfSpeech.NOUN, OWN_MESA), wordLists.links.single())
            val again = service().open("es-ES", opened.archived.id)!!
            assertEquals(PhotoWordMatch.Found(OWN_MESA), again.lesson.words[2].match)
            assertTrue(again.review.ownWord(2))
            assertTrue(
                again.review.entries
                    .getValue(OWN_MESA)
                    .personal,
            )
            assertEquals(PhotoWordGroup.NEW, again.review.group(again.lesson.words[2], again.initialSelection()))

            service().take(again, again.initialSelection())
            val decision = lessonLog.stored.single().words[2]
            assertEquals(OWN_MESA, decision.entryId)
            assertTrue(decision.ownWord)
            assertTrue("Still collected for the lexicon (P4.2)", decision.collected)
            assertEquals("The wish collected now points to the own word too", 2, wordLists.links.size)
            assertEquals(OWN_MESA, archive.lesson(opened.archived.id)!!.choices[2])
        }

    /** The cafe lesson, opened and taken over with its first ticks: waiter reserved, table collected. */
    private suspend fun takenCafe(): OpenedPhotoLesson {
        val opened = openCafe()
        service().take(opened, opened.initialSelection())
        return opened
    }

    @Test
    fun `a practice runs offline over the words practised and logs answers apart from the training`() =
        runTest {
            val opened = openCafe()
            service().take(opened, opened.review.withPractised(opened.initialSelection(), 1, false))
            online = false

            val practice = service().practice("es-ES", opened.archived.id)!!
            val words = mutableSetOf<Int>()
            while (true) {
                val task = practice.session.task() ?: break
                words += task.exercise.word
                practice.session.answer(AnswerResult.CORRECT)
                service().recordAnswer(practice, task.exercise.word, task.exercise.kind, AnswerResult.CORRECT, 1200)
            }

            assertEquals("The deselected house is left out", setOf(0, 2), words)
            val answers = lessonLog.answers(opened.archived.id)
            assertEquals(practice.session.practisedWords.size, answers.map { it.number }.toSet().size)
            assertEquals(AiEs.camarero.id, answers.first { it.number == 0 }.entryId)
            assertNull("A word not in the lexicon has no entry", answers.first { it.number == 2 }.entryId)
            assertTrue(answers.any { it.kind == PhotoExerciseKind.SENTENCE })
            assertTrue("Nothing in the answer log of the training", progress.log.isEmpty())
            assertNull("No learning progress", progress.stored[AiEs.camarero.id])
            assertEquals(PhotoPracticeSummary(2, 1, 1), service().summary(opened.archived.id, 2))
            assertEquals(0, client.requests.size - 1)
        }

    @Test
    fun `reporting a word takes it out with its sentence, its finding and its reservation`() =
        runTest {
            val opened = takenCafe()
            assertEquals(listOf(AiEs.camarero.id), reserved)

            service().reportWord("es-ES", opened.archived.id, 2, AiReportReason.WORD_MISRECOGNIZED)
            service().reportWord("es-ES", opened.archived.id, 0, null)

            assertEquals(listOf("mesa" to PartOfSpeech.NOUN), wordLists.withdrawn)
            assertTrue("The reservation of the lesson is taken back", reserved.isEmpty())
            val again = service().open("es-ES", opened.archived.id)!!
            assertEquals(listOf(1), again.lesson.words.map { it.number })
            assertTrue(again.lesson.sentences.isEmpty())
            assertEquals(listOf(1), service().practice("es-ES", opened.archived.id)!!.session.all())
            assertEquals(PhotoPracticeSummary(1, 0, 0), service().summary(opened.archived.id, 1))

            val report = reports.reportList.first()
            assertEquals(AiReportKind.PHOTO_WORD, report.kind)
            assertEquals(opened.archived.id, report.contentId)
            assertEquals(opened.archived.requestId, report.requestId)
            assertEquals("photo_word", report.targetKind)
            assertEquals("2", report.targetId)
            assertEquals(AiReportReason.WORD_MISRECOGNIZED, report.reason)
            val content = Json.parseToJsonElement(report.content).jsonObject
            assertEquals(
                "mesa",
                content
                    .getValue("word")
                    .jsonObject
                    .getValue("lemma")
                    .jsonPrimitive.content,
            )
            assertEquals(
                "La [[mesa]] es roja.",
                content
                    .getValue("sentence")
                    .jsonObject
                    .getValue("text")
                    .jsonPrimitive.content,
            )
            assertEquals(setOf("scene", "word", "sentence"), content.keys)
        }

    @Test
    fun `a reservation from before the lesson or of a word being learned stays`() =
        runTest {
            reserved += AiEs.camarero.id
            val before = takenCafe()
            service().reportWord("es-ES", before.archived.id, 0, null)
            assertEquals(listOf(AiEs.camarero.id), reserved)

            reserved.clear()
            val learning = takenCafe()
            progress.stored[AiEs.camarero.id] =
                EntryProgress(AiEs.camarero.id, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now))
            service().reportWord("es-ES", learning.archived.id, 0, null)
            assertEquals(listOf(AiEs.camarero.id), reserved)
        }

    @Test
    fun `reporting a sentence takes out the sentence alone`() =
        runTest {
            val opened = takenCafe()

            service().reportSentence("es-ES", opened.archived.id, 2, AiReportReason.TRANSLATION_WRONG)

            val again = service().open("es-ES", opened.archived.id)!!
            assertEquals(listOf(0, 1, 2), again.lesson.words.map { it.number })
            assertTrue(again.lesson.sentences.isEmpty())
            assertTrue(wordLists.withdrawn.isEmpty())
            assertEquals(listOf(AiEs.camarero.id), reserved)
            assertEquals(AiReportKind.PHOTO_SENTENCE, reports.reportList.single().kind)
        }

    @Test
    fun `reporting the lesson deletes it with the same consequences and keeps the answer without photo`() =
        runTest {
            val opened = takenCafe()

            service().reportLesson("es-ES", opened.archived.id, AiReportReason.OTHER)

            assertNull(archive.lesson(opened.archived.id))
            assertEquals(listOf("mesa" to PartOfSpeech.NOUN), wordLists.withdrawn)
            assertTrue(reserved.isEmpty())
            val report = reports.reportList.single()
            assertEquals(AiReportKind.PHOTO_LESSON, report.kind)
            assertEquals(opened.archived.answer, report.content)
            assertNull(report.targetId)
            assertNull(service().practice("es-ES", opened.archived.id))
        }

    @Test
    fun `a lesson without words left is removed`() =
        runTest {
            val opened = takenCafe()
            listOf(0, 1, 2).forEach { service().reportWord("es-ES", opened.archived.id, it, null) }

            assertNull(archive.lesson(opened.archived.id))
            assertEquals(3, reports.reportList.size)
            assertTrue(reserved.isEmpty())
            assertEquals(listOf("mesa" to PartOfSpeech.NOUN), wordLists.withdrawn)
            assertEquals(
                "Nothing reserved or collected is left to count",
                PhotoPracticeSummary(3, 0, 0),
                service().summary(opened.archived.id, 3),
            )
        }

    private fun PhotoLessonSession.all(): List<Int> {
        val words = mutableListOf<Int>()
        while (true) {
            val task = task() ?: return words.distinct()
            words += task.exercise.word
            answer(AnswerResult.CORRECT)
        }
    }

    @Test
    fun `an own word saved while the result is open keeps its id when taking over`() =
        runTest {
            val opened = openCafe()
            val own = "personal:es:mesita"
            personal[own] =
                PersonalWord("mesita", PartOfSpeech.NOUN, listOf("der kleine Tisch"), gender = Gender.FEMININE)

            service().linkOwnWord("es-ES", opened.archived.id, 2, own)
            // The result shown still is the one opened before saving.
            service().take(opened, opened.initialSelection())

            assertEquals(own, archive.lesson(opened.archived.id)!!.choices[2])
            assertTrue(
                lessonLog.stored
                    .single()
                    .words[2]
                    .ownWord,
            )
            val again = service().open("es-ES", opened.archived.id)!!
            assertEquals(PhotoWordMatch.Found(own), again.lesson.words[2].match)
        }

    @Test
    fun `a lesson that no longer passes the check is removed when opened`() =
        runTest {
            val broken = archive.add("es", "Kaputt", "{}", 1, now)

            assertNull(service().open("es-ES", broken.id))
            assertNull(archive.lesson(broken.id))
        }

    @Test
    fun `a lesson that is gone cannot be opened`() =
        runTest {
            assertNull(service().open("es-ES", "missing"))
        }

    private companion object {
        const val OWN_MESA = "personal:es:mesa"
    }
}
