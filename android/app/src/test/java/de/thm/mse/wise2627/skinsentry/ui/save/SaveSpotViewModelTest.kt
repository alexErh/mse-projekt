package de.thm.mse.wise2627.skinsentry.ui.save

import de.thm.mse.wise2627.skinsentry.data.FilePhotoStore
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.Capture
import de.thm.mse.wise2627.skinsentry.domain.FakeSkinSpotRepository
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SaveNewSkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SaveSpotViewModelTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun savingTwiceCreatesOnlyOneSpot() = runTest {
        val gate = CompletableDeferred<Unit>()
        val fake = FakeSkinSpotRepository()
        val slow = object : SkinSpotRepository by fake {
            override suspend fun saveSpotWithCapture(spot: SkinSpot, capture: Capture): Long {
                gate.await()
                return fake.saveSpotWithCapture(spot, capture)
            }
        }
        val store = FilePhotoStore(folder.newFolder("files"), Dispatchers.Unconfined)
        val viewModel = SaveSpotViewModel(SaveNewSkinSpot(slow, store))
        val photo = folder.newFile("photo.jpg")
        fun save() = viewModel.save(BodyRegion.NECK, "", RiskLevel.LOW, photo, Instant.EPOCH)

        save()
        save()
        assertEquals(SaveSpotUiState.SAVING, viewModel.uiState.value)
        gate.complete(Unit)
        assertEquals(SaveSpotUiState.SAVED, viewModel.uiState.value)
        save()

        assertEquals(1, fake.observeSpots().first().size)
    }
}
