package de.thm.mse.wise2627.skinsentry.domain

import java.io.File

/** Privater Ablageort der Fotos. In der Datenbank steht nur der hier vergebene Pfad. */
interface PhotoStore {

    /** Kopiert [source] in den Speicher und liefert den Pfad; [source] bleibt bestehen. */
    suspend fun save(source: File): String

    /** Datei zu einem von [save] gelieferten Pfad. */
    fun file(path: String): File

    /** Entfernt die Datei zu [path]; fehlt sie bereits, passiert nichts. */
    suspend fun delete(path: String)
}
