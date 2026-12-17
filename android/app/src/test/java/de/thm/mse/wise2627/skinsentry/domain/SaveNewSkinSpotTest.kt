package de.thm.mse.wise2627.skinsentry.domain

import de.thm.mse.wise2627.skinsentry.data.FilePhotoStore
import java.io.File
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SaveNewSkinSpotTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val bytes = byteArrayOf(1, 2, 3)
    private val takenAt = Instant.ofEpochMilli(1_000)
    private val now = Instant.ofEpochMilli(2_000)
    private val repository = FakeSkinSpotRepository()
    private lateinit var store: FilePhotoStore
    private lateinit var cachedPhoto: File

    @Before
    fun setUp() {
        store = FilePhotoStore(folder.newFolder("files"))
        cachedPhoto = folder.newFile("cached.jpg").apply { writeBytes(bytes) }
    }

    private suspend fun save(
        name: String? = null,
        repository: SkinSpotRepository = this.repository,
    ) = SaveNewSkinSpot(repository, store, Clock.fixed(now, ZoneOffset.UTC))(
        region = BodyRegion.NECK,
        name = name,
        riskLevel = RiskLevel.HIGH,
        cachedPhoto = cachedPhoto,
        takenAt = takenAt,
    )

    private fun storedPhotos() = store.file(FilePhotoStore.DIRECTORY).listFiles().orEmpty().toList()

    @Test
    fun storesSpotCaptureAndPhotoAndEmptiesCache() = runTest {
        val id = save(name = "Leberfleck")

        assertEquals(
            listOf(SkinSpot(id, "Leberfleck", BodyRegion.NECK, now)),
            repository.observeSpots().first(),
        )
        val capture = repository.observeCaptures(id).first().single()
        assertEquals(takenAt, capture.takenAt)
        assertEquals(RiskLevel.HIGH, capture.riskLevel)
        assertArrayEquals(bytes, store.file(capture.photoPath).readBytes())
        assertFalse(cachedPhoto.exists())
    }

    @Test
    fun nameIsTrimmedAndBlankBecomesNull() = runTest {
        save(name = "  Arm ")
        assertEquals("Arm", repository.observeSpots().first().single().name)

        cachedPhoto.writeBytes(bytes)
        save(name = "   ")
        assertNull(repository.observeSpots().first().last().name)
    }

    @Test
    fun databaseErrorRemovesCopyAndKeepsCachedPhoto() = runTest {
        val failing = object : SkinSpotRepository by repository {
            override suspend fun saveSpotWithCapture(spot: SkinSpot, capture: Capture): Long =
                throw IOException("voll")
        }

        assertTrue(runCatching { save(repository = failing) }.exceptionOrNull() is IOException)

        assertEquals(emptyList<File>(), storedPhotos())
        assertTrue(cachedPhoto.exists())
    }

    @Test
    fun missingPhotoStoresNothing() = runTest {
        cachedPhoto.delete()

        assertTrue(runCatching { save() }.isFailure)

        assertEquals(emptyList<SkinSpot>(), repository.observeSpots().first())
        assertEquals(emptyList<File>(), storedPhotos())
    }
}
