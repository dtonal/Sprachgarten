package de.dtonal.sprachgarten.core.data.learner

import de.dtonal.sprachgarten.core.model.NewWordDosage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

internal class NewWordDosageRepositoryTest : LearnerDatabaseTest() {
    private lateinit var dosage: NewWordDosageRepository

    @Before
    fun createRepository() {
        dosage = RoomNewWordDosageRepository(database)
    }

    @Test
    fun `nothing is stored before the first session`() =
        runTest {
            assertNull(dosage.get())
        }

    @Test
    fun `saved value is read back`() =
        runTest {
            val initial = NewWordDosage(newWordsPer10Min = 5, lastAdjustedAt = null, lastAdjustmentAnswerId = null)

            dosage.save(initial)

            assertEquals(initial, dosage.get())
        }

    @Test
    fun `saving again replaces the single stored value`() =
        runTest {
            dosage.save(NewWordDosage(newWordsPer10Min = 5, lastAdjustedAt = null, lastAdjustmentAnswerId = null))
            val adjusted = NewWordDosage(newWordsPer10Min = 6, lastAdjustedAt = T0, lastAdjustmentAnswerId = 120)

            dosage.save(adjusted)

            assertEquals(adjusted, dosage.get())
            assertEquals(
                1,
                database.openHelper.readableDatabase
                    .query("SELECT * FROM new_word_dosage")
                    .use { it.count },
            )
        }
}
