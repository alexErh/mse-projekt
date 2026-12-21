package de.thm.mse.wise2627.skinsentry.data

import de.thm.mse.wise2627.skinsentry.domain.ClassificationResult
import de.thm.mse.wise2627.skinsentry.domain.RiskClassifier
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import java.io.File

/**
 * Ersatz für das Modell, bis es in M3 eingebunden wird. Ohne [result] leitet er die Stufe aus der
 * Dateigröße ab: dasselbe Foto ergibt immer dieselbe Stufe, verschiedene Fotos zeigen alle drei.
 * Tests stellen [result] fest ein, auch auf [ClassificationResult.Failed].
 */
class DummyRiskClassifier(
    var result: ClassificationResult? = null,
) : RiskClassifier {

    override suspend fun classify(image: File): ClassificationResult =
        result ?: ClassificationResult.Classified(
            RiskLevel.entries[(image.length() % RiskLevel.entries.size).toInt()],
        )
}
