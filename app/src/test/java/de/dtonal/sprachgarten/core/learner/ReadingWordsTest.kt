package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.ReadingAnswers.answer
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.glossaryWord
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.paragraph
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.sentence
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Matching the words of a reading text and the suggestions, doc-15 T4.2, T4.3 and T5.5. */
class ReadingWordsTest {
    private val words = ReadingWords(AiEs.index, AiEs.catalog, AiEs.learner)

    private val text =
        ReadingAnswers.text(
            answer(
                listOf(
                    paragraph(
                        sentence("Hoy Ana habla con el camarero."),
                        sentence("Pulpo con cachelos y grelos."),
                    ),
                    paragraph(
                        sentence("Llame a [Name], gracias."),
                        sentence("Ayer habló con Mar."),
                    ),
                ),
                listOf(
                    glossaryWord("cachelos", "cachelo", meaning = "die gekochte Kartoffel"),
                    glossaryWord("habló", "hablar", pos = "verb", gender = null, meaning = "sprach"),
                ),
            ),
        )

    private val assigned = words.assign(text)

    private fun targets(sentence: Int) = assigned.sentences[sentence].words.map { it.form to it.target }

    @Test
    fun `lexicon words point to their entry, with the data from the lexicon`() {
        val sentence = assigned.sentences[0]

        assertEquals(0, sentence.sentence)
        assertEquals(
            listOf(
                "hoy" to ReadingWordTarget.Entry(AiEs.hoy.id),
                "habla" to ReadingWordTarget.Entry(AiEs.hablar.id),
                "con" to ReadingWordTarget.Entry(AiEs.con.id),
                "el" to ReadingWordTarget.Entry(AiEs.el.id),
                "camarero" to ReadingWordTarget.Entry(AiEs.camarero.id),
            ),
            targets(0),
        )
        assertEquals("der Kellner", (sentence.words.last().info as WordInfo.Lexicon).meaning)
    }

    @Test
    fun `an unknown word with a capital letter inside a sentence is a name and cannot be tapped`() {
        val tokens = assigned.sentences[0].tokens

        assertEquals(listOf("Hoy", "Ana", "habla", "con", "el", "camarero."), tokens.map { it.text })
        assertEquals(listOf(0, null, 1, 2, 3, 4), tokens.map { it.word })
        assertNull(
            "Mar",
            assigned.sentences[3]
                .tokens
                .last()
                .word,
        )
    }

    @Test
    fun `the first word of a sentence stays tappable even if nothing knows it`() {
        assertEquals("pulpo" to ReadingWordTarget.None, targets(1).first())
        assertNull(
            assigned.sentences[1]
                .words
                .first()
                .info,
        )
    }

    @Test
    fun `a word missing from the lexicon falls back to the glossary, else to nothing`() {
        assertEquals("cachelos" to ReadingWordTarget.Glossary(0), targets(1)[2])
        assertEquals(WordInfo.Glossary("cachelo", "die gekochte Kartoffel"), assigned.sentences[1].words[2].info)
        assertEquals("grelos" to ReadingWordTarget.None, targets(1)[4])
    }

    @Test
    fun `placeholders cannot be tapped`() {
        val sentence = assigned.sentences[2]

        assertEquals(listOf("llame", "a", "gracias"), sentence.words.map { it.form })
        assertNull(sentence.tokens.single { it.text == "[Name]," }.word)
    }

    @Test
    fun `a glossary word whose lemma is in the lexicon counts as found`() {
        assertEquals("habló" to ReadingWordTarget.Entry(AiEs.hablar.id), targets(3)[1])
        assertEquals(mapOf(1 to AiEs.hablar.id), assigned.glossaryEntries)
        val info = assigned.sentences[3].words[1].info as WordInfo.Lexicon
        assertEquals("hablar", info.baseForm)
    }

