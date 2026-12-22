package de.thm.mse.wise2627.skinsentry

import android.app.Application
import de.thm.mse.wise2627.skinsentry.data.DummyRiskClassifier
import de.thm.mse.wise2627.skinsentry.data.FilePhotoStore
import de.thm.mse.wise2627.skinsentry.data.PhotoCache
import de.thm.mse.wise2627.skinsentry.data.RoomSkinSpotRepository
import de.thm.mse.wise2627.skinsentry.data.SkinSentryDatabase
import de.thm.mse.wise2627.skinsentry.domain.RiskAssessor
import de.thm.mse.wise2627.skinsentry.domain.SaveNewSkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository
import kotlin.time.Duration.Companion.seconds

/**
 * Erzeugt die Datenschicht einmal je App-Prozess. Nur hier werden die Implementierungen gewählt;
 * die Oberfläche bekommt sie als Domain-Typen übergeben.
 */
class SkinSentryApplication : Application() {

    val skinSpotRepository: SkinSpotRepository by lazy {
        RoomSkinSpotRepository(SkinSentryDatabase.create(this).skinSpotDao())
    }

    /** Bis zum echten Modell (M3) mit dem Dummy. */
    val riskAssessor: RiskAssessor by lazy {
        RiskAssessor(DummyRiskClassifier(duration = 2.seconds))
    }

    val saveNewSkinSpot: SaveNewSkinSpot by lazy {
        SaveNewSkinSpot(skinSpotRepository, FilePhotoStore(filesDir))
    }

    /**
     * Entfernt Fotos, die nach dem Beenden der App mitten im Prüfablauf liegen geblieben sind.
     * Bewusst synchron, damit kein neu aufgenommenes Foto getroffen wird.
     */
    override fun onCreate() {
        super.onCreate()
        PhotoCache.clear(cacheDir)
    }
}
