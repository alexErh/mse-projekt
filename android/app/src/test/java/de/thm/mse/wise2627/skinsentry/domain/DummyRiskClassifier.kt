package de.thm.mse.wise2627.skinsentry.domain

import java.io.File

/** Ersatz für das Modell in Tests: liefert unabhängig vom Bild das eingestellte [result]. */
class DummyRiskClassifier(
    var result: ClassificationResult = ClassificationResult.Classified(RiskLevel.LOW),
) : RiskClassifier {

    override suspend fun classify(image: File): ClassificationResult = result
}
