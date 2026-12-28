package de.dtonal.sprachgarten.core.data.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import de.dtonal.sprachgarten.core.ui.garden.gardenCounts
import de.dtonal.sprachgarten.core.ui.garden.gardenPlants
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What the garden view keeps between visits and app restarts (SG-109). */
@RunWith(RobolectricTestRunner::class)
internal class GardenVisitRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the seed is made once and survives a restart`() =
        runBlocking {
            val seed = GardenVisitRepository(context).seed()

            // A new instance reads the same file, like the app after a restart.
            val restarted = GardenVisitRepository(context)
            assertEquals(seed, restarted.seed())
            assertEquals(seed, restarted.seed())
        }

    @Test
    fun `the garden stands the same after a restart`() =
        runBlocking {
            val counts = gardenCounts(437, 24)
            val before = gardenPlants(GardenVisitRepository(context).seed(), counts)

            assertEquals(before, gardenPlants(GardenVisitRepository(context).seed(), counts))
        }

    @Test
    fun `the last visit keeps only the two counts`() =
        runBlocking {
            val visits = GardenVisitRepository(context)
            assertNull(visits.lastVisit())

            visits.saveVisit(GardenVisit(mastered = 137, inTraining = 24))

            assertEquals(GardenVisit(137, 24), GardenVisitRepository(context).lastVisit())
            val stored = context.getSharedPreferences("garden", Context.MODE_PRIVATE).all
            assertEquals(setOf("last_mastered", "last_in_training"), stored.keys)
        }
}
