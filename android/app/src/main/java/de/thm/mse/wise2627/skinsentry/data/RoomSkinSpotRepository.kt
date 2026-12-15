package de.thm.mse.wise2627.skinsentry.data

import de.thm.mse.wise2627.skinsentry.domain.Capture
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSkinSpotRepository(private val dao: SkinSpotDao) : SkinSpotRepository {

    override fun observeSpots(): Flow<List<SkinSpot>> =
        dao.observeSpots().map { spots -> spots.map { it.toDomain() } }

    override fun observeCaptures(spotId: Long): Flow<List<Capture>> =
        dao.observeCaptures(spotId).map { captures -> captures.map { it.toDomain() } }

    override suspend fun saveSpotWithCapture(spot: SkinSpot, capture: Capture): Long =
        dao.insertSpotWithCapture(spot.toEntity(), capture.toEntity())
}
