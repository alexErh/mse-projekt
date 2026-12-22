package de.thm.mse.wise2627.skinsentry.ui.save

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SaveNewSkinSpot
import java.io.File
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SaveSpotUiState { EDITING, SAVING, SAVED, FAILED }

/** Speichert die bestätigte Hautstelle; ein zweiter Aufruf während des Speicherns wird ignoriert. */
class SaveSpotViewModel(private val saveNewSkinSpot: SaveNewSkinSpot) : ViewModel() {

    private val _uiState = MutableStateFlow(SaveSpotUiState.EDITING)
    val uiState: StateFlow<SaveSpotUiState> = _uiState.asStateFlow()

    fun save(
        region: BodyRegion,
        name: String,
        riskLevel: RiskLevel,
        photo: File,
        takenAt: Instant,
    ) {
        if (_uiState.value == SaveSpotUiState.SAVING || _uiState.value == SaveSpotUiState.SAVED) return
        _uiState.value = SaveSpotUiState.SAVING
        viewModelScope.launch {
            _uiState.value = try {
                saveNewSkinSpot(region, name, riskLevel, photo, takenAt)
                SaveSpotUiState.SAVED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SkinSentrySave", "Hautstelle konnte nicht gespeichert werden", e)
                SaveSpotUiState.FAILED
            }
        }
    }

    /** Fehlermeldung zurücknehmen, damit der Dialog beim nächsten Öffnen neu beginnt. */
    fun clearError() {
        if (_uiState.value == SaveSpotUiState.FAILED) _uiState.value = SaveSpotUiState.EDITING
    }
}
