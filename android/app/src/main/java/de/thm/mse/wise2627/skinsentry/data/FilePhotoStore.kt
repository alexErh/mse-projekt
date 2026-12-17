package de.thm.mse.wise2627.skinsentry.data

import de.thm.mse.wise2627.skinsentry.domain.PhotoStore
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Legt Fotos unter [filesDir]/[DIRECTORY] ab; in der App ist [filesDir] der private Speicher
 * (`context.filesDir`). Die Pfade sind relativ dazu und bleiben so nach Neuinstallationen gültig.
 */
class FilePhotoStore(
    private val filesDir: File,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : PhotoStore {

    override suspend fun save(source: File): String = withContext(dispatcher) {
        val path = "$DIRECTORY/${UUID.randomUUID()}.${source.extension.ifEmpty { "jpg" }}"
        val target = file(path)
        try {
            source.copyTo(target)
        } catch (e: IOException) {
            target.delete() // keine halb geschriebene Datei zurücklassen
            throw e
        }
        path
    }

    override fun file(path: String): File = File(filesDir, path)

    override suspend fun delete(path: String) {
        withContext(dispatcher) { file(path).delete() }
    }

    companion object {
        const val DIRECTORY = "photos"
    }
}
