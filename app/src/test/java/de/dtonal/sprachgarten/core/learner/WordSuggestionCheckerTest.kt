package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.ai.FakeAiClient
import de.dtonal.sprachgarten.core.learner.AiEs.AR
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem.Article
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem.Example
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem.Form
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem.FurtherMeaning
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem.Kind
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem.MainMeaning
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The local check of the input aid for own words (doc-3 E20, doc-4 R2, SG-86). */
class WordSuggestionCheckerTest {
    private val checker = WordSuggestionChecker(AiEs.index, AiEs.catalog)
    private val mesa = WordSuggestionQuery("mesa")
    private val noun = WordKind(PartOfSpeech.NOUN)

    /** One reading with [meanings] (the first is its meaning, the others its synonyms) and [examples]. */
    private fun answer(
        kind: String = "noun",
        gender: String? = "feminine",
        article: String? = "la",
        meanings: List<String> = listOf("der Tisch"),
        forms: List<Pair<String, String>> = emptyList(),
        examples: List<Pair<String, String>> = emptyList(),
        formatVersion: Int = 2,
    ): String {
        val senses = if (meanings.isEmpty()) "" else sense(meanings.first(), meanings.drop(1), examples)
        return answer(kind, gender, article, "[$senses]", forms, formatVersion)
    }

    private fun answer(
        kind: String,
        gender: String?,
        article: String?,
        senses: String,
        forms: List<Pair<String, String>> = emptyList(),
        formatVersion: Int = 2,
    ): String {
        val formJson = forms.joinToString(",") { (cell, form) -> """{"cell":"$cell","form":"$form"}""" }
        return """{"formatVersion":$formatVersion,"partOfSpeech":"$kind","gender":${text(gender)},""" +
            """"article":${text(article)},"senses":$senses,"forms":[$formJson]}"""
    }

    private fun text(value: String?) = if (value == null) "null" else "\"$value\""

    private fun sense(
        meaning: String,
        synonyms: List<String> = emptyList(),
        examples: List<Pair<String, String>> = emptyList(),
    ): String {
        val exampleJson = examples.joinToString(",") { (t, tr) -> """{"text":"$t","translation":"$tr"}""" }
        return """{"meaning":${text(meaning)},"synonyms":[${synonyms.joinToString(",") { text(it) }}],""" +
            """"examples":[$exampleJson]}"""
    }

    @Test
    fun `the answer of the fake passes except its sentence with an unknown word`() {
        val json = FakeAiClient.echoWordSuggestion("""{"language":"es-ES","lemma":"mesa"}""")!!

        val check = checker.check(mesa, json)!!

        assertEquals(
            listOf(
                Kind(noun),
                Article(Gender.FEMININE, "la"),
                MainMeaning("das Beispiel"),
                FurtherMeaning("die Probe"),
                Form(FormCell("pl", "mesas", emptySet())),
            ),
            check.items.dropLast(1),
        )
        val example = (check.items.last() as Example).sentence
        assertEquals("Hablo en [[mesa]].", example.text)
        assertEquals(setOf(AR), example.units)
        assertEquals(listOf(AiRejectReason.UNKNOWN_WORD), check.rejections)
        assertEquals(7, check.delivered)
    }

    @Test
    fun `a part of speech of the request is not suggested again and decides the cells`() {
        val query = WordSuggestionQuery("mesa", kind = noun)

        val same = checker.check(query, answer(forms = listOf("pl" to "mesas")))!!
        val other =
            checker.check(
                query,
                answer(
                    kind = "verb",
                    gender = null,
                    article = null,
                    forms =
                        listOf("pl" to "mesas"),
                ),
            )!!

        assertEquals(
            listOf(Article(Gender.FEMININE, "la"), MainMeaning("der Tisch"), Form(FormCell("pl", "mesas", emptySet()))),
            same.items,
        )
        assertEquals(emptyList<AiRejectReason>(), same.rejections)
        // The noun of the request stays: the cell fits it, the different part of speech does not.
        assertEquals(listOf(MainMeaning("der Tisch"), Form(FormCell("pl", "mesas", emptySet()))), other.items)
        assertEquals(listOf(AiRejectReason.FIELD_MISMATCH), other.rejections)
    }

