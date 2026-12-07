package de.thm.mse.wise2627.skinsentry.ui.home

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun initialStateIsNotLoading() {
        val viewModel = HomeViewModel()

        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun setLoadingUpdatesState() {
        val viewModel = HomeViewModel()

        viewModel.setLoading(true)
        assertTrue(viewModel.uiState.value.isLoading)

        viewModel.setLoading(false)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}