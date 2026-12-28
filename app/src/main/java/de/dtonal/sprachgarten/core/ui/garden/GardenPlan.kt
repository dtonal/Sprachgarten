package de.dtonal.sprachgarten.core.ui.garden

// The garden view next to the start screen (SG-109, doc-9 section 7): the whole vocabulary as a
// cottage garden. It only pictures amounts, a plant never stands for a certain word, and nothing
// in it reacts to a series of training days or wilts (doc-2, non-goals).

/**
 * The stages of the plants. Words that sit are broken down like coins, the big plants first:
 * [BIG_TREE] for 200 words, [FRUIT_TREE] for 50, [BUSH] for 20 and a [FLOWER] for each word left.
 * Each word in training is a closed [BUD].
 */
enum class PlantTier(
    val words: Int,
) {
    BIG_TREE(200),
    FRUIT_TREE(50),
    BUSH(20),
    FLOWER(1),
    BUD(1),
}

/** How many plants of each stage the garden holds. */
data class GardenCounts(
    val bigTrees: Int = 0,
    val fruitTrees: Int = 0,
    val bushes: Int = 0,
    val flowers: Int = 0,
    val buds: Int = 0,
) {
    operator fun get(tier: PlantTier): Int =
        when (tier) {
            PlantTier.BIG_TREE -> bigTrees
            PlantTier.FRUIT_TREE -> fruitTrees
            PlantTier.BUSH -> bushes
            PlantTier.FLOWER -> flowers
            PlantTier.BUD -> buds
        }

    val isEmpty: Boolean get() = PlantTier.entries.all { get(it) == 0 }
}

/** Breaks [mastered] words down into plants, the big ones first, and gives each of the [inTraining] words a bud. */
fun gardenCounts(
    mastered: Int,
    inTraining: Int,
): GardenCounts {
    require(mastered >= 0 && inTraining >= 0) { "Counts must not be negative" }
    var rest = mastered
    val bigTrees = rest / PlantTier.BIG_TREE.words
    rest %= PlantTier.BIG_TREE.words
    val fruitTrees = rest / PlantTier.FRUIT_TREE.words
    rest %= PlantTier.FRUIT_TREE.words
    val bushes = rest / PlantTier.BUSH.words
    rest %= PlantTier.BUSH.words
    return GardenCounts(bigTrees, fruitTrees, bushes, flowers = rest, buds = inTraining)
}

/** Places that join the garden once, when the words that sit reach [words], and stay. */
enum class Milestone(
    val words: Int,
) {
    POND(100),
    ROSE_ARCH(250),
    FOUNTAIN(400),
    GREENHOUSE(600),
    WALL(1000),
    ;

    companion object {
        fun reached(mastered: Int): Set<Milestone> = entries.filterTo(mutableSetOf()) { mastered >= it.words }

        /** The next milestone not reached yet, or null when all are there. */
        fun next(mastered: Int): Milestone? = entries.firstOrNull { mastered < it.words }
    }
}

/** Shapes of the bushes; species of one shape differ in their blossoms and berries. */
enum class BushShape { ROUND, BALL, TALL, LOW }

enum class BushSpecies(
    val shape: BushShape,
    val evergreen: Boolean = false,
) {
    ROSE(BushShape.ROUND),
    HYDRANGEA(BushShape.ROUND),
    PEONY(BushShape.ROUND),
    CURRANT(BushShape.ROUND),
    BOX(BushShape.BALL, evergreen = true),
    LILAC(BushShape.TALL),
    LAVENDER(BushShape.LOW, evergreen = true),
}

enum class FruitTreeShape { ROUND, OVAL, WIDE }

enum class FruitTreeSpecies(
    val shape: FruitTreeShape,
) {
    APPLE(FruitTreeShape.ROUND),
    QUINCE(FruitTreeShape.ROUND),
    PEAR(FruitTreeShape.OVAL),
    MIRABELLE(FruitTreeShape.OVAL),
    CHERRY(FruitTreeShape.WIDE),
    PLUM(FruitTreeShape.WIDE),
}

enum class BigTreeShape { BROAD, OVAL, BIRCH, CONIFER, WEEPING }

