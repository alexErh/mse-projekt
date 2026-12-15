package de.thm.mse.wise2627.skinsentry.domain

import java.io.File

sealed interface RiskAssessment {
    /** Die Eignungsprüfung schließt den Fall aus; es gibt keine Einstufung. */
    data class Unsuitable(val reason: ExclusionReason) : RiskAssessment

    data class Assessed(val result: ClassificationResult) : RiskAssessment
}

/**
 * Einziger Weg zur Einstufung einer Aufnahme: Der [classifier] wird nur aufgerufen, wenn die
 * Eingaben nach [EligibilityRules] geeignet sind.
 */
class RiskAssessor(private val classifier: RiskClassifier) {

    suspend fun assess(
        age: AgeGroup,
        skinType: SkinType,
        skinArea: SkinArea,
        image: File,
    ): RiskAssessment =
        when (val eligibility = EligibilityRules.evaluate(age, skinType, skinArea)) {
            is EligibilityResult.Unsuitable -> RiskAssessment.Unsuitable(eligibility.reason)
            EligibilityResult.Suitable -> RiskAssessment.Assessed(classifier.classify(image))
        }
}
