package de.thm.mse.wise2627.skinsentry.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Repository im Arbeitsspeicher für Unit-Tests. */
class FakeSkinSpotRepository : SkinSpotRepository {

    private val spots = MutableStateFlow(emptyList<SkinSpot>())
    private val captures = MutableStateFlow(emptyList<Capture>())

    override fun observeSpots(): Flow<List<SkinSpot>> = spots

    override fun observeCaptures(spotId: Long): Flow<List<Capture>> =
        captures.map { all -> all.filter { it.spotId == spotId } }

    override suspend fun saveSpotWithCapture(spot: SkinSpot, capture: Capture): Long {
        val spotId = spots.value.size + 1L
        spots.update { it + spot.copy(id = spotId) }
        captures.update { it + capture.copy(id = it.size + 1L, spotId = spotId) }
        return spotId
    }
}
