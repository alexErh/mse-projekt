package de.thm.mse.wise2627.skinsentry.data

import java.io.File
import java.util.UUID

/**
 * Unbestätigte Fotos des Prüfablaufs im App-Cache. Name und Aufräumen liegen zusammen, damit jedes
 * aufgenommene Foto auch wiedergefunden wird.
 */
object PhotoCache {

    private const val PREFIX = "skinsentry_"

    fun newFile(cacheDir: File): File = File(cacheDir, "$PREFIX${UUID.randomUUID()}.jpg")

    /** Löscht alle Fotos; andere Dateien im Cache bleiben unberührt. */
    fun clear(cacheDir: File) {
        cacheDir.listFiles { file -> file.name.startsWith(PREFIX) }?.forEach { it.delete() }
    }
}
