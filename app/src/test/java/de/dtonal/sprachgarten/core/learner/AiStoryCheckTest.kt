package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.learner.AiEs.ADJ
import de.dtonal.sprachgarten.core.learner.AiEs.AR
import de.dtonal.sprachgarten.core.learner.AiEs.BASE
import de.dtonal.sprachgarten.core.learner.AiEs.INDEF
import de.dtonal.sprachgarten.core.learner.AiEs.PERF
import de.dtonal.sprachgarten.core.learner.AiEs.SER
import de.dtonal.sprachgarten.core.learner.AiRejectReason.GLOSSARY_MISSING
import de.dtonal.sprachgarten.core.learner.AiRejectReason.LOCKED_UNIT
import de.dtonal.sprachgarten.core.learner.AiRejectReason.SCHEMA
import de.dtonal.sprachgarten.core.learner.AiRejectReason.TARGET_WORDS_MISSING
import de.dtonal.sprachgarten.core.learner.AiRejectReason.TOO_MANY_UNKNOWN_WORDS
import de.dtonal.sprachgarten.core.learner.AiRejectReason.UNKNOWN_UNIT
import org.junit.Assert.assertEquals
import org.junit.Test

/** Checks of a mini story, doc-12 I7.1, I7.3 and I7.5. */
class AiStoryCheckTest {
    /** 21 words, one of them (*café*) unknown: 95.2 % known. */
    private val sentences =
        listOf(
            "Ana entra en un café.",
            "Hoy Ana habla con el sol.",
            "Mi casa es pequeña y roja.",
            "Ayer no hablé con mi casa.",
        )
    private val cafe = glossary("café", meaning = "das Café")
    private val targets = setOf(AiEs.hablar.id, AiEs.casa.id, AiEs.rojo.id, AiEs.sol.id, AiEs.tener.id)

    private fun reasons(
        json: String,
        checker: AiContentChecker = AiEs.checker(),
        targetWords: Set<String> = targets,
    ): List<AiRejectReason> = checker.checkStory(json, targetWords).rejections.map { it.reason }

    @Test
    fun `a story with enough known words and a glossary for the rest is accepted`() {
        val result = AiEs.checker().checkStory(storyAnswer(sentences, glossary = listOf(cafe)), targets)

        val story = requireNotNull(result.story)
        assertEquals(emptyList<AiRejection>(), result.rejections)
        assertEquals("Im Café", story.title)
        assertEquals(setOf(BASE, AR, SER, ADJ, INDEF), story.units)
        assertEquals(setOf(AiEs.hablar.id, AiEs.casa.id, AiEs.rojo.id, AiEs.sol.id), story.targetWordsUsed)
        assertEquals(listOf("Ana"), story.names)
        assertEquals(2, story.questions.size)
    }

    @Test
    fun `every unknown word needs a glossary entry`() {
        assertEquals(listOf(GLOSSARY_MISSING), reasons(storyAnswer(sentences)))
        assertEquals(listOf(GLOSSARY_MISSING), reasons(storyAnswer(sentences, glossary = listOf(glossary("perro")))))
    }

    @Test
    fun `a proper name that is in the lexicon counts as a word`() {
        val state = AiEs.learner.copy(knownEntries = AiEs.known - AiEs.sol.id)
        val checker = AiEs.checker(state, rules = AiContentRules(storyMinKnownShare = 0.9))
        val json = storyAnswer(sentences, names = listOf("Ana", "Sol"), glossary = listOf(cafe))

        assertEquals(listOf(GLOSSARY_MISSING), reasons(json, checker))
    }

    @Test
    fun `a story needs 95 percent known words`() {
        val twoUnknown = sentences.toMutableList().apply { this[1] = "Hoy Ana habla con el camarero." }
        val json = storyAnswer(twoUnknown, glossary = listOf(cafe, glossary("camarero")))

        assertEquals(listOf(TOO_MANY_UNKNOWN_WORDS), reasons(json))
        val lenient = AiEs.checker(rules = AiContentRules(storyMinKnownShare = 0.9))
        assertEquals(emptyList<AiRejectReason>(), reasons(json, lenient))
    }

    @Test
    fun `a story has at most 3 different unknown words`() {
        val unknown = listOf("Ana entra en un café con un perro, un gato y un camarero.") + sentences.drop(1)
        val glossary = listOf(cafe, glossary("perro"), glossary("gato"), glossary("camarero"))
        val lenient = AiEs.checker(rules = AiContentRules(storyMinKnownShare = 0.0))

        assertEquals(listOf(TOO_MANY_UNKNOWN_WORDS), reasons(storyAnswer(unknown, glossary = glossary), lenient))
        // The same unknown word twice is one word.
        val twice = listOf("Ana entra en un café y un café.") + sentences.drop(1)
        assertEquals(emptyList<AiRejectReason>(), reasons(storyAnswer(twice, glossary = listOf(cafe)), lenient))
    }

