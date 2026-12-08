package de.thm.mse.wise2627.skinsentry.ui.spots

import de.thm.mse.wise2627.skinsentry.domain.SkinSpot

data class SkinSpotsUiState(
    val isLoading: Boolean = true,
    val spots: List<SkinSpot> = emptyList(),
)
