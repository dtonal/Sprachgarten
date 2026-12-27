package de.dtonal.sprachgarten.core.data.personal

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiLimits
import de.dtonal.sprachgarten.core.ai.AiPrompts
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.AiRequestQuota
import de.dtonal.sprachgarten.core.ai.AiService
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.InMemoryQuotaStore
import de.dtonal.sprachgarten.core.ai.MutableClock
import de.dtonal.sprachgarten.core.data.content.InMemoryAiRequestLog
import de.dtonal.sprachgarten.core.data.learner.AiRejectionRecord
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import de.dtonal.sprachgarten.core.data.learner.AiRequestOutcome
import de.dtonal.sprachgarten.core.learner.AiEs
import de.dtonal.sprachgarten.core.learner.AiRejectReason
import de.dtonal.sprachgarten.core.learner.WordKind
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.learner.WordSuggestionQuery
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.session.FakeLexicon
import de.dtonal.sprachgarten.core.session.SessionRules
import de.dtonal.sprachgarten.lang.api.LanguageModules
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Instant

/** The input aid for own words with the fake behind `core.ai` (SG-86). */
class WordSuggestionServiceTest {
    private val clock = MutableClock(Instant.parse("2026-12-22T09:00:00Z"))
    private val log = InMemoryAiRequestLog()
    private val quota = AiRequestQuota(InMemoryQuotaStore(), clock, SessionRules.DEFAULT.dayStartHour, AiLimits())
    private var online = true
    private val query = WordSuggestionQuery("mesa", WordKind(PartOfSpeech.NOUN), "der Tisch")

    private fun service(
        client: FakeAiClient = FakeAiClient(),
        key: String? = "sk-test",
    ) = WordSuggestionService(
        ai = AiService(client, InMemoryApiKeyStore(key), quota, Dispatchers.Unconfined),
        network = { online },
        prompts = AiPrompts { path -> File("src/main/assets/$path").takeIf { it.isFile }?.readText() },
        lexicon = FakeLexicon(entries = AiEs.entries, units = AiEs.catalog, forms = AiEs.tables),
        languages = LanguageModules(setOf(SpanishLanguageModule)),
        requestLog = log,
        clock = clock,
    )

    @Test
    fun quickRequestSendsOnlyLemmaAndDistinguishesReadings() =
        runTest {
            val client = FakeAiClient()
            val source = service(client)
            val single = source.suggest(WordSuggestionQuery("tetera")) as WordSuggestionResult.Suggested
            assertEquals(
                setOf("language", "lemma"),
                Json.parseToJsonElement(client.requests.single().input).jsonObject.keys,
            )
            assertEquals(listOf("die Teekanne"), single.senses.map { it.meaning })
            assertTrue(WordSuggestionItem.MainMeaning("die Teekanne") in single.items)
            // Translations that mean the same are one reading; really different ones are two (SG-105).
            val synonyms = source.suggest(WordSuggestionQuery("mesa")) as WordSuggestionResult.Suggested
            assertEquals(listOf(listOf("die Probe")), synonyms.senses.map { it.synonyms })
            val readings = source.suggest(WordSuggestionQuery("banco")) as WordSuggestionResult.Suggested
            assertEquals(listOf("die Bank", "die Sitzbank"), readings.senses.map { it.meaning })
        }

    @Test
    fun `sends exactly the confirmed fields and returns the checked suggestions`() =
        runTest {
            val client = FakeAiClient()

            val result = service(client).suggest(query) as WordSuggestionResult.Suggested

            val request = client.requests.single()
            assertEquals(AiRequestKind.WORD_SUGGESTION, request.kind)
            assertEquals(
                setOf("language", "lemma", "partOfSpeech", "meaning"),
                Json.parseToJsonElement(request.input).jsonObject.keys,
            )
            assertTrue(request.input.contains("\"mesa\"") && request.input.contains("\"der Tisch\""))
            assertEquals(
                listOf(
                    WordSuggestionItem.Article::class,
                    WordSuggestionItem.FurtherMeaning::class,
                    WordSuggestionItem.Form::class,
                    WordSuggestionItem.Example::class,
                ),
                result.items.map { it::class },
            )
            assertEquals(1, quota.usage().wordCount)
        }

    @Test
    fun `the request log keeps counts and reasons, but no word`() =
        runTest {
            service().suggest(query)

            val record = log.records.single()
            assertEquals(AiRequestKind.WORD_SUGGESTION, record.kind)
            assertEquals(AiRequestOccasion.ON_DEMAND, record.occasion)
            assertEquals(AiRequestOutcome.SUCCESS, record.outcome)
            assertEquals(FakeAiClient.MODEL, record.model)
            assertEquals(4, record.accepted)
            assertEquals(listOf(AiRejectionRecord(AiRejectReason.UNKNOWN_WORD)), record.rejections)
        }

    @Test
    fun `without a key or offline nothing is sent or counted`() =
        runTest {
            val client = FakeAiClient()

            val noKey = service(client, key = null).suggest(query)
            online = false
            val offline = service(client).suggest(query)

            assertEquals(WordSuggestionResult.Failed(AiError.NO_KEY), noKey)
            assertEquals(WordSuggestionResult.Failed(AiError.NO_NETWORK), offline)
            assertEquals(emptyList<Any>(), client.requests)
            assertEquals(emptyList<Any>(), log.records)
            assertEquals(0, quota.usage().wordCount)
        }

    @Test
    fun `errors of the service come back once, without a retry`() =
        runTest {
            val client = FakeAiClient()

            val failed = service(client, key = "fake-offline").suggest(query)
            val invalid = service(client, key = FakeAiClient.ERROR_INVALID_JSON).suggest(query)

            assertEquals(WordSuggestionResult.Failed(AiError.NO_NETWORK), failed)
            assertEquals(WordSuggestionResult.Failed(AiError.INVALID_RESPONSE), invalid)
            assertEquals(2, client.requests.size)
            assertEquals(
                listOf(AiRequestOutcome.NO_NETWORK, AiRequestOutcome.INVALID_FORMAT),
                log.records.map { it.outcome },
            )
        }

    @Test
    fun `names the provider of the client for the preview`() {
        assertEquals(AiProvider.FAKE, service().provider)
    }
}
