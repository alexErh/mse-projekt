package de.thm.mse.wise2627.skinsentry

import android.app.Application
import de.thm.mse.wise2627.skinsentry.data.FilePhotoStore
import de.thm.mse.wise2627.skinsentry.data.RoomSkinSpotRepository
import de.thm.mse.wise2627.skinsentry.data.SkinSentryDatabase
import de.thm.mse.wise2627.skinsentry.domain.SaveNewSkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository

/**
 * Erzeugt die Datenschicht einmal je App-Prozess. Nur hier werden die Implementierungen gewählt;
 * die Oberfläche bekommt sie als Domain-Typen übergeben.
 */
class SkinSentryApplication : Application() {

    val skinSpotRepository: SkinSpotRepository by lazy {
        RoomSkinSpotRepository(SkinSentryDatabase.create(this).skinSpotDao())
    }

    val saveNewSkinSpot: SaveNewSkinSpot by lazy {
        SaveNewSkinSpot(skinSpotRepository, FilePhotoStore(filesDir))
    }
}
