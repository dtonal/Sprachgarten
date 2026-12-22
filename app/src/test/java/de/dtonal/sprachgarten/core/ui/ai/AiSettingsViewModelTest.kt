package de.dtonal.sprachgarten.core.ui.ai

import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.ai.AiRequestKind
import de.dtonal.sprachgarten.core.ai.ApiKeyState
import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.ai.InMemoryApiKeyStore
import de.dtonal.sprachgarten.core.ai.service
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class AiSettingsViewModelTest {
    private val client = FakeAiClient()

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    @Test
    fun `shows the state of the key and the requests of today`() =
        runTest {
            val viewModel = viewModel(InMemoryApiKeyStore())
            viewModel.refresh()
            val state = viewModel.state.value

            assertEquals(ApiKeyState.MISSING, state.status?.keyState)
            assertEquals(0, state.status?.usedToday)
            assertEquals(20, state.status?.dailyLimit)
        }

    @Test
    fun `saving a key sets it, blank input is ignored`() =
        runTest {
            val keys = InMemoryApiKeyStore()
            val viewModel = viewModel(keys)
            viewModel.refresh()

            viewModel.saveKey("  \n")
            assertEquals(
                ApiKeyState.MISSING,
                viewModel.state.value.status
                    ?.keyState,
            )

            viewModel.saveKey("sk-ant-abc")
            assertEquals(
                ApiKeyState.SET,
                viewModel.state.value.status
                    ?.keyState,
            )
            assertEquals("sk-ant-abc", keys.key)
            assertEquals(false, viewModel.state.value.saving)
        }

    @Test
    fun `removing the key`() =
        runTest {
            val viewModel = viewModel(InMemoryApiKeyStore("sk-ant-abc"))

            viewModel.removeKey()

            assertEquals(
                ApiKeyState.MISSING,
                viewModel.state.value.status
                    ?.keyState,
            )
        }

    @Test
    fun `the connection test sends one short request and counts it`() =
        runTest {
            val viewModel = viewModel(InMemoryApiKeyStore("sk-ant-abc"))

            viewModel.testConnection()

            assertEquals(ConnectionTest.Succeeded, viewModel.state.value.test)
            assertEquals(listOf(AiRequestKind.CONNECTION_TEST), client.requests.map { it.kind })
            assertEquals(
                1,
                viewModel.state.value.status
                    ?.usedToday,
            )
        }

    @Test
    fun `a rejected key shows in the test and in the state`() =
        runTest {
            val viewModel = viewModel(InMemoryApiKeyStore("fake-401"))

            viewModel.testConnection()

            assertEquals(ConnectionTest.Failed(AiError.KEY_REJECTED), viewModel.state.value.test)
            assertEquals(
                ApiKeyState.REJECTED,
                viewModel.state.value.status
                    ?.keyState,
            )
        }

    @Test
    fun `the request of the test carries no data of the learner`() {
        val request = AiSettingsViewModel.CONNECTION_TEST
        assertTrue(request.jsonSchema == null && request.input.length < 50)
    }

    @Test
    fun `a key that cannot be stored shows an error`() =
        runTest {
            val keys = InMemoryApiKeyStore().apply { failSave = true }
            val viewModel = viewModel(keys)

            viewModel.saveKey("sk-ant-abc")

            assertTrue(viewModel.state.value.saveFailed)
            assertEquals(false, viewModel.state.value.saving)
            assertNull(keys.key)
        }

    @Test
    fun `while the test runs the key cannot change`() =
        runTest {
            val keys = InMemoryApiKeyStore("sk-ant-abc")
            val viewModel = AiSettingsViewModel(service(FakeAiClient(delayMillis = 1_000), keys))

            viewModel.testConnection()
            assertTrue(viewModel.state.value.keyLocked)
            viewModel.saveKey("sk-ant-new")
            viewModel.removeKey()

            assertEquals("sk-ant-abc", keys.key)
        }

    private fun viewModel(keys: InMemoryApiKeyStore) = AiSettingsViewModel(service(client, keys))
}