    @Test
    fun `a word only in cells of locked units rejects the story, even with a glossary entry`() {
        val locked = sentences.toMutableList().apply { this[3] = "Ayer no he hablado con mi casa." }
        val json = storyAnswer(locked, glossary = listOf(cafe, glossary("he hablado", "hablar")))

        assertEquals(LOCKED_UNIT, reasons(json, AiEs.checker(rules = AiContentRules(storyMinKnownShare = 0.0))).first())
    }

    @Test
    fun `at least 3 target words occur in a known form`() {
        val json = storyAnswer(sentences, glossary = listOf(cafe))
        val missing = setOf(AiEs.tener.id, AiEs.desayunar.id, AiEs.cafe.id, AiEs.hablar.id, AiEs.video.id)

        assertEquals(listOf(TARGET_WORDS_MISSING), reasons(json, targetWords = missing))
        // café occurs, but is not known: it does not count.
        assertEquals(
            listOf(TARGET_WORDS_MISSING),
            reasons(json, targetWords = setOf(AiEs.cafe.id, AiEs.hablar.id, AiEs.tener.id)),
        )
        // With fewer target words than the minimum, all of them must occur.
        assertEquals(listOf(TARGET_WORDS_MISSING), reasons(json, targetWords = setOf(AiEs.hablar.id, AiEs.tener.id)))
        assertEquals(emptyList<AiRejectReason>(), reasons(json, targetWords = setOf(AiEs.hablar.id, AiEs.casa.id)))
    }

    @Test
    fun `the units of the story are in the lexicon, unlocked and not empty`() {
        assertEquals(listOf(SCHEMA), reasons(storyAnswer(sentences, units = emptyList(), glossary = listOf(cafe))))
        assertEquals(
            listOf(UNKNOWN_UNIT),
            reasons(storyAnswer(sentences, units = listOf("es.x"), glossary = listOf(cafe))),
        )
        assertEquals(
            listOf(LOCKED_UNIT),
            reasons(storyAnswer(sentences, units = listOf(PERF), glossary = listOf(cafe))),
        )
    }

    @Test
    fun `the number of sentences depends on the known words`() {
        // Fewer than 300 known words: 4 to 6 sentences (doc-12 I3.2).
        assertEquals(listOf(SCHEMA), reasons(storyAnswer(sentences.take(3), glossary = listOf(cafe))))
        assertEquals(listOf(SCHEMA), reasons(storyAnswer(sentences + sentences.take(3), glossary = listOf(cafe))))
        // From 300 known words on: 6 to 10 sentences; here the threshold is lowered to the fixture.
        val full = AiEs.checker(rules = AiContentRules(storyFullMinKnownWords = 10))
        assertEquals(listOf(SCHEMA), reasons(storyAnswer(sentences, glossary = listOf(cafe)), full))
        assertEquals(
            emptyList<AiRejectReason>(),
            reasons(storyAnswer(sentences + sentences, glossary = listOf(cafe)), full),
        )
    }

    @Test
    fun `fields, questions and options must fit the schema`() {
        val g = listOf(cafe)
        val answers =
            listOf(
                "{",
                storyAnswer(sentences, glossary = g, formatVersion = 2),
                storyAnswer(sentences, glossary = g, title = " "),
                storyAnswer(sentences, glossary = g, questions = listOf(question())),
                storyAnswer(sentences, glossary = g, questions = List(4) { question() }),
                storyAnswer(
                    sentences,
                    glossary = g,
                    questions = listOf(question(), question(options = listOf("a", "b", "c"))),
                ),
                storyAnswer(
                    sentences,
                    glossary = g,
                    questions = listOf(question(), question(options = listOf("a", "b", "c", "A "))),
                ),
                storyAnswer(sentences, glossary = g, questions = listOf(question(), question(correct = 4))),
                storyAnswer(sentences, glossary = listOf(glossary("café", meaning = ""))),
            )

        answers.forEach { json -> assertEquals(json, listOf(SCHEMA), reasons(json)) }
    }

    @Test
    fun `the sentence bounds follow the rules`() {
        val rules = AiContentRules.DEFAULT

        assertEquals(4..6, rules.storySentences(299))
        assertEquals(6..10, rules.storySentences(300))
    }
}