enum class BigTreeSpecies(
    val shape: BigTreeShape,
    val evergreen: Boolean = false,
) {
    OAK(BigTreeShape.BROAD),
    CHESTNUT(BigTreeShape.BROAD),
    COPPER_BEECH(BigTreeShape.BROAD),
    LINDEN(BigTreeShape.OVAL),
    BIRCH(BigTreeShape.BIRCH),
    WEEPING_WILLOW(BigTreeShape.WEEPING),
    FIR(BigTreeShape.CONIFER, evergreen = true),
}

/** Number of colours a flower or bud picks from. */
const val FLOWER_COLORS = 6

/**
 * One plant of the garden. The [index]-th plant of a [tier] always gets the same [variant], place
 * and look for the same seed, however many other plants there are.
 *
 * @property variant the species (ordinal in [BigTreeSpecies], [FruitTreeSpecies] or [BushSpecies])
 *   or, for flowers and buds, one of the [FLOWER_COLORS]
 * @property x across the garden, 0 left to 1 right
 * @property depth into the garden, 0 at the horizon to 1 at the front edge
 * @property scale slight difference in size, around 1
 */
data class GardenPlant(
    val tier: PlantTier,
    val index: Int,
    val variant: Int,
    val x: Float,
    val depth: Float,
    val scale: Float,
    val mirrored: Boolean,
) {
    val key: PlantKey get() = PlantKey(tier, index)
}

data class PlantKey(
    val tier: PlantTier,
    val index: Int,
)

/** A rectangle in garden coordinates ([GardenPlant.x], [GardenPlant.depth]) by its centre and half sizes. */
data class GardenArea(
    val x: Float,
    val depth: Float,
    val halfWidth: Float,
    val halfDepth: Float,
) {
    fun contains(
        px: Float,
        pd: Float,
    ) = px in (x - halfWidth)..(x + halfWidth) && pd in (depth - halfDepth)..(depth + halfDepth)
}

/** Fixed places of the milestones. They stay free of plants from the start, so nothing moves when one is reached. */
val MILESTONE_AREAS: Map<Milestone, GardenArea> =
    mapOf(
        Milestone.POND to GardenArea(0.76f, 0.86f, 0.18f, 0.09f),
        Milestone.ROSE_ARCH to GardenArea(0.17f, 0.52f, 0.12f, 0.07f),
        Milestone.FOUNTAIN to GardenArea(0.52f, 0.68f, 0.09f, 0.06f),
        Milestone.GREENHOUSE to GardenArea(0.84f, 0.30f, 0.13f, 0.07f),
    )

/** The band of the garden where the plants of one stage stand, divided into a grid. */
private class TierZone(
    val left: Float,
    val right: Float,
    val front: Float,
    val back: Float,
    val columns: Int,
    val rows: Int,
)

// Big trees stand at the back, flowers and buds share the meadow at the front.
private val ZONES =
    mapOf(
        PlantTier.BIG_TREE to TierZone(0.05f, 0.95f, 0.30f, 0.04f, columns = 6, rows = 3),
        PlantTier.FRUIT_TREE to TierZone(0.07f, 0.93f, 0.50f, 0.24f, columns = 5, rows = 3),
        PlantTier.BUSH to TierZone(0.05f, 0.95f, 0.70f, 0.42f, columns = 6, rows = 3),
        PlantTier.FLOWER to TierZone(0.03f, 0.97f, 0.99f, 0.57f, columns = 13, rows = 11),
    )

private val SPECIES_COUNT =
    mapOf(
        PlantTier.BIG_TREE to BigTreeSpecies.entries.size,
        PlantTier.FRUIT_TREE to FruitTreeSpecies.entries.size,
        PlantTier.BUSH to BushSpecies.entries.size,
        PlantTier.FLOWER to FLOWER_COLORS,
        PlantTier.BUD to FLOWER_COLORS,
    )

/**
 * Places the plants of [counts] for the garden of [seed]. Each stage has its grid of cells, shuffled
 * by the seed; the n-th plant takes the n-th cell, so it keeps its place when plants are added.
 * Flowers and buds share the meadow: flowers take the cells from the start, buds from the end.
 * When a stage has more plants than cells, the next round sits offset by half a cell.
 */
