package de.dtonal.sprachgarten.core.data.app

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The counts of one visit of the garden view (SG-109), numbers only and no word contents. Compared
 * with the next visit they tell which plants have grown since.
 */
data class GardenVisit(
    val mastered: Int,
    val inTraining: Int,
)

/**
 * What the garden view keeps between visits (SG-109): the seed that fixes kind and place of every
 * plant, made once per installation, and the two counts of the last visit. Numbers only, no word
 * contents. Like the other settings it is not in the backup, so a new installation plants a new
 * garden.
 */
@Singleton
class GardenVisitRepository
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val preferences by lazy { context.getSharedPreferences(FILE, Context.MODE_PRIVATE) }

        /** The seed of this garden; made on first use and kept from then on. */
        suspend fun seed(): Long =
            withContext(Dispatchers.IO) {
                if (preferences.contains(SEED)) return@withContext preferences.getLong(SEED, 0L)
                val seed = SecureRandom().nextLong()
                preferences.edit(commit = true) { putLong(SEED, seed) }
                seed
            }

        /** The counts of the last visit, or null before the first one. */
        suspend fun lastVisit(): GardenVisit? =
            withContext(Dispatchers.IO) {
                if (!preferences.contains(MASTERED)) return@withContext null
                GardenVisit(
                    mastered = preferences.getInt(MASTERED, 0),
                    inTraining = preferences.getInt(IN_TRAINING, 0),
                )
            }

        suspend fun saveVisit(visit: GardenVisit) =
            withContext(Dispatchers.IO) {
                preferences.edit {
                    putInt(MASTERED, visit.mastered)
                    putInt(IN_TRAINING, visit.inTraining)
                }
            }

        private companion object {
            const val FILE = "garden"
            const val SEED = "seed"
            const val MASTERED = "last_mastered"
            const val IN_TRAINING = "last_in_training"
        }
    }
