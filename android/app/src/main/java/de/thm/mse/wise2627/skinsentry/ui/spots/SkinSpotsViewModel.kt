package de.thm.mse.wise2627.skinsentry.ui.spots

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Liste der gespeicherten Hautstellen; kennt nur die Domain-Schnittstelle. */
class SkinSpotsViewModel(repository: SkinSpotRepository) : ViewModel() {

    val uiState: StateFlow<SkinSpotsUiState> = repository.observeSpots()
        .map { SkinSpotsUiState(isLoading = false, spots = it) }
        .stateIn(
            scope = viewModelScope,
            // Übersteht eine Drehung, ohne die Datenbank neu abzufragen.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SkinSpotsUiState(),
        )
}
