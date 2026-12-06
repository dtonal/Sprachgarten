package de.dtonal.sprachgarten.core.ui.garden

import org.junit.Assert.assertEquals
import org.junit.Test

class BedPlantsTest {
    @Test
    fun `an empty garden has no plants`() {
        assertEquals(BedPlants(sprouts = 0, blossoms = 0), bedPlants(inTraining = 0, mastered = 0))
    }

    @Test
    fun `few words get one plant each`() {
        assertEquals(BedPlants(sprouts = 5, blossoms = 2), bedPlants(inTraining = 5, mastered = 2))
        assertEquals(BedPlants(sprouts = 0, blossoms = 12), bedPlants(inTraining = 0, mastered = 12))
    }

    @Test
    fun `many words fill the bed in their proportion`() {
        assertEquals(BedPlants(sprouts = 9, blossoms = 3), bedPlants(inTraining = 300, mastered = 100))
        assertEquals(BedPlants(sprouts = 6, blossoms = 6), bedPlants(inTraining = 50, mastered = 50))
    }

    @Test
    fun `each kind with words keeps at least one plant`() {
        assertEquals(BedPlants(sprouts = 11, blossoms = 1), bedPlants(inTraining = 500, mastered = 1))
        assertEquals(BedPlants(sprouts = 1, blossoms = 11), bedPlants(inTraining = 1, mastered = 500))
    }

    @Test
    fun `only one kind fills the whole bed`() {
        assertEquals(BedPlants(sprouts = 12, blossoms = 0), bedPlants(inTraining = 40, mastered = 0))
        assertEquals(BedPlants(sprouts = 0, blossoms = 12), bedPlants(inTraining = 0, mastered = 40))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative counts are rejected`() {
        bedPlants(inTraining = -1, mastered = 0)
    }
}
