package de.dtonal.sprachgarten.core.ui.garden

/**
 * The plants of the garden bed on the start screen (doc-9): a sprout stands for words in training, a
 * blossom for words that sit. The bed only pictures the two counts shown next to it as numbers; it
 * keeps no state of its own and rewards nothing (doc-2, non-goals).
 */
data class BedPlants(
    val sprouts: Int,
    val blossoms: Int,
)

/** Number of plants the bed has room for. */
const val BED_SLOTS = 12

/**
 * Plants for [inTraining] and [mastered] words. As long as the words fit into the [slots], every
 * word gets its own plant. With more words the bed shows the share of both, rounded, and each kind
 * that has at least one word keeps at least one plant.
 */
fun bedPlants(
    inTraining: Int,
    mastered: Int,
    slots: Int = BED_SLOTS,
): BedPlants {
    require(inTraining >= 0 && mastered >= 0) { "Counts must not be negative" }
    require(slots >= 2) { "The bed needs room for both kinds of plants" }
    val total = inTraining + mastered
    if (total <= slots) return BedPlants(sprouts = inTraining, blossoms = mastered)
    var blossoms = Math.round(slots * mastered.toDouble() / total).toInt()
    if (mastered > 0) blossoms = blossoms.coerceAtLeast(1)
    if (inTraining > 0) blossoms = blossoms.coerceAtMost(slots - 1)
    return BedPlants(sprouts = slots - blossoms, blossoms = blossoms)
}
