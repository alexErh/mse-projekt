package de.thm.mse.wise2627.skinsentry.data

import de.thm.mse.wise2627.skinsentry.domain.ClassificationResult
import de.thm.mse.wise2627.skinsentry.domain.RiskClassifier
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import java.io.File
import kotlin.time.Duration
import kotlinx.coroutines.delay

/**
 * Ersatz für das Modell, bis es in M3 eingebunden wird. Ohne [result] leitet er die Stufe aus der
 * Dateigröße ab: dasselbe Foto ergibt immer dieselbe Stufe, verschiedene Fotos zeigen alle drei.
 * Tests stellen [result] fest ein, auch auf [ClassificationResult.Failed]. [duration] ahmt die
 * Rechenzeit des Modells nach, damit die Prüfseite in der App sichtbar bleibt.
 */
class DummyRiskClassifier(
    var result: ClassificationResult? = null,
    private val duration: Duration = Duration.ZERO,
) : RiskClassifier {

    override suspend fun classify(image: File): ClassificationResult {
        delay(duration)
        return result ?: ClassificationResult.Classified(
            RiskLevel.entries[(image.length() % RiskLevel.entries.size).toInt()],
        )
    }
}
