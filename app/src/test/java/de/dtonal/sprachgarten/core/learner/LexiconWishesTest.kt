package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.io.File
import java.time.Instant

internal class LexiconWishesTest {
    private val monday = Instant.parse("2026-12-21T10:00:00Z")
    private val tuesday = Instant.parse("2026-12-22T10:00:00Z")

    private fun finding(
        lemma: String = "churro",
        pos: PartOfSpeech = PartOfSpeech.NOUN,
        meaning: String = "der Churro",
        example: WishExample? = null,
        at: Instant = monday,
    ) = WishFinding("es", lemma, pos, Gender.MASCULINE, meaning, example, at)

    @Test
    fun keyIgnoresCaseSpacesAndPunctuationButKeepsAccentsAndPartOfSpeech() {
        val key = WishKey.of("es", "  ¡Churro! ", PartOfSpeech.NOUN)
        assertEquals(WishKey("es", "churro", PartOfSpeech.NOUN), key)
        assertEquals(key, WishKey.of("es", "CHURRO", PartOfSpeech.NOUN))
        assertNotEquals(key, WishKey.of("es", "churro", PartOfSpeech.VERB))
        assertNotEquals(WishKey.of("es", "si", null), WishKey.of("es", "sí", null))
        assertEquals("medio-día", WishKey.normalize("Medio-día"))
        assertEquals("a la carta", WishKey.normalize("a  la\u00a0carta"))
    }

    @Test
    fun aFurtherFindingCountsAndKeepsTheFirstMeaning() {
        val first = LexiconWish.first("id-1", finding(lemma = " churro "))
        assertEquals("churro", first.lemma)
        assertEquals(1, first.finds)

        val example = WishExample("Un [[churro]] con chocolate.", "Ein Churro mit Schokolade.")
        val counted =
            first.counted(
                finding(lemma = "Churro", meaning = "das Spritzgebäck", example = example, at = tuesday),
            )

        assertEquals(2, counted.finds)
        assertEquals(monday, counted.firstSeen)
        assertEquals(tuesday, counted.lastSeen)
        assertEquals("der Churro", counted.meaning)
        assertEquals(example, counted.example)
        assertEquals("id-1", counted.id)
    }

    @Test
    fun anEarlierFindingMovesTheFirstOccurrenceAndAnExampleIsNotReplaced() {
        val example = WishExample("[[Churros]] calientes", "Heiße Churros")
        val first = LexiconWish.first("id-1", finding(example = example, at = tuesday))
        val counted = first.counted(finding(example = WishExample("Otro [[churro]].", "Noch ein Churro."), at = monday))
        assertEquals(monday, counted.firstSeen)
        assertEquals(tuesday, counted.lastSeen)
        assertEquals(example, counted.example)
    }

    @Test(expected = IllegalArgumentException::class)
    fun anotherWordIsNotCounted() {
        LexiconWish.first("id-1", finding()).counted(finding(lemma = "porra"))
    }

    @Test
    fun onlyWishesWithTheSameLemmaAndPartOfSpeechInTheLexiconAreSettled() {
        val churro = LexiconWish.first("1", finding())
        val porra = LexiconWish.first("2", finding(lemma = "porra"))
        val lexicon = setOf(WishKey.of("es", "Churro", PartOfSpeech.NOUN), WishKey.of("es", "porra", PartOfSpeech.VERB))

        assertEquals(listOf(churro), listOf(churro, porra).settledBy(lexicon))
    }

    @Test
    fun exportHoldsTheFieldsOfP53WithoutIdsSortedByFinds() {
        val churro =
            LexiconWish
                .first("uuid-1", finding(example = WishExample("Un [[churro]].", "Ein Churro.")))
                .copy(personalWordId = "personal:es:abc", lastExportedAt = monday)
        val porra =
            LexiconWish
                .first("uuid-2", finding(lemma = "porra", meaning = "die Porra"))
                .counted(finding(lemma = "porra", at = tuesday))
        val swedish = LexiconWish.first("uuid-3", finding().copy(language = "sv"))

        val text = LexiconWishExport.encode("es", tuesday, listOf(churro, porra, swedish))
        val root = Json.parseToJsonElement(text).jsonObject

        assertEquals(1, root.getValue("formatVersion").jsonPrimitive.int)
        assertEquals("es", root.getValue("language").jsonPrimitive.content)
        assertEquals("2026-12-22T10:00:00Z", root.getValue("exportedAt").jsonPrimitive.content)
        val wishes = root.getValue("wishes").jsonArray.map { it.jsonObject }
        assertEquals(listOf("porra", "churro"), wishes.map { it.getValue("lemma").jsonPrimitive.content })
        val first = wishes[0]
        assertEquals(
            setOf("lemma", "pos", "gender", "meaning", "example", "origin", "finds", "firstSeen", "lastSeen"),
            first.keys,
        )
        assertEquals("noun", first.getValue("pos").jsonPrimitive.content)
        assertEquals("masculine", first.getValue("gender").jsonPrimitive.content)
        assertEquals(JsonNull, first.getValue("example"))
        assertEquals(2, first.getValue("finds").jsonPrimitive.int)
        assertEquals("photo", first.getValue("origin").jsonPrimitive.content)
        assertEquals("2026-12-21T10:00:00Z", first.getValue("firstSeen").jsonPrimitive.content)
        assertEquals(
            "Un [[churro]].",
            wishes[1]
                .getValue("example")
                .jsonObject
                .getValue("text")
                .jsonPrimitive.content,
        )
        listOf("uuid", "personal:", "lastExported").forEach { assertFalse(it, text.contains(it)) }
    }

    @Test
    fun exportMatchesTheFixtureTheSchemaTestOfTheToolsChecks() {
        val fixture = File("../tools/lexicon/tests/fixtures/lexicon-wishes-v1.json").readText().replace("\r\n", "\n")
        val churro =
            LexiconWish.first(
                "uuid-1",
                WishFinding(
                    "es",
                    "churro",
                    PartOfSpeech.NOUN,
                    Gender.MASCULINE,
                    "der Churro",
                    WishExample("Churros con chocolate", "Churros mit Schokolade"),
                    monday,
                    WishOrigin.TEXT,
                ),
            )
        val porraFinding = WishFinding("es", "porra", PartOfSpeech.NOUN, Gender.FEMININE, "die Porra", null, monday)
        val porra =
            LexiconWish
                .first("uuid-2", porraFinding)
                .counted(porraFinding.copy(at = Instant.parse("2026-12-22T18:30:00Z")))

        val text = LexiconWishExport.encode("es", Instant.parse("2026-12-23T12:00:00Z"), listOf(churro, porra))

        assertEquals(fixture.trimEnd(), text)
    }
}
