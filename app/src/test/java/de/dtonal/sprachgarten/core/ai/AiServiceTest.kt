package de.dtonal.sprachgarten.core.ai

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class AiServiceTest {
    private val client = FakeAiClient()

    @Test
    fun `failed suggestions exhaust only the word limit and both counters survive until day start`() =
        runTest {
            val store = InMemoryQuotaStore()
            val clock = MutableClock(MORNING)
            val keys = InMemoryApiKeyStore("fake-offline")
            val words = request(AiRequestKind.WORD_SUGGESTION)
            val offline = AiResult.Failure(AiError.NO_NETWORK)
            val blocked = AiResult.Failure(AiError.DAILY_LIMIT_REACHED)
            val service = service(client, keys, quota(store, clock))
            repeat(100) { assertEquals(offline, service.send(words)) }
            assertEquals(blocked, service.send(words))
            assertEquals(offline, service.send(photoRequest()))
            assertEquals(offline, service.send(request(AiRequestKind.CONNECTION_TEST)))
            assertEquals(offline, service.send(request(AiRequestKind.GAP_SENTENCES)))
            repeat(17) { assertEquals(offline, service.send(request())) }
            val restarted = service(client, keys, quota(store, clock))
            assertEquals(blocked, restarted.send(request()))
            assertEquals(blocked, restarted.send(words))
            assertEquals(120, client.requests.size)
            clock.now = MORNING + java.time.Duration.ofHours(18)
            restarted.refreshStatus()
            assertEquals(AiStatus(ApiKeyState.SET, 0, 20, 0, 100), restarted.status.value)
            assertEquals(offline, restarted.send(words))
            assertEquals(offline, restarted.send(request()))
        }

    @Test
    fun `full learning quota still allows suggestions`() =
        runTest {
            val service = service(client, InMemoryApiKeyStore("sk-test"), quota(limit = 0))
            assertTrue(service.send(request(AiRequestKind.WORD_SUGGESTION)) is AiResult.Success)
            assertEquals(1, service.status.value!!.wordsUsedToday)
        }

    @Test
    fun `sends the request with the stored key and counts it`() =
        runTest {
            val keys = InMemoryApiKeyStore("sk-test")
            val service = service(client, keys, quota())

            val result = service.send(request())

            assertEquals(FakeAiClient.SAMPLE_STORY, (result as AiResult.Success).response.text)
            assertEquals(1, client.requests.size)
            assertEquals(
                AiStatus(ApiKeyState.SET, usedToday = 1, dailyLimit = 20, wordsUsedToday = 0, wordLimit = 100),
                service.status.value,
            )
        }

    @Test
    fun `without a key nothing is sent and nothing counted`() =
        runTest {
            val service = service(client, InMemoryApiKeyStore(), quota())

            assertEquals(AiResult.Failure(AiError.NO_KEY), service.send(request()))
            assertTrue(client.requests.isEmpty())
            assertEquals(0, service.status.value!!.usedToday)
        }

    @Test
    fun `a rejected key is marked and not sent again`() =
        runTest {
            val keys = InMemoryApiKeyStore("fake-401")
            val service = service(client, keys, quota())

            assertEquals(AiResult.Failure(AiError.KEY_REJECTED), service.send(request()))
            assertEquals(ApiKeyState.REJECTED, service.status.value!!.keyState)

            assertEquals(AiResult.Failure(AiError.KEY_REJECTED), service.send(request()))
            assertEquals(1, client.requests.size)
        }

    @Test
    fun `a new key replaces the rejected one`() =
        runTest {
            val keys = InMemoryApiKeyStore("fake-401")
            val service = service(client, keys, quota())
            service.send(request())

            service.saveKey(" sk-new\n")

            assertEquals(ApiKeyState.SET, service.status.value!!.keyState)
            assertTrue(service.send(request()) is AiResult.Success)
            assertEquals("sk-new", keys.key)
        }

    @Test
    fun `with the daily limit reached nothing is sent`() =
        runTest {
            val service = service(client, InMemoryApiKeyStore("sk-test"), quota(limit = 2))
            repeat(2) { service.send(request()) }

            assertEquals(AiResult.Failure(AiError.DAILY_LIMIT_REACHED), service.send(request()))
            assertEquals(2, client.requests.size)
            assertTrue(service.status.value!!.limitReached)
        }

    @Test
    fun `failed requests count against the daily limit`() =
        runTest {
            val service = service(client, InMemoryApiKeyStore("fake-offline"), quota(limit = 2))

            assertEquals(AiResult.Failure(AiError.NO_NETWORK), service.send(request()))
            assertEquals(AiResult.Failure(AiError.NO_NETWORK), service.send(request()))

            assertEquals(AiResult.Failure(AiError.DAILY_LIMIT_REACHED), service.send(request()))
            assertEquals(ApiKeyState.SET, service.status.value!!.keyState)
        }

    @Test
    fun `the status is counted on refresh`() =
        runTest {
            val quota = quota()
            quota.tryAcquire(AiRequestKind.STORY)
            val service = service(client, InMemoryApiKeyStore(), quota)
            assertNull(service.status.value)

            service.refreshStatus()

            assertEquals(
                AiStatus(ApiKeyState.MISSING, usedToday = 1, dailyLimit = 20, wordsUsedToday = 0, wordLimit = 100),
                service.status.value,
            )
        }

    @Test
    fun `a key saved while a request runs is not marked by its 401`() =
        runTest {
            val answer = CompletableDeferred<AiResult>()
            val slowClient =
                object : AiClient {
                    override val provider = AiProvider.FAKE

                    override suspend fun send(
                        request: AiRequest,
                        apiKey: String,
                    ) = answer.await()
                }
            val keys = InMemoryApiKeyStore("sk-ant-old")
            val service = service(slowClient, keys)

            val running = async { service.send(request()) }
            runCurrent()
            service.saveKey("sk-ant-new")
            answer.complete(AiResult.Failure(AiError.KEY_REJECTED))

            assertEquals(AiResult.Failure(AiError.KEY_REJECTED), running.await())
            assertEquals(ApiKeyState.SET, service.status.value!!.keyState)
        }

    @Test
    fun `a photo lesson goes with its image the same way, with key and daily count`() =
        runTest {
            val service = service(client, InMemoryApiKeyStore("sk-test"), quota())

            val result = service.send(photoRequest())

            assertEquals(FakeAiClient.SAMPLE_PHOTO_LESSON, (result as AiResult.Success).response.text)
            assertEquals(AiImage(TEST_IMAGE_BYTES), client.requests.single().image)
            assertEquals(1, service.status.value!!.usedToday)
        }

    @Test
    fun `a photo lesson is not sent without a key or with the daily limit reached`() =
        runTest {
            assertEquals(
                AiResult.Failure(AiError.NO_KEY),
                service(client, InMemoryApiKeyStore(), quota()).send(photoRequest()),
            )
            val full = service(client, InMemoryApiKeyStore("sk-test"), quota(limit = 0))
            assertEquals(AiResult.Failure(AiError.DAILY_LIMIT_REACHED), full.send(photoRequest()))
            assertTrue(client.requests.isEmpty())
        }

    @Test
    fun `removing the key stops all requests`() =
        runTest {
            val service = service(client, InMemoryApiKeyStore("sk-test"), quota())

            service.removeKey()

            assertEquals(ApiKeyState.MISSING, service.status.value!!.keyState)
            assertEquals(AiResult.Failure(AiError.NO_KEY), service.send(request()))
        }
}
