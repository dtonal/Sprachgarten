package de.dtonal.sprachgarten.core.ui.words

import de.dtonal.sprachgarten.core.learner.WordKind
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/** Taking over suggestions field by field into the input form (doc-3 E20, SG-86). */
class WordDraftTest {
    private val draft = WordDraft(lemma = "mesa", hint = "Möbel")

    @Test
    fun `each suggestion fills only its own field`() {
        val kind = draft.accept(WordSuggestionItem.Kind(WordKind(PartOfSpeech.NOUN)))
        val article = kind.accept(WordSuggestionItem.Article(Gender.FEMININE, "la"))
        val meaning = article.accept(WordSuggestionItem.MainMeaning("der Tisch"))

        assertEquals(draft.copy(kind = PartOfSpeech.NOUN.ordinal), kind)
        assertEquals(kind.copy(gender = Gender.FEMININE, article = "la"), article)
        assertEquals(article.copy(meaning = "der Tisch"), meaning)
        assertEquals("Möbel", meaning.hint)
    }

    @Test
    fun `a phrase is the entry after the parts of speech`() {
        val phrase = draft.accept(WordSuggestionItem.Kind(WordKind(null)))

        assertEquals(WordDraft.PHRASE, phrase.kind)
        assertNull(phrase.partOfSpeech)
        assertEquals(WordKind(null), phrase.wordKind)
    }

    @Test
    fun `further meanings, forms and sentences are added to what is typed`() {
        val typed = draft.copy(meanings = "die Tafel", forms = "pl = mesas", examples = "Una [[mesa]]. = Ein Tisch.")

        val result =
            typed
                .accept(WordSuggestionItem.FurtherMeaning("die Tafel"))
                .accept(WordSuggestionItem.FurtherMeaning("das Essen"))
                .accept(WordSuggestionItem.Form(FormCell("pl", "mesitas", emptySet())))
                .accept(WordSuggestionItem.Example(ExampleSentence("La [[mesa]] es roja.", "Der Tisch ist rot.")))

        assertEquals("die Tafel\ndas Essen", result.meanings)
        // A suggested form replaces the typed form of the same cell.
        assertEquals("pl = mesitas", result.forms)
        assertEquals("Una [[mesa]]. = Ein Tisch.\nLa [[mesa]] es roja. = Der Tisch ist rot.", result.examples)
        assertEquals(true, result.more)
    }

    @Test
    fun `a sentence taken over keeps its units until its line is changed`() {
        val sentence = ExampleSentence("La [[mesa]] es roja.", "Der Tisch ist rot.", units = setOf("es.verb.ser"))
        val filled =
            WordDraft(
                lemma = "mesa",
                kind = PartOfSpeech.NOUN.ordinal,
                gender = Gender.FEMININE,
                article = "la",
                meaning = "der Tisch",
            ).accept(WordSuggestionItem.Example(sentence))

        val saved = filled.toWord()
        val edited = filled.copy(examples = "La [[mesa]] es roja. = Der Tisch ist rot!").toWord()

        assertEquals(setOf("es.verb.ser"), saved.examples.single().units)
        assertEquals(emptySet<String>(), edited.examples.single().units)
    }

    @Test
    fun `the form is checked like a word typed by hand`() {
        assertThrows(IllegalArgumentException::class.java) { draft.copy(meaning = "der Tisch").toWord() }
        assertThrows(IllegalArgumentException::class.java) {
            draft
                .copy(
                    kind = PartOfSpeech.NOUN.ordinal,
                    meaning = "der Tisch",
                    gender = Gender.FEMININE,
                    article = "el",
                ).toWord()
        }
        assertEquals(
            "mesa",
            draft
                .copy(
                    kind = PartOfSpeech.NOUN.ordinal,
                    meaning = "der Tisch",
                    gender = Gender.FEMININE,
                    article = "la",
                ).toWord()
                .lemma,
        )
    }
}
