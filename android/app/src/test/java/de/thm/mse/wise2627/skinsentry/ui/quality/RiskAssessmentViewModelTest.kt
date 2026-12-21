package de.thm.mse.wise2627.skinsentry.ui.quality

import de.thm.mse.wise2627.skinsentry.data.DummyRiskClassifier
import de.thm.mse.wise2627.skinsentry.domain.AgeGroup
import de.thm.mse.wise2627.skinsentry.domain.ClassificationResult
import de.thm.mse.wise2627.skinsentry.domain.ExclusionReason
import de.thm.mse.wise2627.skinsentry.domain.RiskAssessor
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SkinArea
import de.thm.mse.wise2627.skinsentry.domain.SkinType
import java.io.File
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RiskAssessmentViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val photo = File("egal.jpg")
    private val classifier = DummyRiskClassifier(duration = 1.seconds)
    private val viewModel = RiskAssessmentViewModel(RiskAssessor(classifier))

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun assess(skinArea: SkinArea = SkinArea.NORMAL) =
        viewModel.assess(AgeGroup.ADULT, SkinType.II, skinArea, photo)

    @Test
    fun runsAndDeliversLevel() = runTest(dispatcher) {
        classifier.result = ClassificationResult.Classified(RiskLevel.HIGH)

        assess()
        assertEquals(RiskAssessmentUiState.Running, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(RiskAssessmentUiState.Assessed(RiskLevel.HIGH), viewModel.uiState.value)
    }

    @Test
    fun failureShowsNoLevelAndRetryCanSucceed() = runTest(dispatcher) {
        classifier.result = ClassificationResult.Failed
        assess()
        advanceUntilIdle()
        assertEquals(RiskAssessmentUiState.Failed, viewModel.uiState.value)

        classifier.result = ClassificationResult.Classified(RiskLevel.LOW)
        assess()
        advanceUntilIdle()

        assertEquals(RiskAssessmentUiState.Assessed(RiskLevel.LOW), viewModel.uiState.value)
    }

    @Test
    fun secondCallWhileRunningOrAssessedIsIgnored() = runTest(dispatcher) {
        classifier.result = ClassificationResult.Classified(RiskLevel.MEDIUM)
        assess()
        assess()
        advanceUntilIdle()
        classifier.result = ClassificationResult.Failed
        assess()
        advanceUntilIdle()

        assertEquals(RiskAssessmentUiState.Assessed(RiskLevel.MEDIUM), viewModel.uiState.value)
        assertEquals(1_000, currentTime)
    }

    @Test
    fun unsuitableInputIsPassedOn() = runTest(dispatcher) {
        assess(skinArea = SkinArea.NAIL)
        advanceUntilIdle()

        assertEquals(RiskAssessmentUiState.Unsuitable(ExclusionReason.NAIL), viewModel.uiState.value)
    }
}
