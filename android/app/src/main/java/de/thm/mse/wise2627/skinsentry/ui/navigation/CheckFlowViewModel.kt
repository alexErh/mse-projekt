package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.lifecycle.ViewModel
import de.thm.mse.wise2627.skinsentry.domain.AgeGroup
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.SkinArea
import de.thm.mse.wise2627.skinsentry.domain.SkinType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Eingaben des Prüfablaufs (Region, Alter, Hauttyp, Hautbereich). Wird über
 * [checkFlowViewModel] am Back-Stack-Eintrag von [CheckGraph] gehalten, lebt also über alle
 * Schritte hinweg und endet mit dem Graphen. Nichts wird gespeichert. Das Foto kommt mit #18/#19.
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
}
