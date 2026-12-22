package de.dtonal.sprachgarten.core.ai

import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

internal class FakeAiClientTest {
    private val client = FakeAiClient()
    private val json = ObjectMapper()

    @Test
    fun `gap sentences come in the format of doc-12 I6`() =
        runTest {
            val text = success(AiRequestKind.GAP_SENTENCES).text
            val answer = json.readTree(text)

            assertEquals(1, answer["formatVersion"].asInt())
            val item = answer["items"][0]
            assertEquals("entry", item["target"]["kind"].asText())
            item["sentences"].forEach { sentence ->
                assertEquals(1, Regex("""\[\[[^]]+]]""").findAll(sentence["text"].asText()).count())
                assertTrue(sentence["translation"].asText().isNotBlank())
                assertTrue(sentence["units"].size() > 0)
            }
        }

    @Test
    fun `the story comes in the format of doc-12 I6`() =
        runTest {
            val answer = json.readTree(success(AiRequestKind.STORY).text)

            assertEquals(1, answer["formatVersion"].asInt())
            assertTrue(answer["title"].asText().isNotBlank())
            assertTrue(answer["sentences"].size() >= 4)
            answer["questions"].forEach { question ->
                val options = question["options"].map { it.asText() }
                assertEquals(4, options.toSet().size)
                assertTrue(question["correct"].asInt() in options.indices)
            }
        }

    @Test
    fun `the connection test gets a short answer`() =
        runTest {
            assertEquals(FakeAiClient.SAMPLE_CONNECTION_TEST, success(AiRequestKind.CONNECTION_TEST).text)
        }

    @Test
    fun `failure keys bring their error`() =
        runTest {
            FakeAiClient.FAILURE_KEYS.forEach { (key, error) ->
                assertEquals(key, AiResult.Failure(error), client.send(request(), key))
            }
        }

    @Test
    fun `the invalid json key brings text that is no json`() =
        runTest {
            val result = client.send(request(), FakeAiClient.ERROR_INVALID_JSON) as AiResult.Success

            try {
                json.readTree(result.response.text)
                fail("Expected text that is not JSON")
            } catch (expected: Exception) {
                // as intended
            }
        }

    @Test
    fun `scripted content and the received requests are available to tests`() =
        runTest {
            val scripted = FakeAiClient(content = { "{\"kind\":\"${it.kind}\"}" })

            val result = scripted.send(request(AiRequestKind.GAP_SENTENCES), "sk-test") as AiResult.Success

            assertEquals("{\"kind\":\"GAP_SENTENCES\"}", result.response.text)
            assertEquals(listOf(AiRequestKind.GAP_SENTENCES), scripted.requests.map { it.kind })
        }

    private suspend fun success(kind: AiRequestKind): AiResponse =
        (client.send(request(kind), "sk-test") as AiResult.Success).response
}
