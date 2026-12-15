package de.thm.mse.wise2627.skinsentry.domain

import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DummyRiskClassifierTest {

    private val image = File("egal.jpg")

    @Test
    fun deliversEveryRiskLevel() = runTest {
        val classifier = DummyRiskClassifier()
        for (level in RiskLevel.entries) {
            classifier.result = ClassificationResult.Classified(level)
            assertEquals(ClassificationResult.Classified(level), classifier.classify(image))
        }
    }

    @Test
    fun deliversFailure() = runTest {
        val classifier = DummyRiskClassifier(ClassificationResult.Failed)
        assertEquals(ClassificationResult.Failed, classifier.classify(image))
    }
}
