package de.thm.mse.wise2627.skinsentry.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FilePhotoStoreTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun savedPhotoLiesInPrivateFilesDirAndSourceRemains() = runBlocking {
        val bytes = byteArrayOf(1, 2, 3)
        val source = File(context.cacheDir, "capture-test.jpg").apply { writeBytes(bytes) }
        val store = FilePhotoStore(context.filesDir)

        val path = store.save(source)
        val saved = store.file(path)

        try {
            assertEquals(File(context.filesDir, "photos"), saved.parentFile)
            assertArrayEquals(bytes, saved.readBytes())
            assertTrue(source.exists())
        } finally {
            saved.delete()
            source.delete()
        }
    }
}
