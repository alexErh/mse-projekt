package de.thm.mse.wise2627.skinsentry.ui.quality

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.thm.mse.wise2627.skinsentry.domain.AgeGroup
import de.thm.mse.wise2627.skinsentry.domain.ClassificationResult
import de.thm.mse.wise2627.skinsentry.domain.ExclusionReason
import de.thm.mse.wise2627.skinsentry.domain.RiskAssessment
import de.thm.mse.wise2627.skinsentry.domain.RiskAssessor
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SkinArea
import de.thm.mse.wise2627.skinsentry.domain.SkinType
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RiskAssessmentUiState {
    /** Die Qualitätsprüfung läuft noch oder hat das Foto abgelehnt. */
    data object Waiting : RiskAssessmentUiState

    data object Running : RiskAssessmentUiState

    data class Assessed(val level: RiskLevel) : RiskAssessmentUiState

    /** Das Modell hat keine Stufe geliefert; es gibt kein Ergebnis, nur einen neuen Versuch. */
    data object Failed : RiskAssessmentUiState

    data class Unsuitable(val reason: ExclusionReason) : RiskAssessmentUiState
}

/** Stuft ein Foto ein, das die Qualitätsprüfung bestanden hat; läuft je Foto nur einmal gleichzeitig. */
class RiskAssessmentViewModel(private val riskAssessor: RiskAssessor) : ViewModel() {

    private val _uiState = MutableStateFlow<RiskAssessmentUiState>(RiskAssessmentUiState.Waiting)
    val uiState: StateFlow<RiskAssessmentUiState> = _uiState.asStateFlow()

    /** Startet die Einstufung; läuft sie schon oder liegt eine Stufe vor, passiert nichts. */
    fun assess(age: AgeGroup, skinType: SkinType, skinArea: SkinArea, photo: File) {
        val state = _uiState.value
        if (state != RiskAssessmentUiState.Waiting && state != RiskAssessmentUiState.Failed) return
        _uiState.value = RiskAssessmentUiState.Running
        viewModelScope.launch {
            _uiState.value = try {
                when (val assessment = riskAssessor.assess(age, skinType, skinArea, photo)) {
                    is RiskAssessment.Unsuitable -> RiskAssessmentUiState.Unsuitable(assessment.reason)
                    is RiskAssessment.Assessed -> when (val result = assessment.result) {
                        is ClassificationResult.Classified -> RiskAssessmentUiState.Assessed(result.level)
                        ClassificationResult.Failed -> RiskAssessmentUiState.Failed
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SkinSentryAssessment", "Einstufung fehlgeschlagen", e)
                RiskAssessmentUiState.Failed
            }
        }
    }
}
