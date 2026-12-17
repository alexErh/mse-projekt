package de.thm.mse.wise2627.skinsentry.domain

import java.io.File
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/**
 * Speichert das Ergebnis einer Prüfung als neue Hautstelle mit erster Aufnahme. Schlägt ein
 * Schritt fehl, bleiben weder Datenbankeintrag noch Fotokopie zurück und das Cache-Foto steht für
 * einen neuen Versuch bereit.
 */
class SaveNewSkinSpot(
    private val repository: SkinSpotRepository,
    private val photoStore: PhotoStore,
    private val clock: Clock = Clock.systemUTC(),
) {

    /**
     * Verschiebt [cachedPhoto] in den Fotospeicher und liefert die ID der Hautstelle. Läuft nach
     * dem Start zu Ende, auch wenn die aufrufende Seite inzwischen geschlossen wird.
     */
    suspend operator fun invoke(
        region: BodyRegion,
        name: String?,
        riskLevel: RiskLevel,
        cachedPhoto: File,
        takenAt: Instant,
    ): Long = withContext(NonCancellable) {
        val photoPath = photoStore.save(cachedPhoto)
        val spotId = try {
            repository.saveSpotWithCapture(
                SkinSpot(
                    name = name?.trim()?.ifEmpty { null },
                    region = region,
                    createdAt = clock.instant(),
                ),
                Capture(takenAt = takenAt, riskLevel = riskLevel, photoPath = photoPath),
            )
        } catch (e: Exception) {
            photoStore.delete(photoPath)
            throw e
        }
        cachedPhoto.delete()
        spotId
    }
}
