package de.dtonal.sprachgarten.core.ai

import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Duration
import java.util.Base64
import java.util.concurrent.TimeUnit

/** The HTTP part against a mock server, never against the real API (doc-3 E16). */
internal class ClaudeAiClientTest {
    private val server = MockWebServer()
    private val json = ObjectMapper()
    private lateinit var client: ClaudeAiClient

    @Before
    fun start() {
        server.start()
        client =
            ClaudeAiClient(
                ClaudeSettings(
                    requestTimeout = Duration.ofSeconds(1),
                    photoRequestTimeout = Duration.ofSeconds(5),
                    readingRequestTimeout = Duration.ofSeconds(5),
                ),
                baseUrl = server.url("/").toString().trimEnd('/'),
            )
    }

    @After
    fun stop() = server.shutdown()

    @Test
    fun `sends model, effort, instructions and key and returns the text with usage`() =
        runTest {
            server.enqueue(message(text = "listo"))

            val result = client.send(request(), API_KEY)

            val response = (result as AiResult.Success).response
            assertEquals("listo", response.text)
            assertEquals("claude-sonnet-5-5", response.model)
            assertEquals("low", response.effort)
            assertEquals(12L, response.inputTokens)
            assertEquals(3L, response.outputTokens)

            val sent = server.takeRequest()
            assertEquals("/v1/messages", sent.path)
            assertEquals(API_KEY, sentKey(sent))
            val body = json.readTree(sent.body.readUtf8())
            assertEquals("claude-sonnet-5-5", body["model"].asText())
            assertEquals("low", body["output_config"]["effort"].asText())
            assertEquals("Schreibe.", body["system"].asText())
            assertEquals("Wörter: casa", body["messages"][0]["content"].asText())
            assertEquals(AiRequest.DEFAULT_MAX_OUTPUT_TOKENS, body["max_tokens"].asInt())
            assertFalse(body["output_config"].has("format"))
        }

    @Test
    fun `a request with a schema asks for structured output in it`() =
        runTest {
            server.enqueue(message(text = "{\"formatVersion\":1}"))
            val schema =
                """{"type":"object","properties":{"formatVersion":{"type":"integer"}},""" +
                    """"required":["formatVersion"],"additionalProperties":false}"""

            client.send(request().copy(jsonSchema = schema), API_KEY)

            val format = json.readTree(server.takeRequest().body.readUtf8())["output_config"]["format"]
            assertEquals("json_schema", format["type"].asText())
            assertEquals(json.readTree(schema), format["schema"])
        }

    @Test
    fun `a request with an image sends it as a base64 image block before the text`() =
        runTest {
            server.enqueue(message(text = "{\"formatVersion\":1}"))

            val result = client.send(photoRequest(), API_KEY)

            assertTrue(result is AiResult.Success)
            val content = json.readTree(server.takeRequest().body.readUtf8())["messages"][0]["content"]
            assertEquals(2, content.size())
            assertEquals("image", content[0]["type"].asText())
            assertEquals("base64", content[0]["source"]["type"].asText())
            assertEquals("image/jpeg", content[0]["source"]["media_type"].asText())
            assertEquals(Base64.getEncoder().encodeToString(TEST_IMAGE_BYTES), content[0]["source"]["data"].asText())
            assertEquals("text", content[1]["type"].asText())
            assertEquals("Einheiten: es.satz.aussage", content[1]["text"].asText())
        }

    @Test
    fun `a photo lesson waits for its own, longer time limit`() =
        runTest {
            val slow = message(text = "{\"formatVersion\":1}").setHeadersDelay(2, TimeUnit.SECONDS)
            server.enqueue(slow)

            assertTrue(client.send(photoRequest(), API_KEY) is AiResult.Success)

            server.enqueue(message(text = "spät").setHeadersDelay(2, TimeUnit.SECONDS))
            assertEquals(AiResult.Failure(AiError.TIMEOUT), client.send(request(), API_KEY))
        }

    @Test
    fun `a reading text waits for its own time limit and sends its output limit, a pasted text without image`() =
        runTest {
            server.enqueue(message(text = "{\"formatVersion\":1}").setHeadersDelay(2, TimeUnit.SECONDS))

            val pasted = readingRequest(image = false).copy(maxOutputTokens = 8_000)
            assertTrue(client.send(pasted, API_KEY) is AiResult.Success)

            val body = json.readTree(server.takeRequest().body.readUtf8())
            assertEquals(8_000, body["max_tokens"].asInt())
            assertTrue(body["messages"][0]["content"].isTextual)
        }

