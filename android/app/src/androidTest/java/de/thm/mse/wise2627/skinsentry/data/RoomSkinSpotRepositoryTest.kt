package de.thm.mse.wise2627.skinsentry.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.Capture
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomSkinSpotRepositoryTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val now = Instant.ofEpochMilli(1_000)
    private val spot = SkinSpot(name = "Leberfleck", region = BodyRegion.NECK, createdAt = now)
    private val capture =
        Capture(takenAt = now, riskLevel = RiskLevel.MEDIUM, photoPath = "photos/a.jpg")

    private lateinit var database: SkinSentryDatabase
    private lateinit var repository: RoomSkinSpotRepository

    @Before
    fun setUp() {
        context.deleteDatabase(DB_NAME)
        open()
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(DB_NAME)
    }

    private fun open() {
        database = SkinSentryDatabase.create(context, DB_NAME)
        repository = RoomSkinSpotRepository(database.skinSpotDao())
    }

    @Test
    fun spotAndCaptureSurviveReopeningTheDatabase() = runBlocking {
        val spotId = repository.saveSpotWithCapture(spot, capture)

        database.close()
        open()

        assertEquals(listOf(spot.copy(id = spotId)), repository.observeSpots().first())
        val stored = repository.observeCaptures(spotId).first().single()
        assertEquals(capture.copy(id = stored.id, spotId = spotId), stored)
    }

    @Test
    fun failingCaptureRollsBackTheSpot() = runBlocking {
        val taken = capture.copy(id = 7)
        repository.saveSpotWithCapture(spot, taken)

        // Dieselbe Aufnahme-ID lässt den zweiten Insert scheitern.
        val result = runCatching { repository.saveSpotWithCapture(spot, taken) }

        assertTrue(result.isFailure)
        assertEquals(1, repository.observeSpots().first().size)
    }

    private companion object {
        const val DB_NAME = "skinsentry-test.db"
    }
}
