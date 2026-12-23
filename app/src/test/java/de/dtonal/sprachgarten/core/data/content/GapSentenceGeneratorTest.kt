package de.dtonal.sprachgarten.core.data.content

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiQuotaRecord
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.data.learner.AiRejectionRecord
import de.dtonal.sprachgarten.core.data.learner.AiRequestLogRepository
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.data.learner.AiRequestRecord
import de.dtonal.sprachgarten.core.data.personal.TrainingVocabulary
import de.dtonal.sprachgarten.core.data.personal.TrainingWords
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.learner.CheckedGapSentence
import de.dtonal.sprachgarten.core.learner.ExerciseRules
import de.dtonal.sprachgarten.core.learner.GapSentenceDraft
import de.dtonal.sprachgarten.core.learner.LadderRules
import de.dtonal.sprachgarten.core.learner.gapAnswer
import de.dtonal.sprachgarten.core.learner.gapItem
import de.dtonal.sprachgarten.core.learner.gapSentence
import de.dtonal.sprachgarten.core.model.EntryHold
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.HoldKind
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.core.model.UnitCard
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.model.UnitSentence
import de.dtonal.sprachgarten.core.session.FakeHolds
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.FakeProgress
import de.dtonal.sprachgarten.core.session.FakeUnitProgress
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.core.srs.FsrsCard
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Duration
import java.time.Instant

/** The background generation of gap sentences with the fake (doc-12 I4, I5, I9, I11.3). */
class GapSentenceGeneratorTest {
    // 10:00 in Berlin; the learning day began at 04:00.
    private val now = Instant.parse("2026-12-22T09:00:00Z")
    private val dayStart = Instant.parse("2026-12-22T03:00:00Z")
    private val clock = MutableClock(now)
    private val casa = AiTarget(AiTargetKind.ENTRY, AiEs.casa.id)

    // casa has one visible gap sentence in the lexicon, so its final stage is 4 and its pool thin.
    private val casaEntry =
        AiEs.casa.copy(
            examples =
                listOf(
                    ExampleSentence("La [[casa]] es pequeña.", "Das Haus ist klein.", units = setOf(AiEs.BASE)),
                ),
        )
    private val lexicon =
        FakeLexicon(
            entries = AiEs.entries.map { if (it.id == casaEntry.id) casaEntry else it },
            units = AiEs.catalog,
            forms = AiEs.tables,
            cards = mapOf(AiEs.ADJ to UnitCard(AiEs.ADJ, "Das Adjektiv richtet sich nach dem Nomen.")),
            // The unit unlocked last always is a candidate (I4.2); enough own sentences keep it out.
            sentences =
                mapOf(
                    AiEs.ART to
                        listOf("[[La]] casa.", "[[El]] sol.", "[[El]] café.").map {
                            UnitSentence(it, "Übersetzung", setOf(AiEs.BASE, AiEs.ART))
                        },
                ),
        )
    private val personal = mutableMapOf<String, PersonalWord>()
    private val progress = FakeProgress()
    private val units = FakeUnitProgress()
    private val pool = InMemoryPool()
    private val log = InMemoryRequestLog()
    private val keyStore = InMemoryApiKeyStore("sk-test")
    private val quotaStore = InMemoryQuotaStore()
    private val holds = FakeHolds()

    private var answer: String = gapAnswer(gapItem(casa, gapSentence("Mi [[casa]] es pequeña.")))
    private val client = FakeAiClient(content = { answer })

