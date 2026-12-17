package de.thm.mse.wise2627.skinsentry.data

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PhotoCacheTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun clearRemovesAllPhotosButNoOtherFiles() {
        val other = folder.newFile("other.tmp")
        repeat(2) { PhotoCache.newFile(folder.root).writeBytes(byteArrayOf(1)) }

        PhotoCache.clear(folder.root)

        assertEquals(listOf(other), folder.root.listFiles()!!.toList())
    }
}
