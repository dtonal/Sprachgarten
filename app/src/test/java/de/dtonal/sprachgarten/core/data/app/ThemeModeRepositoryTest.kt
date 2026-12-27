package de.dtonal.sprachgarten.core.data.app

import de.dtonal.sprachgarten.core.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

internal class ThemeModeRepositoryTest {
    private class MemoryStore(
        var stored: String? = null,
    ) : ThemeModeStore {
        override fun load(): String? = stored

        override fun save(name: String) {
            stored = name
        }
    }

    /** Records what the system was told, in order. */
    private class RecordingNightMode : AppNightMode {
        val applied = mutableListOf<ThemeMode>()

        override fun apply(mode: ThemeMode) {
            applied += mode
        }
    }

    private fun repository(
        store: ThemeModeStore = MemoryStore(),
        nightMode: AppNightMode = RecordingNightMode(),
    ) = ThemeModeRepository(store, nightMode)

    @Test
    fun `without a stored choice the app follows the system`() {
        assertEquals(ThemeMode.SYSTEM, repository().mode.value)
    }

    @Test
    fun `the stored choice is handed to the system at start`() {
        val nightMode = RecordingNightMode()

        repository(MemoryStore("DARK"), nightMode)

        assertEquals(listOf(ThemeMode.DARK), nightMode.applied)
    }

    @Test
    fun `without a stored choice the system is told to follow the device`() {
        // Resets a mode the system may still keep after the app data was cleared.
        val nightMode = RecordingNightMode()

        repository(nightMode = nightMode)

        assertEquals(listOf(ThemeMode.SYSTEM), nightMode.applied)
    }

    @Test
    fun `a choice is handed to the system`() {
        val nightMode = RecordingNightMode()
        val repository = repository(MemoryStore("LIGHT"), nightMode)

        repository.select(ThemeMode.SYSTEM)

        assertEquals(listOf(ThemeMode.LIGHT, ThemeMode.SYSTEM), nightMode.applied)
    }

    @Test
    fun `a choice applies at once and is stored`() {
        val store = MemoryStore()
        val repository = repository(store)

        repository.select(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, repository.mode.value)
        assertEquals("DARK", store.stored)
    }

    @Test
    fun `the stored choice is restored after a restart`() {
        val store = MemoryStore()
        repository(store).select(ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, repository(store).mode.value)
    }

    @Test
    fun `an unknown stored value falls back to the system`() {
        assertEquals(ThemeMode.SYSTEM, repository(MemoryStore("SEPIA")).mode.value)
    }
}
