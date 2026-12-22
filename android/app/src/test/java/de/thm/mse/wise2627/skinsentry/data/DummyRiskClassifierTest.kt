package de.thm.mse.wise2627.skinsentry.data

import de.thm.mse.wise2627.skinsentry.domain.ClassificationResult
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import java.io.File
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DummyRiskClassifierTest {

    @get:Rule
    val folder = TemporaryFolder()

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

    @Test
    fun waitsForGivenDuration() = runTest {
        DummyRiskClassifier(duration = 2.seconds).classify(image)
        assertEquals(2_000, currentTime)
    }

    @Test
    fun withoutFixedResultEveryLevelOccursAndRepeatsForSamePhoto() = runTest {
        val classifier = DummyRiskClassifier()
        val levels = (1..3).map { size ->
            val photo = folder.newFile("$size.jpg").apply { writeBytes(ByteArray(size)) }
            val first = classifier.classify(photo)
            assertEquals(first, classifier.classify(photo))
            first
        }

        assertEquals(RiskLevel.entries.map { ClassificationResult.Classified(it) }.toSet(), levels.toSet())
    }
}
