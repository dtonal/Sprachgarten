package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.ReadingAnswers.answer
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.checker
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.glossaryWord
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.note
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.paragraph
import de.dtonal.sprachgarten.core.learner.ReadingAnswers.sentence
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The check of an answer to a reading text, doc-15 T3. */
class ReadingTextCheckTest {
    private val menu =
        answer(
            paragraphs =
                listOf(
                    paragraph(
                        sentence(
                            "Pulpo a la gallega con cachelos",
                            "Pulpo nach galicischer Art mit Kartoffeln",
                            listOf(note("cachelos", "Galicisch für gekochte Kartoffeln.")),
                        ),
                    ),
                    paragraph(
                        sentence(
                            "Se puede pedir media ración.",
                            "Man kann eine halbe Portion bestellen.",
                            listOf(note("Se puede", "Unpersönliches „se“: „man kann“.")),
                        ),
                        sentence("Llame a [Name].", "Rufen Sie [Name] an."),
                    ),
                ),
            glossary = listOf(glossaryWord("cachelos", "cachelo", meaning = "die gekochte Kartoffel")),
            truncated = true,
        )

    @Test
    fun `a valid answer is accepted with paragraphs, numbered sentences, notes and glossary`() {
        val result = checker.check(menu)

        assertEquals(ReadingCheckOutcome.ACCEPTED, result.outcome)
        assertEquals(ReadingStatus.OK, result.status)
        assertEquals(emptyList<ReadingRejection>(), result.rejections)
        val text = result.text!!
        assertEquals("Speisekarte", text.title)
        assertTrue(text.truncated)
        assertEquals(listOf(1, 2), text.paragraphs.map { it.sentences.size })
        assertEquals(listOf(0, 1, 2), text.sentences.map { it.number })
        assertEquals("Man kann eine halbe Portion bestellen.", text.sentence(1)!!.translation)
        assertEquals(listOf(ReadingNote("Se puede", "Unpersönliches „se“: „man kann“.")), text.sentence(1)!!.notes)
        assertEquals(
            listOf(
                ReadingGlossaryWord(
                    0,
                    "cachelos",
                    "cachelo",
                    PartOfSpeech.NOUN,
                    Gender.MASCULINE,
                    "die gekochte Kartoffel",
                    emptyList(),
                ),
            ),
            text.glossary,
        )
        assertEquals(ReadingAnswerCounts(sentences = 3, notes = 2, glossaryWords = 1), result.counts)
        assertEquals("Placeholders in text and translation", 2, text.placeholders)
    }

    @Test
    fun `nothing_found and unsuitable carry only their status`() {
        val nothing = checker.check("""{"formatVersion":1,"status":"nothing_found"}""")
        val unsuitable = checker.check("""{"formatVersion":1,"status":"unsuitable"}""")

        assertEquals(ReadingCheckOutcome.NOTHING_FOUND, nothing.outcome)
        assertEquals(ReadingStatus.NOTHING_FOUND, nothing.status)
        assertNull(nothing.text)
        assertEquals(ReadingCheckOutcome.UNSUITABLE, unsuitable.outcome)
        assertEquals(ReadingStatus.UNSUITABLE, unsuitable.status)
        assertNull(unsuitable.text)
    }

    @Test
    fun `an answer that does not fit as a whole is invalid`() {
        val one = listOf(paragraph(sentence("Hola.")))
        val invalid =
            listOf(
                "not json",
                answer(one, formatVersion = 2),
                answer(one, status = "maybe"),
                answer(one, title = " "),
                """{"formatVersion":1,"status":"ok","title":"T","truncated":"no","paragraphs":[],"glossary":[]}""",
                """{"formatVersion":1,"status":"ok","title":"T","truncated":false,"paragraphs":[]}""",
                """{"formatVersion":1,"status":"ok","title":"T","truncated":false,"paragraphs":[{}],"glossary":[]}""",
                """{"formatVersion":1,"status":"ok","title":"T","truncated":false,"paragraphs":["x"],"glossary":[]}""",
            )

        invalid.forEach { json ->
            val result = checker.check(json)
            assertEquals(json, ReadingCheckOutcome.INVALID, result.outcome)
            assertNull(result.status)
            assertEquals(ReadingAnswerCounts(), result.counts)
        }
    }

    @Test
    fun `the limits of T2_3 apply to the answer as a whole`() {
        val rules = ReadingRules.DEFAULT
        val sentences = (0..rules.readingMaxSentences).map { sentence("Hola $it.") }
        val tooManyNotes = sentence("Hola.", notes = (0..rules.readingMaxNotesPerSentence).map { note("Hola") })
        val words = (0..rules.readingMaxGlossaryWords).map { glossaryWord("hola", "hola$it") }

        assertEquals(
            ReadingCheckOutcome.INVALID,
            checker.check(answer(listOf(paragraph(*sentences.toTypedArray())))).outcome,
        )
        assertEquals(ReadingCheckOutcome.INVALID, checker.check(answer(listOf(paragraph(tooManyNotes)))).outcome)
        assertEquals(
            ReadingCheckOutcome.INVALID,
            checker.check(answer(listOf(paragraph(sentence("Hola."))), words)).outcome,
        )
        val atLimit = sentences.dropLast(1).toTypedArray()
        assertEquals(ReadingCheckOutcome.ACCEPTED, checker.check(answer(listOf(paragraph(*atLimit)))).outcome)
    }

