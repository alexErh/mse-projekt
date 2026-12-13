package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Gerüst für die Eingaben des Prüfablaufs (Region, Alter, Hauttyp, Foto). Wird über
 * [checkFlowViewModel] am Back-Stack-Eintrag von [CheckGraph] gehalten, lebt also über alle
 * Schritte hinweg und endet mit dem Graphen. Felder kommen mit #18/#19/#23.
 */
class CheckFlowViewModel : ViewModel() {

    private val _capturedPhoto = MutableStateFlow<File?>(null)

    val capturedPhoto: StateFlow<File?> = _capturedPhoto.asStateFlow()

    fun setCapturedPhoto(file: File) {
        val previousPhoto = _capturedPhoto.value

        _capturedPhoto.value = file

        if (previousPhoto != null && previousPhoto != file) {
            previousPhoto.delete()
        }
    }

    override fun onCleared() {
        _capturedPhoto.value?.delete()
        _capturedPhoto.value = null

        super.onCleared()
    }
}