    init {
        // Everything known on stage 3 and due now; units unlocked long ago and not due.
        AiEs.known.forEach {
            progress.stored[it] =
                EntryProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now.plus(Duration.ofDays(30))))
        }
        progress.stored[casaEntry.id] = EntryProgress(casaEntry.id, 3, LearningStatus.IN_TRAINING, FsrsCard.new(now))
        AiEs.unlocked.forEach {
            val unlockedAt = now.minus(Duration.ofDays(if (it == AiEs.ART) 1 else 60))
            units.stored[it] =
                UnitProgress(it, 1, LearningStatus.IN_TRAINING, FsrsCard.new(now.plus(Duration.ofDays(30))), unlockedAt)
        }
    }

    private fun generator() =
        GapSentenceGenerator(
            ai =
                AiService(
                    client,
                    keyStore,
                    AiRequestQuota(quotaStore, clock, SessionRules.DEFAULT.dayStartHour, AiLimits()),
                    Dispatchers.Unconfined,
                ),
            prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
            lexicon = lexicon,
            vocabulary = TrainingVocabulary { TrainingWords(personal) },
            entryProgress = progress,
            unitProgress = units,
            pool = pool,
            requestLog = log,
            exerciseRules = ExerciseRules(LadderRules.DEFAULT),
            languages = LanguageModules(setOf(SpanishLanguageModule)),
            sessionRules = SessionRules.DEFAULT,
            clock = clock,
            holds = holds,
        )

    private suspend fun generate(occasion: AiRequestOccasion = AiRequestOccasion.SESSION_END) =
        generator().generate("es-ES", occasion)

    @Test
    fun `personal target and known inflected context pass while unscheduled words stay private`() =
        runTest {
            val target = AiTarget(AiTargetKind.ENTRY, "personal:es:uno")
            personal[target.id] =
                PersonalWord(
                    "verde",
                    PartOfSpeech.ADJECTIVE,
                    listOf("grün"),
                    examples =
                        listOf(
                            ExampleSentence("La casa es [[verde]].", "Das Haus ist grün.", units = setOf(AiEs.BASE)),
                        ),
                )
            personal["personal:es:dos"] =
                PersonalWord(
                    "bonito",
                    PartOfSpeech.ADJECTIVE,
                    listOf("hübsch"),
                    forms = listOf(FormCell("f.sg", "bonita", setOf(AiEs.BASE))),
                )
            personal["personal:es:tres"] = PersonalWord("azul", PartOfSpeech.ADJECTIVE, listOf("blau"))
            progress.stored[target.id] = EntryProgress(target.id, 3, LearningStatus.IN_TRAINING, FsrsCard.new(now))
            progress.stored["personal:es:dos"] =
                EntryProgress("personal:es:dos", 1, LearningStatus.IN_TRAINING, FsrsCard.new(now))
            answer =
                gapAnswer(
                    gapItem(target, gapSentence("Mi casa es [[verde]].")),
                    gapItem(casa, gapSentence("Mi [[casa]] es bonita."), gapSentence("Mi [[casa]] es azul.")),
                )

            assertEquals(GapGenerationResult.DONE, generate())
            val input = Json.parseToJsonElement(client.requests.single().input).jsonObject
            val words = input.getValue("knownWords").jsonArray.map { it.jsonPrimitive.content }
            assertTrue("verde" in words && "bonito" in words && "azul" !in words)
            val targets = input.getValue("targets").jsonArray.map { it.jsonObject }
            val own = targets.single { it.getValue("id").jsonPrimitive.content == target.id }
            assertEquals(
                "La casa es [[verde]].",
                own
                    .getValue("existingSentences")
                    .jsonArray
                    .single()
                    .jsonPrimitive.content,
            )
            assertEquals(setOf(target, casa), pool.stored.map { it.sentence.target }.toSet())
            val rejection =
                log.records
                    .single()
                    .rejections
                    .single()
            assertEquals(AiRejectionRecord(AiRejectReason.UNKNOWN_WORD, casa, "Mi [[casa]] es azul."), rejection)
        }

    private fun logged(
        requestedAt: Instant,
        occasion: AiRequestOccasion = AiRequestOccasion.SESSION_END,
        outcome: AiRequestOutcome = AiRequestOutcome.SUCCESS,
        kind: AiRequestKind = AiRequestKind.GAP_SENTENCES,
    ) = AiRequestRecord(
        requestedAt = requestedAt,
        kind = kind,
        occasion = occasion,
        language = "es",
        model = null,
        effort = null,
        promptVersion = 1,
        formatVersion = 1,
        inputTokens = null,
        outputTokens = null,
        durationMillis = null,
        outcome = outcome,
        delivered = 0,
        accepted = 0,
    )

    @Test
    fun `accepted sentences go to the pool, rejected ones with their reason to the log`() =
        runTest {
            answer =
                gapAnswer(
                    gapItem(
                        casa,
                        gapSentence("Mi [[casa]] es pequeña.", names = listOf("Ana")),
                        gapSentence("Mi [[casa]] es un café."),
                    ),
                )

            assertEquals(GapGenerationResult.DONE, generate())

            val request = log.records.single()
            assertEquals(AiRequestOutcome.SUCCESS, request.outcome)
            assertEquals(AiRequestOccasion.SESSION_END, request.occasion)
            assertEquals("es", request.language)
            assertEquals(FakeAiClient.MODEL, request.model)
            assertEquals(AiPrompts.PROMPT_VERSION, request.promptVersion)
            assertEquals(1, request.formatVersion)
            assertEquals(2, request.delivered)
            assertEquals(1, request.accepted)
            assertEquals(
                listOf(AiRejectionRecord(AiRejectReason.UNKNOWN_WORD, casa, "Mi [[casa]] es un café.")),
                request.rejections,
            )
            val stored = pool.stored.single()
            assertEquals("Mi [[casa]] es pequeña.", stored.sentence.text)
            assertEquals(listOf("Ana"), stored.sentence.names)
            assertEquals(request.id, stored.requestId)
            assertEquals(now, stored.createdAt)
        }

    @Test
    fun `the sentences of the fake for the debug build pass the checks`() =
        runTest {
            answer = ""
            val echo = FakeAiClient()
            val generator =
                GapSentenceGenerator(
                    ai =
                        AiService(
                            echo,
                            keyStore,
                            AiRequestQuota(quotaStore, clock, 4, AiLimits()),
                            Dispatchers.Unconfined,
                        ),
                    prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
                    lexicon = lexicon,
                    vocabulary = TrainingVocabulary { TrainingWords(personal) },
                    entryProgress = progress,
                    unitProgress = units,
                    pool = pool,
                    requestLog = log,
                    exerciseRules = ExerciseRules(LadderRules.DEFAULT),
                    languages = LanguageModules(setOf(SpanishLanguageModule)),
                    sessionRules = SessionRules.DEFAULT,
                    clock = clock,
                )

            assertEquals(GapGenerationResult.DONE, generator.generate("es-ES", AiRequestOccasion.APP_START))

            assertEquals(listOf("Ser, la [[casa]] es pequeña."), pool.stored.map { it.sentence.text })
        }

    @Test
    fun `the request carries only the data of doc-12 I5`() =
        runTest {
            generate()

            val request = client.requests.single()
            assertEquals(AiRequestKind.GAP_SENTENCES, request.kind)
            val input = Json.parseToJsonElement(request.input).jsonObject
            val targets = input.getValue("targets").jsonArray.map { it.jsonObject }
            val target = targets.first { it.getValue("id").jsonPrimitive.content == casaEntry.id }
            assertEquals("casa", target.getValue("lemma").jsonPrimitive.content)
            assertEquals(
                listOf("La [[casa]] es pequeña."),
                target.getValue("existingSentences").jsonArray.map {
                    it.jsonPrimitive.content
                },
            )
            val words = input.getValue("knownWords").jsonArray.map { it.jsonPrimitive.content }
            assertEquals("casa", words.first())
            assertTrue("café" !in words && "camarero" !in words)
            val unlocked = input.getValue("unlockedUnits").jsonArray.map { it.jsonObject }
            // Only units of the class "Hinweis" carry their rule.
            assertEquals(
                "Das Adjektiv richtet sich nach dem Nomen.",
                unlocked.single { it.getValue("id").jsonPrimitive.content == AiEs.ADJ }["rule"]?.jsonPrimitive?.content,
            )
            assertNull(unlocked.single { it.getValue("id").jsonPrimitive.content == AiEs.AR }["rule"])
            listOf("stage", "due", "stability", "status").forEach { assertTrue(it, it !in request.input) }
        }

    @Test
    fun `without a key nothing is sent and nothing logged`() =
        runTest {
            keyStore.clear()

            assertEquals(GapGenerationResult.NO_KEY, generate())

            assertEquals(emptyList<Any>(), client.requests)
            assertEquals(emptyList<AiRequestRecord>(), log.records)
        }

    @Test
    fun `a rejected key stops further requests`() =
        runTest {
            keyStore.save("fake-401")

            assertEquals(GapGenerationResult.FAILED, generate())
            assertEquals(ApiKeyState.REJECTED, keyStore.state.value)
            assertEquals(GapGenerationResult.NO_KEY, generate())

            assertEquals(1, client.requests.size)
            assertEquals(listOf(AiRequestOutcome.KEY_REJECTED), log.records.map { it.outcome })
        }

    @Test
    fun `failed requests are logged, add nothing and are not retried at once`() =
        runTest {
            val cases =
                mapOf(
                    "fake-offline" to AiRequestOutcome.NO_NETWORK,
                    "fake-timeout" to AiRequestOutcome.TIMEOUT,
                    "fake-429" to AiRequestOutcome.RATE_LIMITED,
                    "fake-500" to AiRequestOutcome.SERVICE_ERROR,
                    "fake-cut-off" to AiRequestOutcome.INVALID_FORMAT,
                    FakeAiClient.ERROR_INVALID_JSON to AiRequestOutcome.INVALID_FORMAT,
                )
            cases.forEach { (key, outcome) ->
                log.records.clear()
                keyStore.save(key)

                assertEquals(key, GapGenerationResult.FAILED, generate(AiRequestOccasion.APP_START))

                assertEquals(key, listOf(outcome), log.records.map { it.outcome })
                assertEquals(key, 0, log.records.single().accepted)
            }
            assertEquals(cases.size, client.requests.size)
            assertEquals(emptyList<PooledGapSentence>(), pool.stored)
        }

    @Test
    fun `at most three background requests per learning day`() =
        runTest {
            log.records += logged(dayStart.minusSeconds(1))
            repeat(2) { log.records += logged(dayStart.plusSeconds(it.toLong()), outcome = AiRequestOutcome.TIMEOUT) }
            log.records += logged(dayStart, occasion = AiRequestOccasion.ON_DEMAND)
            log.records += logged(dayStart, kind = AiRequestKind.STORY)

            assertEquals(GapGenerationResult.DONE, generate())
            assertEquals(GapGenerationResult.BACKGROUND_LIMIT_REACHED, generate())

            assertEquals(1, client.requests.size)
        }

    @Test
    fun `app start only tries when no request succeeded on this learning day`() =
        runTest {
            log.records += logged(dayStart, outcome = AiRequestOutcome.TIMEOUT)
            assertEquals(GapGenerationResult.DONE, generate(AiRequestOccasion.APP_START))

            assertEquals(GapGenerationResult.ALREADY_DONE_TODAY, generate(AiRequestOccasion.APP_START))
            assertEquals(GapGenerationResult.DONE, generate(AiRequestOccasion.SESSION_END))
        }

    @Test
    fun `the daily limit of doc-3 E16 stops the request before sending`() =
        runTest {
            quotaStore.record = AiQuotaRecord(dayStart.atZone(clock.zone).toLocalDate(), AiLimits().dailyRequestLimit)

            assertEquals(GapGenerationResult.NOT_SENT, generate())

            assertEquals(emptyList<Any>(), client.requests)
            assertEquals(emptyList<AiRequestRecord>(), log.records)
        }

    @Test
    fun `nothing is sent when no target needs sentences`() =
        runTest {
            progress.stored[casaEntry.id] = progress.stored.getValue(casaEntry.id).copy(stage = 2)

            assertEquals(GapGenerationResult.NOTHING_TO_DO, generate())

            assertEquals(emptyList<Any>(), client.requests)
        }

    @Test
    fun `a paused or blocked word gets no sentences, the training does not show it`() =
        runTest {
            holds.hold(EntryHold(casaEntry.id, HoldKind.PAUSED, now, now.plus(Duration.ofDays(7))))

            assertEquals(GapGenerationResult.NOTHING_TO_DO, generate())

            assertEquals(emptyList<Any>(), client.requests)
        }

    @Test
    fun `a target with enough sentences in lexicon and pool is no candidate`() =
        runTest {
            repeat(2) { pool.add("es", listOf(CheckedGapSentence(gapDraft("Hoy [[casa]] $it."), null, null)), 0, now) }
            answer = gapAnswer(gapItem(casa, gapSentence("Mi [[casa]] es pequeña.")))

            // Lexicon 1 + pool 2 = 3 sentences: not thin any more.
            assertEquals(GapGenerationResult.NOTHING_TO_DO, generate())
        }

    @Test
    fun `sentences beyond those asked for are logged without room`() =
        runTest {
            answer =
                gapAnswer(
                    gapItem(
                        casa,
                        gapSentence("Mi [[casa]] es pequeña."),
                        gapSentence("Hoy mi [[casa]] es pequeña."),
                        gapSentence("Y mi [[casa]] es pequeña."),
                    ),
                )

            assertEquals(GapGenerationResult.DONE, generate())

            assertEquals(2, pool.stored.size)
            val request = log.records.single()
            assertEquals(3, request.delivered)
            assertEquals(2, request.accepted)
            assertEquals(
                listOf(AiRejectionRecord(AiRejectReason.NO_ROOM, casa, "Y mi [[casa]] es pequeña.")),
                request.rejections,
            )
        }

    private fun gapDraft(text: String) = GapSentenceDraft(casa, text, "Übersetzung", units = setOf(AiEs.BASE))

    /** Sentence pool in memory. */
    private class InMemoryPool : SentencePoolRepository {
        val stored = mutableListOf<PooledGapSentence>()

        override suspend fun counts(language: String) = stored.groupingBy { it.sentence.target }.eachCount()

        override suspend fun sentences(targets: Collection<AiTarget>) =
            stored
                .filter {
                    it.sentence.target in targets
                }.groupBy { it.sentence.target }

        override suspend fun add(
            language: String,
            sentences: List<CheckedGapSentence>,
            requestId: Long,
            createdAt: Instant,
        ) = sentences
            .map {
                PooledGapSentence(
                    "id-${stored.size}-${it.sentence.text.hashCode()}",
                    it.sentence,
                    it.entryId,
                    it.cell,
                    requestId,
                    createdAt,
                )
            }.also { stored += it }

        override suspend fun delete(id: String) {
            stored.removeAll { it.id == id }
        }
    }

    /** Request log in memory. */
    private class InMemoryRequestLog : AiRequestLogRepository {
        val records = mutableListOf<AiRequestRecord>()

        override suspend fun record(request: AiRequestRecord) =
            request.copy(id = records.size + 1L).also {
                records +=
                    it
            }

        override suspend fun since(from: Instant) = records.filter { !it.requestedAt.isBefore(from) }
    }
}