    @Test
    fun `an own word in the index is found as such`() {
        val withOwn =
            ReadingWords(
                AiEs.index.plus(listOf(word("personal:es:grelo", "grelos", PartOfSpeech.NOUN, listOf("Stängelkohl")))),
                AiEs.catalog,
                AiEs.learner,
                setOf("personal:es:grelo"),
            )

        val target = withOwn.assign(text).sentences[1].words[4]

        assertEquals(ReadingWordTarget.Entry("personal:es:grelo"), target.target)
        assertEquals(WordInfo.Personal("personal:es:grelo", "grelos", "Stängelkohl", emptyList()), target.info)
    }

    /** Ranks for the suggestions: *café* is the most frequent. */
    private val ranked =
        FormIndex(
            AiEs.entries.map {
                when (it.id) {
                    AiEs.cafe.id -> it.copy(rank = 10)
                    AiEs.sol.id -> it.copy(rank = 20)
                    AiEs.casa.id -> it.copy(rank = 30)
                    AiEs.camarero.id -> it.copy(rank = 50)
                    else -> it
                }
            },
            AiEs.tables,
            SpanishLanguageModule,
        )

    private val lexiconText =
        ReadingAnswers.text(
            answer(listOf(paragraph(sentence("El camarero y el sol en la casa con el café."), sentence("Hay sol.")))),
        )

    private val known = ReadingEntryState(LearningStatus.IN_TRAINING)

    private fun states(vararg extra: Pair<String, ReadingEntryState>): Map<String, ReadingEntryState> =
        listOf(AiEs.el, AiEs.y, AiEs.en, AiEs.la, AiEs.con).associate { it.id to known } + extra

    private fun suggest(
        states: Map<String, ReadingEntryState>,
        rules: ReadingRules = ReadingRules.DEFAULT,
        personal: Set<String> = emptySet(),
        text: CheckedReadingText = lexiconText,
    ): ReadingSuggestions {
        val reading = ReadingWords(ranked, AiEs.catalog, AiEs.learner, personal, rules)
        return reading.suggestions(text, reading.assign(text), states)
    }

    @Test
    fun `new words are lexicon entries without progress, most frequent first, each once`() {
        val suggestions = suggest(states())

        assertEquals(listOf(AiEs.cafe.id, AiEs.sol.id, AiEs.casa.id, AiEs.camarero.id), suggestions.newWords)
    }

    @Test
    fun `known, held, ignored, reserved and own words are not suggested`() {
        val suggestions =
            suggest(
                states(
                    AiEs.cafe.id to ReadingEntryState(LearningStatus.MASTERED),
                    AiEs.sol.id to ReadingEntryState(mark = PhotoWordMark.PAUSED),
                    AiEs.casa.id to ReadingEntryState(reserved = true),
                ),
            )
        val ignoredAndOwn =
            suggest(
                states(AiEs.camarero.id to ReadingEntryState(LearningStatus.IGNORED)),
                personal = setOf(AiEs.cafe.id),
            )

        assertEquals(listOf(AiEs.camarero.id), suggestions.newWords)
        assertEquals(listOf(AiEs.sol.id, AiEs.casa.id), ignoredAndOwn.newWords)
    }

    @Test
    fun `the suggestions stop at their limits`() {
        val rules = ReadingRules(readingMaxSuggestions = 2, readingMaxWishSuggestions = 2)

        assertEquals(listOf(AiEs.cafe.id, AiEs.sol.id), suggest(states(), rules).newWords)
        assertEquals(listOf(2, 0), suggest(states(), rules, text = wishText).notInLexicon)
    }

    private val wishText =
        ReadingAnswers.text(
            answer(
                listOf(
                    paragraph(sentence("Hay grelos y cachelos con queimada y pan de maíz."), sentence("Más cachelos.")),
                ),
                listOf(
                    glossaryWord("cachelos", "cachelo"),
                    glossaryWord("queimada", gender = "f"),
                    glossaryWord("grelos", "grelo"),
                    glossaryWord("pan de maíz"),
                    glossaryWord("con", "con", pos = "preposition", gender = null),
                ),
            ),
        )

    @Test
    fun `glossary words not in the lexicon come in the order of the text`() {
        val suggestions = suggest(states(), text = wishText)

        assertEquals(
            "con is in the lexicon; pan de maíz is no single word",
            listOf(2, 0, 1, 3),
            suggestions.notInLexicon,
        )
    }
}
