package de.dtonal.sprachgarten.core.data.learner

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

@Entity(tableName = "reservation", indices = [Index(value = ["entryId"], unique = true)])
internal data class Reservation(
    val entryId: String,
    @PrimaryKey(autoGenerate = true) val position: Long = 0,
)

@Dao
internal interface ReservationDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(reservation: Reservation)

    @Query("SELECT entryId FROM reservation ORDER BY position")
    suspend fun ids(): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM reservation WHERE entryId = :id)")
    suspend fun contains(id: String): Boolean

    @Query("DELETE FROM reservation WHERE entryId = :id")
    suspend fun cancel(id: String)
}