    @Test
    fun `gender and article must fit each other and only a noun has them`() {
        val wrongArticle = checker.check(mesa, answer(article = "el"))!!
        val agua = checker.check(WordSuggestionQuery("agua"), answer(article = "el", meanings = listOf("das Wasser")))!!
        val verb = checker.check(WordSuggestionQuery("comer"), answer(kind = "verb", meanings = listOf("essen")))!!
        val missing = checker.check(mesa, answer(gender = null))!!

        assertEquals(listOf(Kind(noun), MainMeaning("der Tisch")), wrongArticle.items)
        assertEquals(listOf(AiRejectReason.FIELD_MISMATCH), wrongArticle.rejections)
        assertEquals(Article(Gender.FEMININE, "el"), agua.items[1])
        assertEquals(listOf(Kind(WordKind(PartOfSpeech.VERB)), MainMeaning("essen")), verb.items)
        assertEquals(listOf(AiRejectReason.FIELD_MISMATCH), verb.rejections)
        assertEquals(listOf(AiRejectReason.FIELD_MISMATCH), missing.rejections)
    }

    @Test
    fun `meanings must be German, nouns with article, and the meaning of the request is not repeated`() {
        val query = WordSuggestionQuery("mesa", meaning = "der Tisch")

        val check =
            checker.check(
                query,
                answer(meanings = listOf("der  Tisch", "mesa", "la señora", "Tafel", "die Tafel", "die Tafel")),
            )!!

        assertEquals(listOf(Kind(noun), Article(Gender.FEMININE, "la"), FurtherMeaning("die Tafel")), check.items)
        // Repeating the meaning of the request names its reading, as the instructions ask (SG-105).
        assertEquals(
            listOf(
                AiRejectReason.WRONG_LANGUAGE,
                AiRejectReason.WRONG_LANGUAGE,
                AiRejectReason.FIELD_MISMATCH,
                AiRejectReason.DUPLICATE,
            ),
            check.rejections,
        )
    }

    @Test
    fun `without a meaning of the request the first German one is the main meaning`() {
        val check =
            checker.check(
                WordSuggestionQuery("rápido"),
                answer("adjective", null, null, listOf("schnell", "rasch")),
            )!!

        assertEquals(
            listOf(Kind(WordKind(PartOfSpeech.ADJECTIVE)), MainMeaning("schnell"), FurtherMeaning("rasch")),
            check.items,
        )
    }

    @Test
    fun `forms need a cell of the part of speech, Spanish letters and one form per cell`() {
        val check =
            checker.check(
                WordSuggestionQuery("comer", kind = WordKind(PartOfSpeech.VERB)),
                answer(
                    kind = "verb",
                    gender = null,
                    article = null,
                    meanings = listOf("essen"),
                    forms =
                        listOf(
                            "pres.1sg" to "como",
                            "pl" to "comers",
                            "pres.2sg" to "comäs",
                            "PRES.1SG" to "comí",
                            "part" to " ",
                        ),
                ),
            )!!

        assertEquals(listOf(MainMeaning("essen"), Form(FormCell("pres.1sg", "como", emptySet()))), check.items)
        assertEquals(
            listOf(
                AiRejectReason.FIELD_MISMATCH,
                AiRejectReason.WRONG_LANGUAGE,
                AiRejectReason.DUPLICATE,
                AiRejectReason.SCHEMA,
            ),
            check.rejections,
        )
    }

    @Test
    fun `sentences follow doc-4 R2 against the bundled lexicon`() {
        val query = WordSuggestionQuery("mesa", kind = noun, meaning = "der Tisch")

        val check =
            checker.check(
                query,
                answer(
                    gender = null,
                    article = null,
                    examples =
                        listOf(
                            "La [[mesa]] es roja." to "Der Tisch ist rot.",
                            "Las [[mesas]] son rojas." to "Die Tische sind rot.",
                            "La [[mesa]] es enorme." to "Der Tisch ist riesig.",
                            "La mesa es roja." to "Der Tisch ist rot.",
                            "La [[mesa]] es roja." to "La mesa es roja.",
                            "La  [[mesa]] es roja." to "Der Tisch ist rot.",
                            "Hablo en [[mesa]]." to "",
                        ),
                ),
            )!!

        val accepted = check.items.single() as Example
        assertEquals("La [[mesa]] es roja.", accepted.sentence.text)
        assertEquals("Der Tisch ist rot.", accepted.sentence.translation)
        assertEquals(setOf(AiEs.SER, AiEs.ADJ), accepted.sentence.units - AiEs.ART)
        assertEquals(
            listOf(
                AiRejectReason.TARGET_FORM,
                AiRejectReason.UNKNOWN_WORD,
                AiRejectReason.SCHEMA,
                AiRejectReason.WRONG_LANGUAGE,
                AiRejectReason.DUPLICATE,
                AiRejectReason.SCHEMA,
            ),
            check.rejections,
        )
    }

