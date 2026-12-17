package de.thm.mse.wise2627.skinsentry.ui.navigation

import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CheckFlowViewModelTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val viewModel = CheckFlowViewModel()

    @Test
    fun newPhotoReplacesOldOneAndResetsRiskLevel() {
        val first = folder.newFile("first.jpg")
        val second = folder.newFile("second.jpg")
        viewModel.setCapturedPhoto(first)
        viewModel.setRiskLevel(RiskLevel.LOW)

        viewModel.setCapturedPhoto(second)

        assertFalse(first.exists())
        assertTrue(second.exists())
        assertNotNull(viewModel.capturedAt)
        assertNull(viewModel.riskLevel.value)
    }

    @Test
    fun discardPhotoDeletesFileAndRiskLevel() {
        val photo = folder.newFile("photo.jpg")
        viewModel.setCapturedPhoto(photo)
        viewModel.setRiskLevel(RiskLevel.LOW)

        viewModel.discardPhoto()

        assertFalse(photo.exists())
        assertNull(viewModel.capturedPhoto.value)
        assertNull(viewModel.capturedAt)
        assertNull(viewModel.riskLevel.value)
    }
}