fun gardenPlants(
    seed: Long,
    counts: GardenCounts,
): List<GardenPlant> =
    PlantTier.entries.flatMap { tier ->
        if (counts[tier] == 0) return@flatMap emptyList()
        val zoneTier = if (tier == PlantTier.BUD) PlantTier.FLOWER else tier
        val zone = ZONES.getValue(zoneTier)
        val cells = cellOrder(seed, zoneTier, zone)
        List(counts[tier]) { index -> plant(seed, tier, index, zone, cells) }
    }

private fun plant(
    seed: Long,
    tier: PlantTier,
    index: Int,
    zone: TierZone,
    cells: List<Int>,
): GardenPlant {
    val round = index / cells.size
    val position = index % cells.size
    val cell = if (tier == PlantTier.BUD) cells[cells.size - 1 - position] else cells[position]
    val cellWidth = (zone.right - zone.left) / zone.columns
    val cellDepth = (zone.front - zone.back) / zone.rows
    val offset = if (round % 2 == 1) 0.5f else 0f
    val jitterX = (unit(seed, tier.ordinal, index, 1) - 0.5f) * 0.6f
    val jitterDepth = (unit(seed, tier.ordinal, index, 2) - 0.5f) * 0.6f

    fun at(shift: Float) =
        Pair(
            (zone.left + cellWidth * (cell % zone.columns + 0.5f + shift * jitterX + offset)).coerceIn(0.02f, 0.98f),
            (zone.back + cellDepth * (cell / zone.columns + 0.5f + shift * jitterDepth + offset)).coerceIn(0f, 1f),
        )
    // A plant that would stand on a milestone's place moves back to the middle of its cell, which is free.
    val (x, depth) =
        at(1f).takeIf { (px, pd) -> MILESTONE_AREAS.values.none { it.contains(px, pd) } }
            ?: Pair(
                (zone.left + cellWidth * (cell % zone.columns + 0.5f)).coerceIn(0.02f, 0.98f),
                (zone.back + cellDepth * (cell / zone.columns + 0.5f)).coerceIn(0f, 1f),
            )
    val species = SPECIES_COUNT.getValue(tier)
    return GardenPlant(
        tier = tier,
        index = index,
        variant = (unit(seed, tier.ordinal, index, 3) * species).toInt().coerceAtMost(species - 1),
        x = x,
        depth = depth,
        scale = 0.88f + 0.24f * unit(seed, tier.ordinal, index, 4),
        mirrored = unit(seed, tier.ordinal, index, 5) < 0.5f,
    )
}

/** The cells of [zone] outside the milestone areas, in an order shuffled by [seed]. */
private fun cellOrder(
    seed: Long,
    tier: PlantTier,
    zone: TierZone,
): List<Int> {
    val cellWidth = (zone.right - zone.left) / zone.columns
    val cellDepth = (zone.front - zone.back) / zone.rows
    val free =
        (0 until zone.columns * zone.rows)
            .filter { cell ->
                val x = zone.left + cellWidth * (cell % zone.columns + 0.5f)
                val depth = zone.back + cellDepth * (cell / zone.columns + 0.5f)
                MILESTONE_AREAS.values.none { it.contains(x, depth) }
            }.toMutableList()
    // Fisher-Yates with the own hash, so the order never depends on a library's random generator.
    for (i in free.lastIndex downTo 1) {
        val j = (unit(seed, tier.ordinal, i, 0) * (i + 1)).toInt().coerceAtMost(i)
        free[i] = free[j].also { free[j] = free[i] }
    }
    return free
}

/** A stable number in [0, 1) from the parts, the same on every device and run. */
internal fun unit(
    seed: Long,
    vararg parts: Int,
): Float {
    var hash = mix(seed)
    for (part in parts) hash = mix(hash xor part.toLong())
    return (hash ushr 40).toFloat() / (1L shl 24).toFloat()
}

/** The finaliser of SplitMix64. */
private fun mix(value: Long): Long {
    var z = value + -0x61c8864680b583ebL
    z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
    z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
    return z xor (z ushr 31)
}