    @Test
    fun `a sentence that fails is dropped on its own and so is a paragraph without sentences`() {
        val json =
            answer(
                listOf(
                    paragraph(sentence("Hola.", " ")),
                    paragraph(sentence(""), sentence("Buenos días.", "Guten Tag."), JsonPrimitive("x")),
                    paragraph(buildJsonObject { put("text", "Sin notas.") }),
                ),
            )

        val result = checker.check(json)

        assertEquals(ReadingCheckOutcome.ACCEPTED, result.outcome)
        assertEquals(1, result.text!!.paragraphs.size)
        assertEquals(listOf(2), result.text.sentences.map { it.number })
        assertEquals(
            listOf(0, 1, 3, 4).map { ReadingRejection(ReadingPart.SENTENCE, it, AiRejectReason.SCHEMA) },
            result.rejections,
        )
        assertEquals(5, result.counts.sentences)
    }

    @Test
    fun `an answer whose sentences all fail counts as nothing found`() {
        val result = checker.check(answer(listOf(paragraph(sentence("Hola.", "")))))

        assertEquals(ReadingCheckOutcome.NO_SENTENCES, result.outcome)
        assertNull(result.text)
        assertEquals(listOf(ReadingRejection(ReadingPart.SENTENCE, 0, AiRejectReason.SCHEMA)), result.rejections)
    }

    @Test
    fun `an answer without paragraphs counts as nothing found`() {
        assertEquals(ReadingCheckOutcome.NO_SENTENCES, checker.check(answer(emptyList())).outcome)
    }

    @Test
    fun `a note must name a phrase of its sentence and stay short`() {
        val long = "x".repeat(ReadingRules.DEFAULT.readingMaxNoteChars + 1)
        val atLimit = "x".repeat(ReadingRules.DEFAULT.readingMaxNoteChars)
        val json =
            answer(
                listOf(
                    paragraph(
                        sentence(
                            "¿Se puede pagar con tarjeta?",
                            notes = listOf(note("se PUEDE"), note("con tarjeta?", atLimit)),
                        ),
                        sentence("Media ración, por favor.", notes = listOf(note("ración", long), note("pedir"))),
                        sentence("Una caña.", notes = listOf(note(" "), note("cañas"))),
                    ),
                ),
            )

        val result = checker.check(json)

        assertEquals(listOf(2, 0, 0), result.text!!.sentences.map { it.notes.size })
        assertEquals(
            listOf(
                ReadingRejection(ReadingPart.NOTE, 0, AiRejectReason.SCHEMA, sentence = 1),
                ReadingRejection(ReadingPart.NOTE, 1, AiRejectReason.NOT_IN_TEXT, sentence = 1),
                ReadingRejection(ReadingPart.NOTE, 0, AiRejectReason.SCHEMA, sentence = 2),
                ReadingRejection(ReadingPart.NOTE, 1, AiRejectReason.NOT_IN_TEXT, sentence = 2),
            ),
            result.rejections,
        )
    }

    @Test
    fun `glossary words are checked one by one and keep their number`() {
        val json =
            answer(
                listOf(paragraph(sentence("Pulpo con cachelos y grelos."), sentence("Hay queimada."))),
                listOf(
                    glossaryWord("cachelos", "cachelo"),
                    glossaryWord("percebes"),
                    glossaryWord("Cachelos", "cachelo"),
                    glossaryWord("grelos", "grelo", pos = "verb", gender = "m"),
                    glossaryWord("grelos", "grelo", pos = "interjection_x"),
                    glossaryWord("grelos", "grelo", meaning = ""),
                    glossaryWord("queimada", gender = "f", alternatives = listOf("Queimada", "queimadas")),
                    glossaryWord("grelos", "grelo", pos = "noun", gender = "n"),
                ),
            )

        val result = checker.check(json)

        val glossary = result.text!!.glossary
        assertEquals(listOf(0, 6), glossary.map { it.number })
        assertEquals("Alternatives without the lemma", listOf("queimadas"), glossary[1].alternatives)
        assertEquals(
            listOf(
                ReadingRejection(ReadingPart.GLOSSARY_WORD, 1, AiRejectReason.NOT_IN_TEXT),
                ReadingRejection(ReadingPart.GLOSSARY_WORD, 2, AiRejectReason.DUPLICATE),
                ReadingRejection(ReadingPart.GLOSSARY_WORD, 3, AiRejectReason.FIELD_MISMATCH),
                ReadingRejection(ReadingPart.GLOSSARY_WORD, 4, AiRejectReason.SCHEMA),
                ReadingRejection(ReadingPart.GLOSSARY_WORD, 5, AiRejectReason.SCHEMA),
                ReadingRejection(ReadingPart.GLOSSARY_WORD, 7, AiRejectReason.SCHEMA),
            ),
            result.rejections,
        )
        assertEquals(8, result.counts.glossaryWords)
    }

    @Test
    fun `the form of a glossary word must be in a sentence that passed`() {
        val json =
            answer(
                listOf(paragraph(sentence("Hay grelos.", ""), sentence("Hola."))),
                listOf(glossaryWord("grelos", "grelo")),
            )

        val result = checker.check(json)

        assertTrue(result.text!!.glossary.isEmpty())
        assertTrue(ReadingRejection(ReadingPart.GLOSSARY_WORD, 0, AiRejectReason.NOT_IN_TEXT) in result.rejections)
    }

    @Test
    fun `a whole word is needed, not a part of one`() {
        val json =
            answer(
                listOf(paragraph(sentence("Los grelos.", notes = listOf(note("grelo"))))),
                listOf(glossaryWord("relo")),
            )

        val result = checker.check(json)

        assertTrue(
            result.text!!
                .sentences
                .single()
                .notes
                .isEmpty(),
        )
        assertTrue(result.text.glossary.isEmpty())
        assertFalse(result.rejections.any { it.reason != AiRejectReason.NOT_IN_TEXT })
    }
}
