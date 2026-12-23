package de.dtonal.sprachgarten.core.ui.licenses

import de.dtonal.sprachgarten.core.data.app.AppVersion
import de.dtonal.sprachgarten.core.data.app.AppVersionRepository
import de.dtonal.sprachgarten.core.data.licenses.LibraryLicense
import de.dtonal.sprachgarten.core.data.licenses.LibraryLicenseRepository
import de.dtonal.sprachgarten.core.data.licenses.ThirdPartyLibrary
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.session.FakeLexicon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class LicensesViewModelTest {
    private val elelex =
        LexiconSource("es", "ELELex", "CC BY-NC-SA 4.0", "https://example.org/elelex", "ELELex, CEFRLex")
    private val second = LexiconSource("es", "Zweite Quelle", "CC0")
    private val kelly = LexiconSource("sv", "Kelly", "CC BY 4.0", "https://example.org/kelly")
    private val fsrs = ThirdPartyLibrary("open-spaced-repetition:py-fsrs", "py-fsrs", "6.3.4", licenses = listOf(MIT))
    private val room = ThirdPartyLibrary("androidx.room:room-runtime", "Room-Runtime", "2.8.5")

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    @Test
    fun `shows the versions of the app and of the lexicon`() =
        runTest {
            val state = viewModel().state.value

            assertEquals(AppVersion(name = "1.2", code = 3), state.appVersion)
            assertEquals(1, state.lexiconVersion)
        }

    @Test
    fun `lexicon sources are grouped by language in the order of the lexicon`() =
        runTest {
            val state = viewModel(sources = listOf(elelex, second, kelly)).state.value

            assertFalse(state.loading)
            assertEquals(
                listOf(LexiconSourceGroup("es", listOf(elelex, second)), LexiconSourceGroup("sv", listOf(kelly))),
                state.lexiconSources,
            )
        }

    @Test
    fun `a lexicon without sources loads without them`() =
        runTest {
            val state = viewModel(sources = emptyList()).state.value

            assertFalse(state.loading)
            assertTrue(state.lexiconSources.isEmpty())
            assertEquals(listOf(fsrs, room), state.libraries)
        }

    @Test
    fun `libraries come as the repository lists them`() =
        runTest {
            assertEquals(listOf(fsrs, room), viewModel().state.value.libraries)
        }

    @Test
    fun `stays loading until both lists are there`() =
        runTest {
            val state = LicensesViewModel(FakeLexicon(emptyList()), NeverLoading, FakeAppVersion).state.value

            assertTrue(state.loading)
            assertTrue(state.libraries.isEmpty())
            assertNull(state.appVersion)
        }

    @Test
    fun `toggling a library shows its license text, toggling again hides it`() =
        runTest {
            val viewModel = viewModel()

            viewModel.toggleLibrary(fsrs.id)
            assertEquals(fsrs.id, viewModel.state.value.expandedLibraryId)

            viewModel.toggleLibrary(room.id)
            assertEquals(room.id, viewModel.state.value.expandedLibraryId)

            viewModel.toggleLibrary(room.id)
            assertNull(viewModel.state.value.expandedLibraryId)
        }

    private fun viewModel(sources: List<LexiconSource> = listOf(elelex)) =
        LicensesViewModel(
            lexicon = FakeLexicon(entries = emptyList(), sources = sources),
            libraryLicenses = FakeLibraries(listOf(fsrs, room)),
            appVersions = FakeAppVersion,
        )

    private class FakeLibraries(
        private val libraries: List<ThirdPartyLibrary>,
    ) : LibraryLicenseRepository {
        override suspend fun libraries() = libraries
    }

    private object FakeAppVersion : AppVersionRepository {
        override suspend fun releases() = emptyList<Nothing>()

        override fun appVersion() = AppVersion(name = "1.2", code = 3)
    }

    private object NeverLoading : LibraryLicenseRepository {
        override suspend fun libraries(): List<ThirdPartyLibrary> = kotlinx.coroutines.awaitCancellation()
    }

    private companion object {
        val MIT = LibraryLicense("MIT License", text = "MIT License")
    }
}
