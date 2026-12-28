package de.dtonal.sprachgarten.core.ui.garden

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The plants of the garden view and their fixed places (SG-109). */
class GardenPlanTest {
    @Test
    fun `an empty garden has no plants`() {
        assertEquals(GardenCounts(), gardenCounts(mastered = 0, inTraining = 0))
        assertTrue(gardenCounts(0, 0).isEmpty)
        assertEquals(emptyList<GardenPlant>(), gardenPlants(seed = 1L, counts = GardenCounts()))
    }

    @Test
    fun `words that sit are broken down like coins, the big plants first`() {
        assertEquals(GardenCounts(fruitTrees = 2, bushes = 1, flowers = 17, buds = 24), gardenCounts(137, 24))
        assertEquals(GardenCounts(bigTrees = 7, fruitTrees = 2), gardenCounts(1500, 0))
        assertEquals(GardenCounts(bigTrees = 1, fruitTrees = 3, bushes = 2, flowers = 9), gardenCounts(399, 0))
    }

    @Test
    fun `each word in training is a bud`() {
        assertEquals(GardenCounts(buds = 1), gardenCounts(0, 1))
        assertEquals(GardenCounts(buds = 100), gardenCounts(0, 100))
    }

    @Test
    fun `the stages change exactly at 20, 50 and 200 words`() {
        assertEquals(GardenCounts(flowers = 19), gardenCounts(19, 0))
        assertEquals(GardenCounts(bushes = 1), gardenCounts(20, 0))
        assertEquals(GardenCounts(bushes = 2, flowers = 9), gardenCounts(49, 0))
        assertEquals(GardenCounts(fruitTrees = 1), gardenCounts(50, 0))
        assertEquals(GardenCounts(fruitTrees = 3, bushes = 2, flowers = 9), gardenCounts(199, 0))
        assertEquals(GardenCounts(bigTrees = 1), gardenCounts(200, 0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative counts are rejected`() {
        gardenCounts(-1, 0)
    }

    @Test
    fun `milestones appear from their word count on and stay`() {
        assertEquals(emptySet<Milestone>(), Milestone.reached(99))
        assertEquals(setOf(Milestone.POND), Milestone.reached(100))
        assertEquals(setOf(Milestone.POND, Milestone.ROSE_ARCH), Milestone.reached(250))
        assertEquals(setOf(Milestone.POND, Milestone.ROSE_ARCH, Milestone.FOUNTAIN), Milestone.reached(599))
        assertEquals(Milestone.entries.toSet(), Milestone.reached(1000))
        assertEquals(Milestone.entries.toSet(), Milestone.reached(5000))
    }

    @Test
    fun `the next goal is the next milestone not reached`() {
        assertEquals(Milestone.POND, Milestone.next(0))
        assertEquals(Milestone.ROSE_ARCH, Milestone.next(100))
        assertEquals(Milestone.GREENHOUSE, Milestone.next(437))
        assertEquals(Milestone.WALL, Milestone.next(999))
        assertNull(Milestone.next(1000))
    }

    @Test
    fun `the same seed and counts give the same garden`() {
        val counts = gardenCounts(437, 24)
        assertEquals(gardenPlants(42L, counts), gardenPlants(42L, counts))
    }

    @Test
    fun `another seed gives another garden`() {
        val counts = gardenCounts(437, 24)
        assertNotEquals(gardenPlants(42L, counts), gardenPlants(43L, counts))
    }

    @Test
    fun `a plant keeps kind and place when others are added`() {
        val before = gardenPlants(42L, gardenCounts(121, 10)).associateBy { it.key }
        // Two more flowers, five more buds, the bushes and trees stay.
        val after = gardenPlants(42L, gardenCounts(123, 15)).associateBy { it.key }

        before.forEach { (key, plant) -> assertEquals(plant, after[key]) }
        assertEquals(before.size + 7, after.size)
    }

    @Test
    fun `plants of a stage keep their place when a smaller stage grows together`() {
        // 19 flowers become a bush: the trees and the first bush keep their places.
        val before = gardenPlants(42L, gardenCounts(239, 0))
        val after = gardenPlants(42L, gardenCounts(240, 0))

        val kept = before.filter { it.tier != PlantTier.FLOWER }
        assertEquals(kept, after.filter { it.tier != PlantTier.BUSH || it.index == 0 })
        assertEquals(0, after.count { it.tier == PlantTier.FLOWER })
        assertEquals(2, after.count { it.tier == PlantTier.BUSH })
    }

    @Test
    fun `plants stand inside the garden and away from the milestones`() {
        val plants = gardenPlants(42L, gardenCounts(1499, 100))

        plants.forEach { plant ->
            assertTrue(plant.x in 0f..1f && plant.depth in 0f..1f)
            assertTrue(plant.scale in 0.88f..1.12f)
        }
        plants.forEach { plant ->
            assertTrue(
                "$plant stands on a milestone",
                MILESTONE_AREAS.values.none { it.contains(plant.x, plant.depth) },
            )
        }
    }

    @Test
    fun `flowers and buds do not share a place in the meadow`() {
        val plants =
            gardenPlants(7L, gardenCounts(19, 100)).filter {
                it.tier == PlantTier.FLOWER ||
                    it.tier == PlantTier.BUD
            }
        val places = plants.map { (it.x * 1000).toInt() to (it.depth * 1000).toInt() }

        assertEquals(119, plants.size)
        assertEquals(places.size, places.toSet().size)
    }

    @Test
    fun `bushes, fruit trees and big trees come in all their species`() {
        val many = GardenCounts(bigTrees = 200, fruitTrees = 200, bushes = 200)
        val plants = gardenPlants(42L, many)

        fun variants(tier: PlantTier) = plants.filter { it.tier == tier }.map { it.variant }.toSet()
        assertEquals(BigTreeSpecies.entries.indices.toSet(), variants(PlantTier.BIG_TREE))
        assertEquals(FruitTreeSpecies.entries.indices.toSet(), variants(PlantTier.FRUIT_TREE))
        assertEquals(BushSpecies.entries.indices.toSet(), variants(PlantTier.BUSH))
    }

    @Test
    fun `the species differ in form, not only in colour`() {
        assertTrue(
            BigTreeSpecies.entries
                .map { it.shape }
                .toSet()
                .size >= 4,
        )
        assertTrue(
            FruitTreeSpecies.entries
                .map { it.shape }
                .toSet()
                .size >= 3,
        )
        assertTrue(
            BushSpecies.entries
                .map { it.shape }
                .toSet()
                .size >= 4,
        )
    }
}