    @Test
    fun `photo lesson and reading text have their own time limits, the other kinds the common one`() {
        val settings = ClaudeSettings()

        assertEquals(Duration.ofSeconds(45), settings.timeoutFor(AiRequestKind.PHOTO_LESSON))
        assertEquals(Duration.ofSeconds(90), settings.timeoutFor(AiRequestKind.TEXT_READING))
        val own = setOf(AiRequestKind.PHOTO_LESSON, AiRequestKind.TEXT_READING)
        AiRequestKind.entries.filter { it !in own }.forEach {
            assertEquals(Duration.ofSeconds(30), settings.timeoutFor(it))
        }
    }

    @Test
    fun `HTTP 401 means the key is rejected`() = assertError(AiError.KEY_REJECTED, error(401, "authentication_error"))

    @Test
    fun `HTTP 429 means rate limited`() = assertError(AiError.RATE_LIMITED, error(429, "rate_limit_error"))

    @Test
    fun `HTTP 5xx and overloaded are errors of the service`() {
        assertError(AiError.SERVICE_ERROR, error(500, "api_error"))
        assertError(AiError.SERVICE_ERROR, error(529, "overloaded_error"))
    }

    @Test
    fun `other errors of the request are errors of the service`() =
        assertError(AiError.SERVICE_ERROR, error(400, "invalid_request_error"))

    @Test
    fun `no answer within the time limit is a timeout`() =
        assertError(AiError.TIMEOUT, message(text = "spät").setHeadersDelay(3, TimeUnit.SECONDS))

    @Test
    fun `a server that cannot be reached means no network`() =
        assertError(AiError.NO_NETWORK, MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

    @Test
    fun `a cut-off, refused or empty answer is unusable`() {
        assertError(AiError.INVALID_RESPONSE, message(text = "{\"formatVersion\":", stopReason = "max_tokens"))
        assertError(AiError.INVALID_RESPONSE, message(text = "", stopReason = "refusal"))
        assertError(AiError.INVALID_RESPONSE, message(text = " "))
    }

    @Test
    fun `an answer that is no message is unusable`() =
        assertError(
            AiError.INVALID_RESPONSE,
            MockResponse().setBody("<html>Proxy</html>").setHeader("content-type", "application/json"),
        )

    @Test
    fun `errors are not retried`() =
        runTest {
            server.enqueue(error(500, "api_error"))
            server.enqueue(message(text = "listo"))

            client.send(request(), API_KEY)

            assertEquals(1, server.requestCount)
        }

    @Test
    fun `a new key is used from the next request on`() =
        runTest {
            server.enqueue(message(text = "listo"))
            server.enqueue(message(text = "listo"))

            client.send(request(), API_KEY)
            client.send(request(), "sk-ant-other")

            assertEquals(API_KEY, sentKey(server.takeRequest()))
            assertEquals("sk-ant-other", sentKey(server.takeRequest()))
        }

    /** The key as sent; the SDK puts it in `Authorization: Bearer` unless `X-Api-Key` is set. */
    private fun sentKey(request: RecordedRequest): String? =
        request.getHeader("x-api-key") ?: request.getHeader("Authorization")?.removePrefix("Bearer ")

    private fun assertError(
        expected: AiError,
        response: MockResponse,
    ) = runTest {
        server.enqueue(response)
        val result = client.send(request(), API_KEY)
        assertTrue("Expected $expected, got $result", result == AiResult.Failure(expected))
    }

    private fun message(
        text: String,
        stopReason: String = "end_turn",
    ): MockResponse =
        MockResponse()
            .setHeader("content-type", "application/json")
            .setBody(
                json.writeValueAsString(
                    mapOf(
                        "id" to "msg_test",
                        "type" to "message",
                        "role" to "assistant",
                        "model" to "claude-sonnet-5-5",
                        "content" to
                            if (text.isEmpty()) emptyList() else listOf(mapOf("type" to "text", "text" to text)),
                        "stop_reason" to stopReason,
                        "stop_sequence" to null,
                        "usage" to mapOf("input_tokens" to 12, "output_tokens" to 3),
                    ),
                ),
            )

    private fun error(
        status: Int,
        type: String,
    ): MockResponse =
        MockResponse()
            .setResponseCode(status)
            .setHeader("content-type", "application/json")
            .setBody("""{"type":"error","error":{"type":"$type","message":"test"}}""")

    private companion object {
        const val API_KEY = "sk-ant-test"
    }
}
