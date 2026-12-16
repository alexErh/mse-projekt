package de.thm.mse.wise2627.skinsentry.data.quality

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Prüft, dass die Vorschau die im Foto gespeicherte Ausrichtung (EXIF) übernimmt. */
@RunWith(AndroidJUnit4::class)
class PhotoPreviewLoaderTest {

    private val file =
        File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, "exif_test.jpg")

    @After
    fun cleanUp() {
        file.delete()
    }

    @Test
    fun uprightPhotoStaysUnchanged() =
        assertPreview(ExifInterface.ORIENTATION_NORMAL, 80, 40, markerX = 10, markerY = 10)

    @Test
    fun photoIsRotatedBy90Degrees() =
        assertPreview(ExifInterface.ORIENTATION_ROTATE_90, 40, 80, markerX = 30, markerY = 10)

    @Test
    fun photoIsRotatedBy180Degrees() =
        assertPreview(ExifInterface.ORIENTATION_ROTATE_180, 80, 40, markerX = 70, markerY = 30)

    @Test
    fun photoIsRotatedBy270Degrees() =
        assertPreview(ExifInterface.ORIENTATION_ROTATE_270, 40, 80, markerX = 10, markerY = 70)

    @Test
    fun mirroredPhotoIsFlippedBack() =
        assertPreview(ExifInterface.ORIENTATION_FLIP_HORIZONTAL, 80, 40, markerX = 70, markerY = 10)

    @Test
    fun verticallyMirroredPhotoIsFlippedBack() =
        assertPreview(ExifInterface.ORIENTATION_FLIP_VERTICAL, 80, 40, markerX = 10, markerY = 30)

    @Test
    fun transposedPhotoIsCorrected() =
        assertPreview(ExifInterface.ORIENTATION_TRANSPOSE, 40, 80, markerX = 10, markerY = 10)

    @Test
    fun transversePhotoIsCorrected() =
        assertPreview(ExifInterface.ORIENTATION_TRANSVERSE, 40, 80, markerX = 30, markerY = 70)

    @Test
    fun invalidFileHasNoPreview() {
        file.writeText("kein Bild")
        assertNull(PhotoPreviewLoader.load(file))
    }

    /** Foto 80 × 40, blau mit roter Ecke oben links; geprüft wird, wo die Ecke danach liegt. */
    private fun assertPreview(orientation: Int, width: Int, height: Int, markerX: Int, markerY: Int) {
        val source = Bitmap.createBitmap(80, 40, Bitmap.Config.ARGB_8888)
        Canvas(source).apply {
            drawColor(Color.BLUE)
            drawRect(0f, 0f, 20f, 20f, Paint().apply { color = Color.RED })
        }
        file.outputStream().use { source.compress(Bitmap.CompressFormat.JPEG, 100, it) }
        ExifInterface(file.absolutePath).apply {
            setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
            saveAttributes()
        }

        val preview = requireNotNull(PhotoPreviewLoader.load(file))

        assertEquals(width to height, preview.width to preview.height)
        val marker = preview.getPixel(markerX, markerY)
        assertTrue("Ecke nicht rot", Color.red(marker) > 200 && Color.blue(marker) < 60)
    }
}
