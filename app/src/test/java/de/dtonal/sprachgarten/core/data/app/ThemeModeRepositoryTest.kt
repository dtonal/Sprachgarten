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

    @Test
    fun `without a stored choice the app follows the system`() {
        assertEquals(ThemeMode.SYSTEM, ThemeModeRepository(MemoryStore()).mode.value)
    }

    @Test
    fun `a choice applies at once and is stored`() {
        val store = MemoryStore()
        val repository = ThemeModeRepository(store)

        repository.select(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, repository.mode.value)
        assertEquals("DARK", store.stored)
    }

    @Test
    fun `the stored choice is restored after a restart`() {
        val store = MemoryStore()
        ThemeModeRepository(store).select(ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, ThemeModeRepository(store).mode.value)
    }

    @Test
    fun `an unknown stored value falls back to the system`() {
        assertEquals(ThemeMode.SYSTEM, ThemeModeRepository(MemoryStore("SEPIA")).mode.value)
    }
}
