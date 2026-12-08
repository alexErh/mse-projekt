package de.thm.mse.wise2627.skinsentry.domain

import kotlinx.coroutines.flow.Flow

/** Zugriff auf gespeicherte Hautstellen und ihre Aufnahmen. */
interface SkinSpotRepository {

    fun observeSpots(): Flow<List<SkinSpot>>

    fun observeCaptures(spotId: Long): Flow<List<Capture>>

    /**
     * Legt eine neue Hautstelle mit ihrer ersten Aufnahme an, ganz oder gar nicht.
     * Liefert die ID der Hautstelle.
     */
    suspend fun saveSpotWithCapture(spot: SkinSpot, capture: Capture): Long
}
