package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.SearchWord
import org.junit.Assert.assertEquals
import org.junit.Test

/** Matching made-up Anki notes against the vocabulary (doc-3 E21, SG-81.2). */
internal class AnkiNoteMatcherTest {
    private val words =
        listOf(
            SearchWord("es-1", "casa", PartOfSpeech.NOUN, listOf("das Haus"), articles = listOf("la")),
            SearchWord("es-2", "perro", PartOfSpeech.NOUN, listOf("der Hund"), articles = listOf("el")),
            SearchWord("es-3", "hablar", PartOfSpeech.VERB, listOf("sprechen", "reden"), forms = listOf("hablo")),
            SearchWord("es-4", "banco", PartOfSpeech.NOUN, listOf("die Bank"), articles = listOf("el")),
            SearchWord("es-5", "banco", PartOfSpeech.NOUN, listOf("die Bank", "die Sitzbank"), hint = "Sitz"),
            SearchWord("es-6", "¿qué tal?", null, listOf("wie geht's?")),
            SearchWord(
                "personal:es:x",
                "charlar",
                PartOfSpeech.VERB,
                listOf("plaudern"),
                alternatives = listOf("platicar"),
            ),
            SearchWord("es-7", "sí", PartOfSpeech.ADVERB, listOf("ja")),
            SearchWord("es-8", "ja", PartOfSpeech.INTERJECTION, listOf("haha")),
        )
    private val matcher = AnkiNoteMatcher(words)

    private fun unique(
        entryId: String,
        spanishField: Int,
    ) = AnkiMatch.Unique(AnkiCandidate(entryId, spanishField))

    @Test
    fun `Spanish in front or at the back is found`() {
        assertEquals(unique("es-1", 0), matcher.match(listOf("la casa", "das Haus")))
        assertEquals(unique("es-2", 1), matcher.match(listOf("der Hund", "el perro")))
    }

    @Test
    fun `bare lemma, German without article, case and spaces do not matter`() {
        assertEquals(unique("es-1", 0), matcher.match(listOf("Casa", "Haus")))
        assertEquals(unique("es-2", 1), matcher.match(listOf("  Hund ", "PERRO")))
    }

    @Test
    fun `alternatives, forms and phrases count on the Spanish side`() {
        assertEquals(unique("personal:es:x", 0), matcher.match(listOf("platicar", "plaudern")))
        assertEquals(unique("es-3", 0), matcher.match(listOf("hablo", "sprechen")))
        assertEquals(unique("es-6", 1), matcher.match(listOf("wie geht's?", "¿Qué tal?")))
    }

    @Test
    fun `several German meanings are separated by comma, semicolon and slash`() {
        assertEquals(unique("es-3", 0), matcher.match(listOf("hablar", "reden, plaudern")))
        assertEquals(unique("es-3", 1), matcher.match(listOf("quatschen; reden", "hablar")))
        assertEquals(unique("es-3", 1), matcher.match(listOf("sprechen/sagen", "hablar")))
    }

    @Test
    fun `HTML markup and entities are removed`() {
        assertEquals(unique("es-1", 0), matcher.match(listOf("<b>la&nbsp;casa</b>", "das Haus<br>")))
        assertEquals(unique("es-6", 0), matcher.match(listOf("&#191;qu&#233; tal?", "wie geht&apos;s?")))
        assertEquals("¿qué tal?", AnkiNoteMatcher.plainText("&#191;qu&#xe9; tal?"))
        assertEquals("a & b", AnkiNoteMatcher.plainText("<div>a &amp; b</div>"))
    }

    @Test
    fun `an invalid character reference stays as typed`() {
        assertEquals("a&#1114112;b", AnkiNoteMatcher.plainText("a&#1114112;b"))
        assertEquals("&#x110000;", AnkiNoteMatcher.plainText("&#x110000;"))
        assertEquals(AnkiMatch.NoMatch, matcher.match(listOf("&#99999999999;", "&#x110000;")))
    }

    @Test
    fun `a lexicon meaning with a separator is found whole and by its parts`() {
        val words = listOf(SearchWord("es-x", "vale", null, listOf("okay, einverstanden")))

        assertEquals(unique("es-x", 0), AnkiNoteMatcher(words).match(listOf("vale", "einverstanden")))
        assertEquals(unique("es-x", 0), AnkiNoteMatcher(words).match(listOf("vale", "okay, einverstanden")))
    }

    @Test
    fun `two entries that fit both sides are ambiguous`() {
        assertEquals(
            AnkiMatch.Ambiguous(listOf(AnkiCandidate("es-4", 0), AnkiCandidate("es-5", 0))),
            matcher.match(listOf("banco", "Bank")),
        )
    }

    @Test
    fun `a match in both directions at once is ambiguous`() {
        // "sí" = "ja" and "ja" = "haha": only one pair fits on both sides, so this stays unique.
        assertEquals(unique("es-7", 0), matcher.match(listOf("sí", "ja")))
        val words =
            listOf(SearchWord("es-a", "no", null, listOf("nein")), SearchWord("es-b", "nein", null, listOf("no")))
        assertEquals(
            AnkiMatch.Ambiguous(listOf(AnkiCandidate("es-a", 0), AnkiCandidate("es-b", 1))),
            AnkiNoteMatcher(words).match(listOf("no", "nein")),
        )
    }

    @Test
    fun `a hit on one side only goes to the review list with its candidates`() {
        assertEquals(
            AnkiMatch.OneSide(listOf(AnkiCandidate("es-1", 0))),
            matcher.match(listOf("casa", "das Heim")),
        )
        assertEquals(
            AnkiMatch.OneSide(listOf(AnkiCandidate("es-2", 0))),
            matcher.match(listOf("can", "Hund")),
        )
    }

    @Test
    fun `nothing that fits is no match`() {
        assertEquals(AnkiMatch.NoMatch, matcher.match(listOf("gato", "Katze")))
        assertEquals(AnkiMatch.NoMatch, matcher.match(listOf("", "")))
    }

    @Test
    fun `notes without exactly two fields are not supported`() {
        assertEquals(AnkiMatch.Unsupported, matcher.match(listOf("casa")))
        assertEquals(AnkiMatch.Unsupported, matcher.match(listOf("casa", "Haus", "Beispiel")))
    }

    @Test
    fun `typical characters preset the Spanish side`() {
        assertEquals(1, AnkiNoteMatcher.likelySpanishField(listOf("der Bär", "el oso")))
        assertEquals(1, AnkiNoteMatcher.likelySpanishField(listOf("Jahr", "el año")))
        assertEquals(0, AnkiNoteMatcher.likelySpanishField(listOf("¿dónde?", "wo?")))
        assertEquals(1, AnkiNoteMatcher.likelySpanishField(listOf("Fuß", "pie")))
        assertEquals(0, AnkiNoteMatcher.likelySpanishField(listOf("mesa", "Tisch")))
    }
}
