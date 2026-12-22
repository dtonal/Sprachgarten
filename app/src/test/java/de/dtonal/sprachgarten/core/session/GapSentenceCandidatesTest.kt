package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.AiTarget
import de.dtonal.sprachgarten.core.learner.AiTargetKind
import de.dtonal.sprachgarten.core.model.EntryProgress
import de.dtonal.sprachgarten.core.model.LearningStatus
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.srs.FsrsCard
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

/** Targets of a gap sentence request, doc-12 I4.2. */
class GapSentenceCandidatesTest {
    // 09:00 UTC; the learning day starts at 04:00, so the horizon is 04:00 three days later.
    private val now = Instant.parse("2026-12-03T09:00:00Z")
    private val horizon = Instant.parse("2026-12-06T04:00:00Z")
    private val candidates = GapSentenceCandidates()

    private fun entry(
        id: String,
        stage: Int = 3,
        finalStage: Int = 4,
        due: Instant = now,
        status: LearningStatus = LearningStatus.IN_TRAINING,
    ) = EntryCandidate(EntryProgress(id, stage, status, FsrsCard.new(due)), finalStage)

    private fun unit(
        id: String,
        ladder: UnitLadder = UnitLadder.FORM,
        stage: Int = 2,
        due: Instant = now,
        unlockedAt: Instant = now.minus(Duration.ofDays(10)),
    ) = UnitCandidate(UnitProgress(id, stage, LearningStatus.IN_TRAINING, FsrsCard.new(due), unlockedAt), ladder)

    private fun select(
        entries: List<EntryCandidate> = emptyList(),
        units: List<UnitCandidate> = emptyList(),
        lexicon: Map<String, Int> = emptyMap(),
        pool: Map<String, Int> = emptyMap(),
        rules: AiGenerationRules = AiGenerationRules.DEFAULT,
    ) = GapSentenceCandidates(rules)
        .select(entries, units, { lexicon[it.id] ?: 0 }, { pool[it.id] ?: 0 }, now, ZoneOffset.UTC)

    private fun ids(selected: List<GapCandidate>) = selected.map { it.target.id }

    @Test
    fun `entries on stage 3 or 4 with final stage 4 are candidates`() {
        val selected =
            select(
                entries =
                    listOf(
                        entry("a", stage = 3),
                        entry("b", stage = 4),
                        entry("c", stage = 2),
                        entry("d", stage = 3, finalStage = 3),
                        entry("e", stage = 3, status = LearningStatus.IGNORED),
                    ),
            )

        assertEquals(listOf("a", "b"), ids(selected))
        assertEquals(AiTargetKind.ENTRY, selected.first().target.kind)
    }

    @Test
    fun `only targets due within the lookahead are candidates`() {
        val selected =
            select(
                entries =
                    listOf(
                        entry("today", due = now.minus(Duration.ofDays(3))),
                        entry("last", due = horizon.minusSeconds(1)),
                        entry("later", due = horizon),
                    ),
            )

        assertEquals(listOf("today", "last"), ids(selected))
    }

    @Test
    fun `units one stage below or on their gap stage are candidates, syntax never`() {
        val unlockedLongAgo = now.minus(Duration.ofDays(30))
        val selected =
            select(
                units =
                    listOf(
                        unit("form1", stage = 1, unlockedAt = unlockedLongAgo),
                        unit("form2", stage = 2),
                        unit("form3", stage = 3),
                        unit("agree2", UnitLadder.AGREEMENT, stage = 2),
                        unit("contrast1", UnitLadder.CONTRAST, stage = 1),
                        unit("syntax3", UnitLadder.SYNTAX, stage = 3),
                    ),
            )

        assertEquals(setOf("form2", "form3", "agree2", "contrast1"), ids(selected).toSet())
    }

    @Test
    fun `the unit unlocked last is a candidate even when not due`() {
        val selected =
            select(
                units =
                    listOf(
                        unit("old", stage = 1, due = horizon.plus(Duration.ofDays(5))),
                        unit("new", stage = 1, due = horizon.plus(Duration.ofDays(5)), unlockedAt = now),
                    ),
            )

        assertEquals(listOf(AiTarget(AiTargetKind.UNIT, "new")), selected.map { it.target })
    }

    @Test
    fun `a syntax unit unlocked last brings no unit`() {
        val selected =
            select(
                units =
                    listOf(
                        unit("old", stage = 1, due = horizon.plus(Duration.ofDays(5))),
                        unit("newSyntax", UnitLadder.SYNTAX, stage = 1, unlockedAt = now),
                    ),
            )

        assertEquals(emptyList<GapCandidate>(), selected)
    }

    @Test
    fun `only targets with a thin pool and room in it get sentences`() {
        val selected =
            select(
                entries = listOf(entry("thin"), entry("full"), entry("lexicon"), entry("pooled")),
                lexicon = mapOf("thin" to 1, "full" to 1, "lexicon" to 3),
                pool = mapOf("thin" to 1, "full" to 2),
            )

        assertEquals(listOf("pooled", "thin"), ids(selected))
        assertEquals(2, selected.last().sentences)
        assertEquals(1, selected.last().poolSentences)
    }

    @Test
    fun `a full pool stops further sentences`() {
        val rules = AiGenerationRules(aiSentencePoolMin = 10, aiSentencesMaxPerItem = 2)

        val selected = select(entries = listOf(entry("a"), entry("b")), pool = mapOf("a" to 2, "b" to 1), rules = rules)

        assertEquals(listOf("b"), ids(selected))
    }

    @Test
    fun `the smallest pool comes first, then the earlier due, at most ten`() {
        val entries =
            (1..12).map { entry("e$it", due = now.plusSeconds(it.toLong())) } +
                entry("early", due = now.minusSeconds(60))
        val lexicon = (1..12).associate { "e$it" to if (it % 2 == 0) 0 else 1 } + ("early" to 1)

        val selected = select(entries = entries, lexicon = lexicon)

        assertEquals(listOf("e2", "e4", "e6", "e8", "e10", "e12", "early", "e1", "e3", "e5"), ids(selected))
    }

    @Test
    fun `the vocabulary has the targets first and at most 400 words`() {
        val known = (1..500).map { "w$it" }

        val words = GapSentenceCandidates.vocabulary(listOf("w450", "t"), known)

        assertEquals(400, words.size)
        assertEquals(listOf("w450", "t", "w1"), words.take(3))
        assertEquals("w398", words.last())
    }
}
