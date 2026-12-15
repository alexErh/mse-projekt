package de.thm.mse.wise2627.skinsentry.ui.quality

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mse.wise2627.skinsentry.data.quality.ImageQualityChecker
import de.thm.mse.wise2627.skinsentry.domain.quality.ImageQualityResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface QualityCheckUiState {

    data object Loading : QualityCheckUiState

    data class Checked(
        val result: ImageQualityResult,
    ) : QualityCheckUiState

    data object Error : QualityCheckUiState
}

class QualityCheckViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow<QualityCheckUiState>(
            QualityCheckUiState.Loading,
        )

    val uiState: StateFlow<QualityCheckUiState> =
        _uiState.asStateFlow()

    private var checkJob: Job? = null

    fun checkPhoto(file: File?) {
        checkJob?.cancel()

        _uiState.value = QualityCheckUiState.Loading

        if (file == null) {
            _uiState.value = QualityCheckUiState.Error
            return
        }

        checkJob = viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    ImageQualityChecker.check(file)
                }

                _uiState.value =
                    QualityCheckUiState.Checked(result)

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                Log.e(
                    "SkinSentryQuality",
                    "Qualitätsprüfung fehlgeschlagen",
                    exception,
                )

                _uiState.value = QualityCheckUiState.Error
            }
        }
    }
}