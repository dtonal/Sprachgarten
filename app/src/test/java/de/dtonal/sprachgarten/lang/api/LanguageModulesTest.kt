package de.dtonal.sprachgarten.lang.api

import de.dtonal.sprachgarten.core.model.Gender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class LanguageModulesTest {
    private class FakeModule(
        override val languageTag: String,
    ) : LanguageModule {
        override val recognizedArticles = emptySet<String>()

        override val specialCharacters = emptyList<String>()

        override fun foldAccents(text: String) = text

        override fun acceptedArticles(
            genders: List<Gender>,
            explicitArticles: List<String>,
        ) = explicitArticles

        override fun displayArticles(
            genders: List<Gender>,
            explicitArticles: List<String>,
        ) = explicitArticles.take(1)
    }

    private val first = FakeModule("xx-XX")
    private val second = FakeModule("yy-YY")

    @Test
    fun `finds modules by language tag`() {
        val modules = LanguageModules(setOf(first, second))

        assertSame(first, modules["xx-XX"])
        assertSame(second, modules["yy-YY"])
        assertEquals(setOf("xx-XX", "yy-YY"), modules.languageTags)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `fails for an unknown language tag`() {
        LanguageModules(setOf(first))["zz-ZZ"]
    }

    @Test(expected = IllegalArgumentException::class)
    fun `fails if two modules have the same tag`() {
        LanguageModules(setOf(first, FakeModule("xx-XX")))
    }
}
