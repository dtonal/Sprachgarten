package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiRequest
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
import de.dtonal.sprachgarten.core.learner.CheckedStory
import de.dtonal.sprachgarten.core.learner.GlossaryEntry
import de.dtonal.sprachgarten.core.learner.StorySentence
import de.dtonal.sprachgarten.core.learner.WordInfo
import de.dtonal.sprachgarten.core.learner.glossary
import de.dtonal.sprachgarten.core.learner.storyAnswer
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.session.StoryRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.core.srs.FsrsScheduler
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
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
import java.io.File
import java.time.Duration
import java.time.Instant

/** The mini stories of "Lesen" with the fake (doc-12 I3, I5, I7, I8.3, I9, I11.3). */
class StoryServiceTest {
    private val now = Instant.parse("2026-12-22T09:00:00Z")
    private val clock = MutableClock(now)
    private val lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables)
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()
    private val archive = InMemoryStoryArchive()
    private val requestLog = InMemoryAiRequestLog()
    private val readingLog = InMemoryReadingLog()
    private val keyStore = InMemoryApiKeyStore("sk-test")
    private val quotaStore = InMemoryQuotaStore()
    private val personal = mutableMapOf<String, PersonalWord>()
    private var online = true

    /** Scripted answers, one per request; the fake builds a story from the request when empty. */
    private val answers = ArrayDeque<String>()
    private val client =
        FakeAiClient(content = { request -> answers.removeFirstOrNull() ?: FakeAiClient.sampleContent(request) })

    /** Stage 2 for the target words, stage 1 for the rest; 22 known entries. */
    private val targetIds = listOf(AiEs.hablar.id, AiEs.casa.id, AiEs.rojo.id, AiEs.sol.id, AiEs.pequeno.id)

    init {
        AiEs.known.forEach {
            val stage = if (it in targetIds) 2 else 1
            progress.stored[it] = EntryProgress(it, stage, LearningStatus.IN_TRAINING, FsrsCard.new(now))
        }
        AiEs.unlocked.forEach {
            units.stored[it] =
                UnitProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now), now.minus(Duration.ofDays(9)))
        }
    }

    private fun service(rules: StoryRules = StoryRules(storyMinKnownWords = 20)) =
        StoryService(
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
            vocabulary = TrainingVocabulary { TrainingWords(personal) },
            entryProgress = progress,
            unitProgress = units,
            archive = archive,
            requestLog = requestLog,
            readingLog = readingLog,
            languages = LanguageModules(setOf(SpanishLanguageModule)),
            sessionRules = SessionRules.DEFAULT,
            scheduler = FsrsScheduler(),
            rules = rules,
            clock = clock,
        )

    private fun input(request: AiRequest) = Json.parseToJsonElement(request.input).jsonObject

    /** A story the checks accept: every word known, three target words. */
    private val goodStory =
        storyAnswer(
            listOf("Ana habla con el sol.", "Mi casa es pequeña.", "Hoy Ana habla.", "Mi casa es roja."),
            title = "Ana und die Sonne",
        )

    @Test
    fun `reading stays locked below the known words and shows the progress without a request`() =
        runTest {
            val service = service(StoryRules(storyMinKnownWords = 150))

            val overview = service.overview("es-ES")

            assertFalse(overview.unlock.unlocked)
            assertEquals(22, overview.unlock.knownWords)
            assertEquals(150, overview.unlock.minKnownWords)
            assertNull("No reason to block before unlocking", overview.block)
            assertEquals(StoryResult.NoFittingStory, service.newStory("es-ES"))
            assertTrue(client.requests.isEmpty())
            assertNull(readingLog.unlocked["es"])
        }

    @Test
    fun `a missing unit for simple sentences is named`() =
        runTest {
            units.stored.remove(AiEs.AR)

            val overview = service().overview("es-ES")

            assertFalse(overview.unlock.unlocked)
            assertEquals(listOf("Einheit ${AiEs.AR}"), overview.missingUnitNames)
        }

    @Test
    fun `the unlocking is stored once and reading stays open afterwards`() =
        runTest {
            assertTrue(service().overview("es-ES").unlock.unlocked)
            assertEquals(now, readingLog.unlocked["es"])

            progress.stored.clear()
            clock.now = now.plus(Duration.ofDays(1))

            assertTrue(service().overview("es-ES").unlock.unlocked)
            assertEquals(now, readingLog.unlocked["es"])
        }

    @Test
    fun `a new story from the fake passes the checks and lands in the archive`() =
        runTest {
            val result = service().newStory("es-ES") as StoryResult.Ready

            assertEquals(listOf(result.story), archive.latest("es"))
            assertEquals(targetIds.toSet(), result.story.targetWords)
            val record = requestLog.records.single()
            assertEquals(AiRequestKind.STORY, record.kind)
            assertEquals(AiRequestOccasion.ON_DEMAND, record.occasion)
            assertEquals(AiRequestOutcome.SUCCESS, record.outcome)
            assertEquals(1, record.delivered)
            assertEquals(1, record.accepted)
            assertEquals(result.story.requestId, record.id)
        }

    @Test
    fun `the request has the data of doc-12 I5 and a short story below 300 known words`() =
        runTest {
            archive.add("es", StoryJson.decode(StoryJson.encode(sampleStory("Im Park"))), emptySet(), 1, now)

            service().newStory("es-ES")

            val json = input(client.requests.single())
            assertEquals(
                4,
                json
                    .getValue("minSentences")
                    .jsonPrimitive.content
                    .toInt(),
            )
            assertEquals(
                6,
                json
                    .getValue("maxSentences")
                    .jsonPrimitive.content
                    .toInt(),
            )
            assertEquals(
                3,
                json
                    .getValue("minTargetWords")
                    .jsonPrimitive.content
                    .toInt(),
            )
            val targets =
                json
                    .getValue(
                        "targetWords",
                    ).jsonArray
                    .map {
                        it.jsonObject
                            .getValue("id")
                            .jsonPrimitive.content
                    }
            assertEquals(targetIds.toSet(), targets.toSet())
            val known = json.getValue("knownWords").jsonArray.map { it.jsonPrimitive.content }
            assertTrue(known.containsAll(listOf("hablar", "casa", "ser")))
            assertFalse("Unknown entries are not sent", "camarero" in known)
            assertEquals(listOf("Im Park"), json.getValue("recentTitles").jsonArray.map { it.jsonPrimitive.content })
        }

    @Test
    fun `target words of the latest 3 stories are not picked again`() =
        runTest {
            archive.add("es", sampleStory("Eins"), setOf(AiEs.hablar.id, AiEs.casa.id), 1, now.minusSeconds(30))

            service().newStory("es-ES")

            val targets =
                input(client.requests.single())
                    .getValue("targetWords")
                    .jsonArray
                    .map {
                        it.jsonObject
                            .getValue("id")
                            .jsonPrimitive.content
                    }
            assertFalse(AiEs.hablar.id in targets)
            assertFalse(AiEs.casa.id in targets)
        }

    @Test
    fun `reading an old story again does not block its target words`() =
        runTest {
            val old = archive.add("es", sampleStory("Alt"), setOf(AiEs.hablar.id), 1, now.minusSeconds(400))
            listOf("Eins", "Zwei", "Drei").forEachIndexed { index, title ->
                archive.add("es", sampleStory(title), emptySet(), index + 2L, now.minusSeconds(300 - index * 60L))
            }
            archive.markRead(old.id, now.minusSeconds(10))

            service().newStory("es-ES")

            val targets =
                input(client.requests.single())
                    .getValue("targetWords")
                    .jsonArray
                    .map {
                        it.jsonObject
                            .getValue("id")
                            .jsonPrimitive.content
                    }
            assertTrue(AiEs.hablar.id in targets)
        }

    @Test
    fun `a story that fails the checks is tried once more`() =
        runTest {
            answers += storyAnswer(listOf("Ana tiene un perro.", "El perro es rojo.", "Ana habla.", "Hoy no."))
            answers += goodStory

            val result = service().newStory("es-ES")

            assertTrue(result is StoryResult.Ready)
            assertEquals(
                listOf(AiRequestOccasion.ON_DEMAND, AiRequestOccasion.AUTO_RETRY),
                requestLog.records.map { it.occasion },
            )
            val rejected = requestLog.records.first()
            assertEquals(0, rejected.accepted)
            assertTrue(rejected.rejections.any { it.reason == AiRejectReason.GLOSSARY_MISSING })
        }

    @Test
    fun `after two failed attempts there is no fitting story`() =
        runTest {
            answers += "kein JSON"
            answers += storyAnswer(List(4) { "Ana habla con el camarero." }, glossary = listOf(glossary("camarero")))

            assertEquals(StoryResult.NoFittingStory, service().newStory("es-ES"))
            assertEquals(
                listOf(AiRequestOutcome.INVALID_FORMAT, AiRequestOutcome.SUCCESS),
                requestLog.records.map { it.outcome },
            )
            assertEquals(
                listOf(AiRejectReason.TOO_MANY_UNKNOWN_WORDS, AiRejectReason.TARGET_WORDS_MISSING),
                requestLog.records[1].rejections.map { it.reason },
            )
            assertTrue(archive.stored.isEmpty())
        }

    @Test
    fun `no key, a rejected key, no network and the daily limit block new stories`() =
        runTest {
            online = false
            assertEquals(StoryBlock.NO_NETWORK, service().overview("es-ES").block)

            online = true
            keyStore.markRejected("sk-test")
            assertEquals(StoryBlock.KEY_REJECTED, service().overview("es-ES").block)
            assertEquals(StoryResult.Blocked(StoryBlock.KEY_REJECTED), service().newStory("es-ES"))

            keyStore.clear()
            assertEquals(StoryBlock.NO_KEY, service().overview("es-ES").block)
            assertTrue(client.requests.isEmpty())

            keyStore.save("sk-test")
            repeat(3) { service().newStory("es-ES") }
            assertEquals(StoryBlock.DAILY_LIMIT, service().overview("es-ES").block)
            assertEquals(StoryResult.Blocked(StoryBlock.DAILY_LIMIT), service().newStory("es-ES"))
        }

    @Test
    fun `a failed request offers a new try without an automatic one`() =
        runTest {
            keyStore.save("fake-timeout")

            assertEquals(StoryResult.Failed(noNetwork = false), service().newStory("es-ES"))
            assertEquals(listOf(AiRequestOutcome.TIMEOUT), requestLog.records.map { it.outcome })

            keyStore.save("fake-offline")
            assertEquals(StoryResult.Failed(noNetwork = true), service().newStory("es-ES"))
        }

    @Test
    fun `a reported story is logged with its content and leaves the archive`() =
        runTest {
            val story = (service().newStory("es-ES") as StoryResult.Ready).story

            service().report(story, AiReportReason.LANGUAGE_WRONG)

            val report = readingLog.reportList.single()
            assertEquals(AiReportKind.STORY, report.kind)
            assertEquals(story.id, report.contentId)
            assertEquals(story.requestId, report.requestId)
            assertEquals(AiReportReason.LANGUAGE_WRONG, report.reason)
            assertEquals(story.story, StoryJson.decode(report.content))
            assertTrue(archive.stored.isEmpty())
        }

    @Test
    fun `the words of a story show lexicon data and the glossary`() =
        runTest {
            val story =
                archive.add(
                    "es",
                    sampleStory("Im Café"),
                    setOf(AiEs.hablar.id),
                    1,
                    now,
                )

            val sentences = service().words("es-ES", story)

            val habla = sentences[0].words.first().info as WordInfo.Lexicon
            assertEquals("hablar", habla.baseForm)
            assertTrue(habla.target)
            assertEquals(WordInfo.Glossary("perro", "der Hund"), sentences[0].words.last().info)
        }

    @Test
    fun `reopening a story moves it to the top of the archive`() =
        runTest {
            val first = archive.add("es", sampleStory("Eins"), emptySet(), 1, now.minusSeconds(60))
            archive.add("es", sampleStory("Zwei"), emptySet(), 2, now.minusSeconds(30))

            service().reopen(first.id)

            assertEquals(listOf("Eins", "Zwei"), archive.latest("es").map { it.story.title })
        }

    private fun sampleStory(title: String) =
        CheckedStory(
            title = title,
            sentences =
                listOf(
                    StorySentence("Ana habla con un perro.", "Ana spricht mit einem Hund."),
                ),
            units = setOf(AiEs.BASE),
            names = listOf("Ana"),
            glossary =
                listOf(
                    GlossaryEntry("perro", "perro", "der Hund"),
                ),
            questions = emptyList(),
            targetWordsUsed = emptySet(),
        )

    /** *bonito* in training at stage 2 with the form *bonita*, *azul* not scheduled (SG-89). */
    private fun ownWords() {
        personal[BONITO] =
            PersonalWord(
                "bonito",
                PartOfSpeech.ADJECTIVE,
                listOf("hübsch"),
                forms = listOf(FormCell("f.sg", "bonita", setOf(AiEs.ADJ))),
            )
        personal[AZUL] = PersonalWord("azul", PartOfSpeech.ADJECTIVE, listOf("blau"))
        progress.stored[BONITO] = EntryProgress(BONITO, 2, LearningStatus.IN_TRAINING, FsrsCard.new(now))
    }

    @Test
    fun `own words in training count for the unlocking`() =
        runTest {
            ownWords()

            val overview = service(StoryRules(storyMinKnownWords = 23)).overview("es-ES")

            assertEquals(23, overview.unlock.knownWords)
            assertTrue(overview.unlock.unlocked)
        }

    @Test
    fun `known own words go into the vocabulary of the request but never become target words`() =
        runTest {
            ownWords()

            service().newStory("es-ES")

            val json = input(client.requests.single())
            val known = json.getValue("knownWords").jsonArray.map { it.jsonPrimitive.content }
            assertEquals("Own words follow the ranked entries", "bonito", known.last())
            assertFalse("Own words without training stay private", "azul" in known)
            val targets =
                json.getValue("targetWords").jsonArray.map {
                    it.jsonObject
                        .getValue("id")
                        .jsonPrimitive.content
                }
            assertEquals(targetIds.toSet(), targets.toSet())
        }

    @Test
    fun `the checks know the forms of own words and tapping shows their own data`() =
        runTest {
            ownWords()
            answers +=
                storyAnswer(
                    listOf("Ana habla con el sol.", "Mi casa es bonita.", "Hoy Ana habla.", "Mi casa es roja."),
                )

            val result = service().newStory("es-ES") as StoryResult.Ready

            assertTrue(
                requestLog.records
                    .single()
                    .rejections
                    .isEmpty(),
            )
            val bonita =
                service()
                    .words("es-ES", result.story)[1]
                    .words
                    .last()
                    .info
            assertEquals(
                WordInfo.Personal(BONITO, "bonito", "hübsch", listOf(SpanishLanguageModule.cellLabel("f.sg"))),
                bonita,
            )
        }

    private companion object {
        const val BONITO = "personal:es:bonito"
        const val AZUL = "personal:es:azul"
    }
}