    @Test
    fun `without a lexicon no sentence can be checked, so none is offered`() {
        val check =
            WordSuggestionChecker(null, emptyList()).check(
                mesa,
                answer(examples = listOf("Hablo en [[mesa]]." to "Ich spreche darüber.")),
            )!!

        assertEquals(listOf(AiRejectReason.UNKNOWN_WORD), check.rejections)
        assertEquals(3, check.items.size)
    }

    @Test
    fun `an answer outside the schema is rejected as a whole`() {
        assertNull(checker.check(mesa, "Hier sind Vorschläge: la mesa"))
        assertNull(checker.check(mesa, answer(formatVersion = 1)))
        assertNull(checker.check(mesa, answer().replace("\"senses\"", "\"meanings\"")))
        assertNull(checker.check(mesa, answer(kind = "noun phrase")))
        assertNull(checker.check(mesa, answer(gender = "neuter")))
        assertNull(
            checker.check(
                mesa,
                """{"formatVersion":2,"partOfSpeech":"noun","gender":null,"senses":[],"forms":[]}""",
            ),
        )
        assertNull(checker.check(mesa, answer().replace("\"der Tisch\"", "3")))
    }

    @Test
    fun `translations of one reading stay together, other readings stay apart`() {
        val check =
            checker.check(
                WordSuggestionQuery("banco"),
                answer(
                    "noun",
                    "masculine",
                    "el",
                    "[${sense("die Bank", listOf("das Geldinstitut"))},${sense("die Sitzbank")}]",
                ),
            )!!

        assertEquals(
            listOf(
                WordSuggestionSense("die Bank", listOf("das Geldinstitut")),
                WordSuggestionSense("die Sitzbank"),
            ),
            check.senses,
        )
        assertEquals(listOf(Kind(noun), Article(Gender.MASCULINE, "el")), check.common)
        // One by one, both readings are offered as main meaning.
        assertEquals(
            listOf(MainMeaning("die Bank"), FurtherMeaning("das Geldinstitut"), MainMeaning("die Sitzbank")),
            check.items.drop(2),
        )
        assertEquals(emptyList<AiRejectReason>(), check.rejections)
    }

    @Test
    fun `a reading without a fitting meaning of its own is dropped with its sentences`() {
        val check =
            WordSuggestionChecker(null, emptyList()).check(
                WordSuggestionQuery("tiempo"),
                answer(
                    "noun",
                    "masculine",
                    "el",
                    "[${sense("die Zeit")},${sense("die Zeit", listOf("die Uhrzeit"))}," +
                        "${sense("Wetter", examples = listOf("Hace buen [[tiempo]]." to "Das Wetter ist gut."))}]",
                ),
            )!!

        assertEquals(listOf(WordSuggestionSense("die Zeit")), check.senses)
        assertEquals(3, check.readings)
        assertEquals(
            listOf(
                AiRejectReason.DUPLICATE,
                AiRejectReason.DUPLICATE,
                AiRejectReason.FIELD_MISMATCH,
                AiRejectReason.FIELD_MISMATCH,
            ),
            check.rejections,
        )
    }

    @Test
    fun `a synonym that fits stands in for a meaning that does not`() {
        val check =
            checker.check(
                WordSuggestionQuery("agua"),
                answer(article = "el", meanings = listOf("Wasser", "das Wasser")),
            )!!

        assertEquals(listOf(WordSuggestionSense("das Wasser")), check.senses)
        assertEquals(listOf(AiRejectReason.FIELD_MISMATCH), check.rejections)
    }

    @Test
    fun `only one reading can repeat the meaning of the request`() {
        val check =
            checker.check(
                WordSuggestionQuery("mesa", meaning = "der Tisch"),
                answer("noun", "feminine", "la", "[${sense("der Tisch")},${sense("der Tisch", listOf("die Tafel"))}]"),
            )!!

        assertEquals(listOf(WordSuggestionSense("der Tisch")), check.senses)
        assertEquals(listOf(AiRejectReason.DUPLICATE, AiRejectReason.DUPLICATE), check.rejections)
    }
}
