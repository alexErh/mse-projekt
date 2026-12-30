package de.thm.mse.wise2627.skinsentry.domain

import de.thm.mse.wise2627.skinsentry.data.DummyRiskClassifier
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** #16, Kriterium 5: Bei ungeeigneten Fällen wird der Klassifikator nie aufgerufen. */
class RiskAssessorTest {

    private class CountingClassifier(
        private val delegate: RiskClassifier = DummyRiskClassifier(),
    ) : RiskClassifier {
        var calls = 0

        override suspend fun classify(image: File): ClassificationResult {
            calls++
            return delegate.classify(image)
        }
    }

    private val image = File("egal.jpg")

    @Test
    fun unsuitableInputNeverReachesClassifier() = runTest {
        for (age in AgeGroup.entries) for (type in SkinType.entries) for (area in SkinArea.entries) {
            val expected = EligibilityRules.evaluate(age, type, area)
            if (expected !is EligibilityResult.Unsuitable) continue
            val classifier = CountingClassifier()

            val result = RiskAssessor(classifier).assess(age, type, area, image)

            assertEquals("$age/$type/$area", 0, classifier.calls)
            assertEquals(RiskAssessment.Unsuitable(expected.reason), result)
        }
    }

    @Test
    fun suitableInputIsClassifiedExactlyOnce() = runTest {
        val high = ClassificationResult.Classified(RiskLevel.HIGH)
        val classifier = CountingClassifier(DummyRiskClassifier(high))

        val result = RiskAssessor(classifier)
            .assess(AgeGroup.ADULT, SkinType.III, SkinArea.NORMAL, image)

        assertEquals(1, classifier.calls)
        assertEquals(RiskAssessment.Assessed(high), result)
    }

    @Test
    fun classifierFailureIsPassedOn() = runTest {
        val classifier = DummyRiskClassifier(ClassificationResult.Failed)

        val result = RiskAssessor(classifier)
            .assess(AgeGroup.ADULT, SkinType.I, SkinArea.NORMAL, image)

        assertEquals(RiskAssessment.Assessed(ClassificationResult.Failed), result)
    }
}
