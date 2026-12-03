package de.dtonal.sprachgarten.core.data.learner

import androidx.room.TypeConverter
import de.dtonal.sprachgarten.core.model.NearMissCategory
import java.time.Instant

/**
 * Column conversions of the learner database. Instants are stored as epoch milliseconds, sets of
 * near-miss categories as comma-separated enum names. Enums are stored by name (Room default), so
 * renaming an enum constant needs a migration.
 */
internal class LearnerConverters {
    @TypeConverter
    fun instantToMillis(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter
    fun millisToInstant(millis: Long?): Instant? = millis?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun categoriesToText(categories: Set<NearMissCategory>): String =
        categories.sortedBy { it.ordinal }.joinToString(SEPARATOR) { it.name }

    @TypeConverter
    fun textToCategories(text: String): Set<NearMissCategory> =
        if (text.isEmpty()) emptySet() else text.split(SEPARATOR).map(NearMissCategory::valueOf).toSet()

    private companion object {
        const val SEPARATOR = ","
    }
}
