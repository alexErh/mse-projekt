package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.lifecycle.ViewModel
import de.thm.mse.wise2627.skinsentry.domain.AgeGroup
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SkinArea
import de.thm.mse.wise2627.skinsentry.domain.SkinType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.time.Instant

/**
 * Eingaben des Prüfablaufs (Region, Alter, Hauttyp, Hautbereich, Foto) und die Einstufung. Wird über
 * [checkFlowViewModel] am Back-Stack-Eintrag von [CheckGraph] gehalten, lebt also über alle
 * Schritte hinweg und endet mit dem Graphen. Nichts wird dauerhaft gespeichert; das Foto liegt nur
 * im Cache und wird beim Arztverweis, spätestens aber mit dem Graphen gelöscht.
 */
class CheckFlowViewModel : ViewModel() {

    private val _region = MutableStateFlow<BodyRegion?>(null)
    val region: StateFlow<BodyRegion?> = _region.asStateFlow()

    private val _age = MutableStateFlow<AgeGroup?>(null)
    val age: StateFlow<AgeGroup?> = _age.asStateFlow()

    private val _skinType = MutableStateFlow<SkinType?>(null)
    val skinType: StateFlow<SkinType?> = _skinType.asStateFlow()

    private val _skinArea = MutableStateFlow<SkinArea?>(null)
    val skinArea: StateFlow<SkinArea?> = _skinArea.asStateFlow()

    fun selectRegion(value: BodyRegion) { _region.value = value }
    fun selectAge(value: AgeGroup) { _age.value = value }
    fun selectSkinType(value: SkinType) { _skinType.value = value }
    fun selectSkinArea(value: SkinArea) { _skinArea.value = value }

    private val _capturedPhoto = MutableStateFlow<File?>(null)

    val capturedPhoto: StateFlow<File?> = _capturedPhoto.asStateFlow()

    /** Aufnahmezeitpunkt von [capturedPhoto]. */
    var capturedAt: Instant? = null
        private set

    private val _riskLevel = MutableStateFlow<RiskLevel?>(null)

    /** Einstufung von [capturedPhoto]; null, solange keine vorliegt. Gesetzt wird sie ab #24. */
    val riskLevel: StateFlow<RiskLevel?> = _riskLevel.asStateFlow()

    fun setRiskLevel(value: RiskLevel) { _riskLevel.value = value }

    fun setCapturedPhoto(file: File) {
        val previousPhoto = _capturedPhoto.value

        _capturedPhoto.value = file
        capturedAt = Instant.now()
        _riskLevel.value = null

        if (previousPhoto != null && previousPhoto != file) {
            previousPhoto.delete()
        }
    }

    fun discardPhoto() {
        _capturedPhoto.value?.delete()
        _capturedPhoto.value = null
        capturedAt = null
        _riskLevel.value = null
    }

    override fun onCleared() {
        discardPhoto()
        super.onCleared()
    }
}
