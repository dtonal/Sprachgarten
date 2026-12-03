package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.NearMissCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LearnerConvertersTest {
    private val converters = LearnerConverters()

    @Test
    fun `instant round trip keeps milliseconds`() {
        assertEquals(T0, converters.millisToInstant(converters.instantToMillis(T0)))
    }

    @Test
    fun `null instant stays null`() {
        assertNull(converters.instantToMillis(null))
        assertNull(converters.millisToInstant(null))
    }

    @Test
    fun `categories are stored as sorted enum names`() {
        val categories = setOf(NearMissCategory.TYPO, NearMissCategory.DIACRITIC)
        val text = converters.categoriesToText(categories)

        assertEquals("DIACRITIC,TYPO", text)
        assertEquals(categories, converters.textToCategories(text))
    }

    @Test
    fun `no categories are stored as empty text`() {
        assertEquals("", converters.categoriesToText(emptySet()))
        assertEquals(emptySet<NearMissCategory>(), converters.textToCategories(""))
    }

    @Test
    fun `all categories round trip`() {
        val all = NearMissCategory.entries.toSet()
        assertEquals(all, converters.textToCategories(converters.categoriesToText(all)))
    }
}
