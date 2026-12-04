package de.dtonal.sprachgarten.core.learner

import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.lang.es.SpanishLanguageModule
import de.dtonal.sprachgarten.lang.sv.SwedishLanguageModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DistractorPickerTest {
    private val picker = DistractorPicker(LadderRules.DEFAULT)
    private val es = SpanishLanguageModule

    private fun noun(
        n: Int,
        rank: Int,
        meaning: String = "Nomen $n",
        lemma: String = letters(n),
    ) = word("es-%06d".format(100 + n), lemma, PartOfSpeech.NOUN, listOf(meaning), rank = rank)

    private fun verb(
        n: Int,
        rank: Int,
    ) = word("es-%06d".format(200 + n), letters(10 + n), PartOfSpeech.VERB, listOf("Verb $n"), rank = rank)

    /** Lemmas far apart from each other, so no test entry is a lookalike by accident. */
    private fun letters(n: Int) = ('a' + n).toString().repeat(6)

    @Test
    fun `picks three distractors with distinct main meanings`() {
        repeat(20) { seed ->
            val distractors = picker.pick(Es.casa, Es.all, es, Random(seed))

            assertEquals(3, distractors.size)
            val meanings = distractors.map { it.mainMeaning } + Es.casa.mainMeaning
            assertEquals(meanings.size, meanings.toSet().size)
        }
    }

    @Test
    fun `never picks synonyms, deprecated entries or entries sharing a meaning`() {
        val sharesMeaning =
            noun(
                1,
                rank = 100,
                meaning = "Lust haben auf",
            ).copy(meanings = listOf("Gebäude", "das Auto"))
        val deprecated = noun(2, rank = 100).copy(deprecated = true)
        val candidates = Es.all + sharesMeaning + deprecated

        repeat(30) { seed ->
            val ids = picker.pick(Es.coche, candidates, es, Random(seed)).map { it.id }
            assertTrue(ids.none { it in setOf(Es.coche.id, Es.auto.id, sharesMeaning.id, deprecated.id) })
        }
    }

    @Test
    fun `prefers the same part of speech within the rank window`() {
        val nouns = (1..5).map { noun(it, rank = 100 + it) }
        val verbs = (1..5).map { verb(it, rank = 100 + it) }
        val target = noun(0, rank = 100)

        repeat(20) { seed ->
            val picked = picker.pick(target, nouns + verbs, es, Random(seed))
            assertTrue(picked.all { it.partOfSpeech == PartOfSpeech.NOUN })
        }
    }

    @Test
    fun `widens the rank window before giving up the part of speech`() {
        val far = (1..3).map { noun(it, rank = 100 + 300 * it) }
        val nearVerbs = (1..5).map { verb(it, rank = 100 + it) }
        val target = noun(0, rank = 100)

        val picked = picker.pick(target, far + nearVerbs, es, Random(1))

        assertEquals(far.toSet(), picked.toSet())
    }

    @Test
    fun `falls back to other parts of speech and kinds when needed`() {
        val target = noun(0, rank = 100)
        val candidates = listOf(noun(1, rank = 5000), verb(1, rank = 100), Es.tenerGanas)

        assertEquals(candidates.toSet(), picker.pick(target, candidates, es, Random(1)).toSet())
    }

    @Test
    fun `takes at most one lookalike and prefers it`() {
        val target = Sv.tack
        val lookalikes =
            listOf(
                Sv.tak,
                word("sv-000100", "tacka", PartOfSpeech.INTERJECTION, listOf("danken?")),
                word("sv-000101", "tackel", PartOfSpeech.INTERJECTION, listOf("Takel")),
            )
        val others =
            (1..10).map {
                word(
                    "sv-%06d".format(200 + it),
                    "ord$it",
                    PartOfSpeech.INTERJECTION,
                    listOf("Wort $it"),
                )
            }

        repeat(20) { seed ->
            val picked = picker.pick(target, lookalikes + others, SwedishLanguageModule, Random(seed))
            assertEquals(1, picked.count { it in lookalikes })
        }
    }

    @Test
    fun `returns fewer distractors if the lexicon is too small`() {
        assertEquals(listOf(Es.perro), picker.pick(Es.casa, listOf(Es.casa, Es.perro), es))
    }

    @Test
    fun `options contain the main meaning and all distractors`() {
        val distractors = picker.pick(Es.casa, Es.all, es, Random(3))

        val options = picker.options(Es.casa, distractors, Random(3))

        assertEquals((distractors.map { it.mainMeaning } + "das Haus").toSet(), options.toSet())
        assertEquals(4, options.size)
    }
}
