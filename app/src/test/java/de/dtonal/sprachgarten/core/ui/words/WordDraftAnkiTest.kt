package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** The own-word form filled from a note of AnkiDroid (SG-81.3). */
internal class WordDraftAnkiTest {
    @Test
    fun `a leading article makes a noun with its gender`() {
        val draft = WordDraft.fromAnki("La mesa", "der Tisch")

        assertEquals("mesa", draft.lemma)
        assertEquals(PartOfSpeech.NOUN, draft.partOfSpeech)
        assertEquals(Gender.FEMININE, draft.gender)
        assertEquals("la", draft.article)
        assertEquals("der Tisch", draft.meaning)
        assertFalse(draft.reserve)
    }

    @Test
    fun `several German meanings go to the main meaning and the others`() {
        val draft = WordDraft.fromAnki(" charlar ", "plaudern; quatschen / reden")

        assertEquals("charlar", draft.lemma)
        assertEquals(-1, draft.kind)
        assertEquals("plaudern", draft.meaning)
        assertEquals("quatschen\nreden", draft.meanings)
    }

    @Test
    fun `a word alone is not taken as an article`() {
        assertEquals("el", WordDraft.fromAnki("el", "der").lemma)
        assertEquals(null, WordDraft.fromAnki("el", "der").gender)
    }
}
