package de.thm.mse.wise2627.skinsentry.domain

import java.io.File

/** Schätzt das Risiko einer Aufnahme ein; das Modell dahinter ist austauschbar. */
interface RiskClassifier {

    suspend fun classify(image: File): ClassificationResult
}

sealed interface ClassificationResult {
    data class Classified(val level: RiskLevel) : ClassificationResult

    /** Das Bild ließ sich nicht einstufen, etwa weil es unlesbar ist oder das Modell versagt. */
    data object Failed : ClassificationResult
}
