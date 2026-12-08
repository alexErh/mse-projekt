package de.thm.mse.wise2627.skinsentry.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SkinSpotDao {

    @Query("SELECT * FROM skin_spots ORDER BY createdAt DESC")
    fun observeSpots(): Flow<List<SkinSpotEntity>>

    @Query("SELECT * FROM captures WHERE spotId = :spotId ORDER BY takenAt DESC")
    fun observeCaptures(spotId: Long): Flow<List<CaptureEntity>>

    @Insert
    suspend fun insertSpot(spot: SkinSpotEntity): Long

    @Insert
    suspend fun insertCapture(capture: CaptureEntity): Long

    /** Beide Zeilen oder keine; die Aufnahme bekommt die ID der neuen Hautstelle. */
    @Transaction
    suspend fun insertSpotWithCapture(spot: SkinSpotEntity, capture: CaptureEntity): Long {
        val spotId = insertSpot(spot)
        insertCapture(capture.copy(spotId = spotId))
        return spotId
    }
}
