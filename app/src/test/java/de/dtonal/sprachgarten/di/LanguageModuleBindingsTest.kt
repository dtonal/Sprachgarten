package de.dtonal.sprachgarten.di

import de.dtonal.sprachgarten.lang.api.LanguageModules
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageModuleBindingsTest {
    @Test
    fun `binds Spanish and Swedish under their language tags`() {
        val modules =
            LanguageModules(setOf(LanguageModuleBindings.spanish(), LanguageModuleBindings.swedish()))

        assertEquals(setOf("es-ES", "sv-SE"), modules.languageTags)
        assertEquals("es-ES", modules["es-ES"].languageTag)
        assertEquals("sv-SE", modules["sv-SE"].languageTag)
    }
}
