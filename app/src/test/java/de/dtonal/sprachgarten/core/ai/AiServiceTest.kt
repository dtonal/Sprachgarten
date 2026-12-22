package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

internal class AiServiceTest {
    private val client = FakeAiClient()

    @Test
    fun `sends the request with the stored key and counts it`() =
        runTest {
            val keys = InMemoryApiKeyStore("sk-test")
            val service = AiService(client, keys, quota())

            val result = service.send(request())

            assertEquals(FakeAiClient.SAMPLE_STORY, (result as AiResult.Success).response.text)
            assertEquals(1, client.requests.size)
            assertEquals(AiStatus(ApiKeyState.SET, usedToday = 1, dailyLimit = 20), service.status.value)
        }

    @Test
    fun `without a key nothing is sent and nothing counted`() =
        runTest {
            val service = AiService(client, InMemoryApiKeyStore(), quota())

            assertEquals(AiResult.Failure(AiError.NO_KEY), service.send(request()))
            assertTrue(client.requests.isEmpty())
            assertEquals(0, service.status.value.usedToday)
        }

    @Test
    fun `a rejected key is marked and not sent again`() =
        runTest {
            val keys = InMemoryApiKeyStore("fake-401")
            val service = AiService(client, keys, quota())

            assertEquals(AiResult.Failure(AiError.KEY_REJECTED), service.send(request()))
            assertEquals(ApiKeyState.REJECTED, service.status.value.keyState)

            assertEquals(AiResult.Failure(AiError.KEY_REJECTED), service.send(request()))
            assertEquals(1, client.requests.size)
        }

    @Test
    fun `a new key replaces the rejected one`() =
        runTest {
            val keys = InMemoryApiKeyStore("fake-401")
            val service = AiService(client, keys, quota())
            service.send(request())

            service.saveKey(" sk-new\n")

            assertEquals(ApiKeyState.SET, service.status.value.keyState)
            assertTrue(service.send(request()) is AiResult.Success)
            assertEquals("sk-new", keys.key)
        }

    @Test
    fun `with the daily limit reached nothing is sent`() =
        runTest {
            val service = AiService(client, InMemoryApiKeyStore("sk-test"), quota(limit = 2))
            repeat(2) { service.send(request()) }

            assertEquals(AiResult.Failure(AiError.DAILY_LIMIT_REACHED), service.send(request()))
            assertEquals(2, client.requests.size)
            assertTrue(service.status.value.limitReached)
        }

    @Test
    fun `failed requests count against the daily limit`() =
        runTest {
            val service = AiService(client, InMemoryApiKeyStore("fake-offline"), quota(limit = 2))

            assertEquals(AiResult.Failure(AiError.NO_NETWORK), service.send(request()))
            assertEquals(AiResult.Failure(AiError.NO_NETWORK), service.send(request()))

            assertEquals(AiResult.Failure(AiError.DAILY_LIMIT_REACHED), service.send(request()))
            assertEquals(ApiKeyState.SET, service.status.value.keyState)
        }

    @Test
    fun `removing the key stops all requests`() =
        runTest {
            val service = AiService(client, InMemoryApiKeyStore("sk-test"), quota())

            service.removeKey()

            assertEquals(ApiKeyState.MISSING, service.status.value.keyState)
            assertEquals(AiResult.Failure(AiError.NO_KEY), service.send(request()))
        }
}
