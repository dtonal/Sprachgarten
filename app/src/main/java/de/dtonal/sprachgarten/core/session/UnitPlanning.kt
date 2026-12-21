package de.dtonal.sprachgarten.core.session

import de.dtonal.sprachgarten.core.learner.SentenceVisibility
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.GrammarUnit
import de.dtonal.sprachgarten.core.model.LexiconEntry
import de.dtonal.sprachgarten.core.model.UnitLadder
import de.dtonal.sprachgarten.core.model.UnitProgress
import de.dtonal.sprachgarten.core.model.UnitSentence

/** Catalog and active material of one language at session start (G9.2, G13). */
class UnitPlanning(
    units: List<GrammarUnit>,
    private val progress: List<UnitProgress>,
    private val known: Set<String>,
    private val entries: List<LexiconEntry>,
    private val forms: Map<String, List<FormCell>>,
    private val sentences: Map<String, List<UnitSentence>>,
    private val newToday: Int,
    private val accuracy: Double?,
    private val finalStage: (UnitLadder) -> Int,
    private val stages: (UnitLadder) -> Int = finalStage,
    private val supportedLadders: Set<UnitLadder> = UnitLadder.entries.toSet(),
) {
    private val catalog = units.sortedBy { it.position }
    private val unlocked = progress.mapTo(mutableSetOf()) { it.unitId }
    private val settled = progress.filter { it.isSettled }.mapTo(mutableSetOf()) { it.unitId }

    fun checkLength(unit: GrammarUnit) = stages(unit.ladder)

    fun slots(rules: SessionRules): Int {
        if (accuracy != null && accuracy < rules.accuracyLowerThreshold) return 0
        val ramp = unlocked.size < rules.unitRampUpCount
        val last = progress.maxByOrNull { it.unlockedAt }
        if (last != null && !last.isSettled) {
            val ladder = catalog.first { it.id == last.unitId }.ladder
            if (!ramp || last.stage < finalStage(ladder)) return 0
        }
        return if (ramp) {
            minOf(
                rules.maxNewUnitsPerSessionRampUp,
                rules.maxNewUnitsPerDayRampUp - newToday,
                rules.unitRampUpCount - unlocked.size,
            ).coerceAtLeast(0)
        } else {
            (rules.maxNewUnitsPerDay - newToday).coerceIn(0, 1)
        }
    }

    /** Re-evaluate prerequisites and visibility after a successful check. */
    fun candidates(
        rules: SessionRules,
        passed: Set<String> = emptySet(),
        introduced: Set<String> = emptySet(),
    ): Sequence<GrammarUnit> {
        val available = unlocked + passed + introduced
        val arrived = settled + passed
        val visibility = SentenceVisibility(catalog, available)
        return catalog.asSequence().filter {
            it.ladder in supportedLadders && it.id !in available && arrived.containsAll(it.prerequisites) &&
                hasMaterial(it, visibility, rules)
        }
    }

    /** Locked co-requisites cannot lower the threshold for a small unit (G9.3). */
    private fun usableCells(
        unit: GrammarUnit,
        visibility: SentenceVisibility,
        rules: SessionRules,
    ): Map<String, List<String>>? {
        var total = 0
        val usable = mutableMapOf<String, List<String>>()
        for ((id, table) in forms) {
            val matching = table.filter { unit.id in it.units }
            if (matching.isEmpty()) continue
            total++
            if (id !in known || table.distinctBy { it.form }.size < 4) continue
            val visible =
                matching.filter {
                    visibility.isVisibleInUnit(it.units, unit.id, ownSentence = false, inCheck = true)
                }
            if (visible.isNotEmpty()) usable[id] = visible.map { it.form }
        }
        return usable.takeIf { total > 0 && it.size >= minOf(total, rules.unitMinKnownWords) }
    }

    private fun hasMaterial(
        unit: GrammarUnit,
        visibility: SentenceVisibility,
        rules: SessionRules,
    ): Boolean {
        val own =
            sentences[unit.id].orEmpty().filter {
                visibility.isVisibleInUnit(it.units, unit.id, ownSentence = true, inCheck = true)
            }
        val tableBased = unit.ladder == UnitLadder.FORM || unit.ladder == UnitLadder.AGREEMENT
        val cells = if (tableBased) usableCells(unit, visibility, rules) ?: return false else emptyMap()
        val usable =
            when (unit.ladder) {
                UnitLadder.CONTRAST -> {
                    own.count { it.form != null && it.contrastForm != null }
                }

                UnitLadder.SYNTAX -> {
                    if (own.none { it.wrongVariants.size >= 2 }) return false
                    own.size
                }

                UnitLadder.FORM -> {
                    own.count { it.form != null }
                }

                UnitLadder.AGREEMENT -> {
                    val choices = cells.values.flatten().toSet()
                    if (own.none { it.form in choices }) return false
                    own.count { it.form != null }
                }
            }
        if (usable >= rules.unitMinSentences) return true
        if (unit.ladder == UnitLadder.CONTRAST) return false
        return usable +
            entries.sumOf { entry ->
                entry.examples.count { example ->
                    val fits =
                        if (tableBased) {
                            entry.id in known && example.form in cells[entry.id].orEmpty()
                        } else {
                            unit.id in example.units
                        }
                    fits && visibility.isVisibleInUnit(example.units, unit.id, ownSentence = false, inCheck = true)
                }
            } >= rules.unitMinSentences
    }
}

internal fun SessionRules.unitSeconds(
    ladder: UnitLadder,
    stage: Int,
): Int =
    when {
        stage == 1 -> estimatedSecondsChoice
        ladder == UnitLadder.SYNTAX -> estimatedSecondsPuzzle
        else -> estimatedSecondsTyping
    }

internal fun SessionRules.introductionSeconds(unit: GrammarUnit): Int =
    estimatedSecondsIntroCard + (1..maxContactsNewUnit).sumOf { unitSeconds(unit.ladder, it) }
