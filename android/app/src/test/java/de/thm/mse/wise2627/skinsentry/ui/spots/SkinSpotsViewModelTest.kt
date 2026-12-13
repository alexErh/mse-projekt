package de.thm.mse.wise2627.skinsentry.ui.spots

import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.Capture
import de.thm.mse.wise2627.skinsentry.domain.FakeSkinSpotRepository
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SkinSpotsViewModelTest {

    private val repository = FakeSkinSpotRepository()

    // viewModelScope läuft auf dem Main-Dispatcher, den es in Unit-Tests nicht gibt.
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    // WhileSubscribed liefert nur Werte, solange jemand sammelt; Unconfined startet sofort.
    private fun TestScope.collect(viewModel: SkinSpotsViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

    @Test
    fun emptyRepositoryShowsEmptyList() = runTest {
        val viewModel = SkinSpotsViewModel(repository)
        collect(viewModel)

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(emptyList<SkinSpot>(), viewModel.uiState.value.spots)
    }

    @Test
    fun savedSpotAppearsInState() = runTest {
        val viewModel = SkinSpotsViewModel(repository)
        collect(viewModel)
        val now = Instant.ofEpochMilli(1_000)
        val spot = SkinSpot(name = "Leberfleck", region = BodyRegion.NECK, createdAt = now)
        val capture = Capture(takenAt = now, riskLevel = RiskLevel.LOW, photoPath = "photos/a.jpg")

        val id = repository.saveSpotWithCapture(spot, capture)

        assertEquals(listOf(spot.copy(id = id)), viewModel.uiState.value.spots)
    }
}
