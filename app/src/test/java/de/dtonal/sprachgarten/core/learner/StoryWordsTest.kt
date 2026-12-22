package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.AiEs.ADJ
import de.dtonal.sprachgarten.core.learner.AiEs.PERF
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tappable words of a story, doc-12 I3.3. */
class StoryWordsTest {
    private val words = StoryWords(AiEs.index, AiEs.catalog, AiEs.learner)
    private val glossary = listOf(GlossaryEntry("perro", "perro", "der Hund"))

    private fun split(
        sentence: String,
        names: List<String> = listOf("Ana"),
        targets: Set<String> = emptySet(),
    ) = words.split(sentence, names, glossary, targets)

    @Test
    fun `tokens keep their punctuation and point to their word`() {
        val sentence = split("¿Ana habla con el perro?")

        assertEquals(listOf("¿Ana", "habla", "con", "el", "perro?"), sentence.tokens.map { it.text })
        assertNull("A name is no word", sentence.tokens[0].word)
        assertEquals(listOf("habla", "con", "el", "perro"), sentence.words.map { it.form })
        assertEquals(listOf(null, 0, 1, 2, 3), sentence.tokens.map { it.word })
    }

    @Test
    fun `an inflected form shows base form, meaning and cell from the lexicon`() {
        val info = split("Ana habla.", targets = setOf(AiEs.hablar.id)).words.single().info

        assertEquals(
            WordInfo.Lexicon(
                AiEs.hablar.id,
                "hablar",
                "sprechen",
                listOf("él / ella / usted · Präsens"),
                target = true,
            ),
            info,
        )
    }

    @Test
    fun `a noun shows its article and no cell`() {
        val info = split("Mi casa.").words.last().info as WordInfo.Lexicon

        assertEquals("la casa", info.baseForm)
        assertEquals("das Haus", info.meaning)
        assertEquals(emptyList<String>(), info.cells)
    }

    @Test
    fun `a word the learner does not know still shows the lexicon before the glossary`() {
        val sentence = words.split("Un café.", emptyList(), listOf(GlossaryEntry("café", "café", "Kaffee")), emptySet())

        assertEquals(
            WordInfo.Lexicon(AiEs.cafe.id, "el café", "das Café", emptyList(), false),
            sentence.words.last().info,
        )
    }

    @Test
    fun `a word missing from the lexicon shows the glossary`() {
        assertEquals(WordInfo.Glossary("perro", "der Hund"), split("El perro.").words.last().info)
    }

    @Test
    fun `a word neither lexicon nor glossary know has no data`() {
        assertNull(split("El gato.").words.last().info)
    }

    @Test
    fun `a form of several words covers all its tokens`() {
        val state = AiEs.learner.copy(unlockedUnits = AiEs.learner.unlockedUnits + PERF)
        val sentence =
            StoryWords(
                AiEs.index,
                AiEs.catalog,
                state,
            ).split("Hoy he hablado.", emptyList(), emptyList(), emptySet())

        assertEquals(listOf(0, 1, 1), sentence.tokens.map { it.word })
        assertEquals(listOf("yo · Perfekt"), (sentence.words[1].info as WordInfo.Lexicon).cells)
    }

    @Test
    fun `a form with several cells names all of them`() {
        val info = split("Hablamos.").words.single().info as WordInfo.Lexicon

        assertEquals(listOf("nosotros · Indefinido", "nosotros · Präsens"), info.cells)
    }

    /** Own words known to the learner (SG-89): an adjective with a form, and three that meet other sources. */
    private val own =
        mapOf(
            "personal:es:bonito" to
                PersonalWord(
                    "bonito",
                    PartOfSpeech.ADJECTIVE,
                    listOf("hübsch"),
                    forms = listOf(FormCell("f.sg", "bonita", setOf(ADJ))),
                ),
            "personal:es:casa" to PersonalWord("casa", PartOfSpeech.NOUN, listOf("das Zuhause"), Gender.FEMININE, "la"),
            "personal:es:cafe" to PersonalWord("café", PartOfSpeech.NOUN, listOf("der Kaffee"), Gender.MASCULINE, "el"),
            "personal:es:perro" to PersonalWord("perro", PartOfSpeech.NOUN, listOf("der Hund (eigen)")),
        )

    private val withOwn: StoryWords =
        run {
            val state = AiEs.learner.copy(knownEntries = AiEs.learner.knownEntries + own.keys)
            val entries = own.map { (id, word) -> word.trainingEntry(id, null, AiEs.catalog, state.knownEntries) }
            StoryWords(
                FormIndex(
                    AiEs.entries + entries,
                    AiEs.tables + own.mapValues { it.value.forms },
                    SpanishLanguageModule,
                ),
                AiEs.catalog,
                state,
                own.keys,
            )
        }

    private fun splitOwn(sentence: String) = withOwn.split(sentence, listOf("Ana"), glossary, emptySet())

    @Test
    fun `an own word and its form show the own data`() {
        val words = splitOwn("Mi casa es bonita y bonito.").words

        assertEquals(
            WordInfo.Personal(
                "personal:es:bonito",
                "bonito",
                "hübsch",
                listOf(SpanishLanguageModule.cellLabel("f.sg")),
            ),
            words[3].info,
        )
        assertEquals(WordInfo.Personal("personal:es:bonito", "bonito", "hübsch", emptyList()), words[5].info)
    }

    @Test
    fun `the lexicon comes before a known own word of the same form`() {
        val info = splitOwn("Mi casa.").words.last().info

        assertEquals(WordInfo.Lexicon(AiEs.casa.id, "la casa", "das Haus", emptyList(), false), info)
    }

    @Test
    fun `a known own word comes before a lexicon entry the learner does not know`() {
        val info = splitOwn("Un café.").words.last().info

        assertEquals(WordInfo.Personal("personal:es:cafe", "el café", "der Kaffee", emptyList()), info)
    }

    @Test
    fun `an own word comes before the glossary`() {
        val info = splitOwn("El perro.").words.last().info

        assertEquals(WordInfo.Personal("personal:es:perro", "perro", "der Hund (eigen)", emptyList()), info)
    }
}
