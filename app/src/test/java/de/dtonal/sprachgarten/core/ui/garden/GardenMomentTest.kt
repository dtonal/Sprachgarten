package de.dtonal.sprachgarten.core.ui.garden

import de.dtonal.sprachgarten.core.data.app.GardenVisit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month

/** Time, season, guests and the news since the last visit of the garden view (SG-109). */
class GardenMomentTest {
    private val noon = LocalDateTime.of(2026, 6, 20, 12, 0)

    @Test
    fun `the time of day follows the hour of the device`() {
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.at(4))
        assertEquals(TimeOfDay.MORNING, TimeOfDay.at(5))
        assertEquals(TimeOfDay.MORNING, TimeOfDay.at(9))
        assertEquals(TimeOfDay.DAY, TimeOfDay.at(10))
        assertEquals(TimeOfDay.DAY, TimeOfDay.at(16))
        assertEquals(TimeOfDay.EVENING, TimeOfDay.at(17))
        assertEquals(TimeOfDay.EVENING, TimeOfDay.at(20))
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.at(21))
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.at(0))
    }

    @Test
    fun `the season follows the month of the device`() {
        assertEquals(Season.WINTER, Season.of(Month.FEBRUARY))
        assertEquals(Season.SPRING, Season.of(Month.MARCH))
        assertEquals(Season.SPRING, Season.of(Month.MAY))
        assertEquals(Season.SUMMER, Season.of(Month.JUNE))
        assertEquals(Season.SUMMER, Season.of(Month.AUGUST))
        assertEquals(Season.AUTUMN, Season.of(Month.SEPTEMBER))
        assertEquals(Season.AUTUMN, Season.of(Month.NOVEMBER))
        assertEquals(Season.WINTER, Season.of(Month.DECEMBER))
    }

    @Test
    fun `the view takes time and season from the clock`() {
        val view = gardenView(1L, GardenVisit(10, 3), null, LocalDateTime.of(2026, 10, 3, 22, 30), trainedToday = false)

        assertEquals(TimeOfDay.NIGHT, view.timeOfDay)
        assertEquals(Season.AUTUMN, view.season)
    }

    @Test
    fun `a guest comes rarely, and the cat only once the wall is there`() {
        val start = LocalDate.of(2026, 1, 1).toEpochDay()
        val days = (start until start + 600)
        val small = days.map { guestOfDay(42L, it, mastered = 300) }
        val large = days.map { guestOfDay(42L, it, mastered = 1000) }

        val visits = small.count { it != null }
        assertTrue("$visits visits", visits in 60..140)
        assertFalse(GardenGuest.CAT in small)
        assertTrue(GardenGuest.CAT in large)
        assertTrue(GardenGuest.HEDGEHOG in large)
        assertTrue(days.all { guestOfDay(42L, it, mastered = 0) == null })
    }

    @Test
    fun `the guest stays the same through the day`() {
        val day = LocalDate.of(2026, 3, 1).toEpochDay()
        assertEquals(guestOfDay(5L, day, 120), guestOfDay(5L, day, 180))
    }

    @Test
    fun `on the first visit the whole garden is new`() {
        val news = gardenNews(last = null, current = GardenVisit(mastered = 137, inTraining = 24))

        assertEquals(gardenCounts(137, 24), news.plants)
        assertEquals(listOf(Milestone.POND), news.milestones)
    }

    @Test
    fun `without change since the last visit nothing is new`() {
        val visit = GardenVisit(mastered = 137, inTraining = 24)
        val view = gardenView(1L, visit, visit, noon, trainedToday = true)

        assertTrue(view.news.isEmpty)
        assertEquals(emptySet<PlantKey>(), view.newPlants)
    }

    @Test
    fun `new plants are those added since the last visit`() {
        val view = gardenView(1L, GardenVisit(139, 20), GardenVisit(137, 18), noon, trainedToday = false)

        assertEquals(GardenCounts(flowers = 2, buds = 2), view.news.plants)
        val expected =
            setOf(
                PlantKey(PlantTier.FLOWER, 17),
                PlantKey(PlantTier.FLOWER, 18),
                PlantKey(PlantTier.BUD, 18),
                PlantKey(PlantTier.BUD, 19),
            )
        assertEquals(expected, view.newPlants)
    }

    @Test
    fun `at a change of stage the bigger plant is new and the smaller ones are gone`() {
        val view = gardenView(1L, GardenVisit(100, 0), GardenVisit(99, 0), noon, trainedToday = false)

        assertEquals(GardenCounts(fruitTrees = 1), view.news.plants)
        assertEquals(listOf(Milestone.POND), view.news.milestones)
        assertEquals(setOf(PlantKey(PlantTier.FRUIT_TREE, 1)), view.newPlants)
    }

    @Test
    fun `the view shows the counts, their plants and the next goal`() {
        val view = gardenView(1L, GardenVisit(137, 24), null, noon, trainedToday = true)

        assertEquals(137, view.mastered)
        assertEquals(24, view.inTraining)
        assertEquals(GardenCounts(fruitTrees = 2, bushes = 1, flowers = 17, buds = 24), view.counts)
        assertEquals(2 + 1 + 17 + 24, view.plants.size)
        assertEquals(Milestone.ROSE_ARCH, view.nextGoal)
        assertTrue(view.trainedToday)
    }

    @Test
    fun `all milestones reached leaves no next goal`() {
        assertNull(gardenView(1L, GardenVisit(1500, 100), null, noon, trainedToday = false).nextGoal)
    }

    @Test
    fun `butterflies only follow the training of today`() {
        assertFalse(gardenView(1L, GardenVisit(137, 24), null, noon, trainedToday = false).trainedToday)
    }
}
