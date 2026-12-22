package de.thm.mse.wise2627.skinsentry.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class EligibilityRulesTest {

    private fun evaluate(
        age: AgeGroup = AgeGroup.ADULT,
        skinType: SkinType = SkinType.III,
        skinArea: SkinArea = SkinArea.NORMAL,
    ) = EligibilityRules.evaluate(age, skinType, skinArea)

    @Test
    fun adultMiddleSkinNormalAreaIsSuitable() {
        assertEquals(EligibilityResult.Suitable, evaluate())
    }

    @Test
    fun allSkinTypesIToIVAreSuitable() {
        listOf(SkinType.I, SkinType.II, SkinType.III, SkinType.IV).forEach {
            assertEquals(EligibilityResult.Suitable, evaluate(skinType = it))
        }
    }

    @Test
    fun underEighteenIsUnsuitableWithReasonUnder18() {
        assertEquals(unsuitable(ExclusionReason.UNDER_18), evaluate(age = AgeGroup.UNDER_18))
    }

    @Test
    fun skinTypeVIsUnsuitable() {
        assertEquals(unsuitable(ExclusionReason.SKIN_TYPE_V_VI), evaluate(skinType = SkinType.V))
    }

    @Test
    fun skinTypeVIIsUnsuitable() {
        assertEquals(unsuitable(ExclusionReason.SKIN_TYPE_V_VI), evaluate(skinType = SkinType.VI))
    }

    @Test
    fun mucosaIsUnsuitable() {
        assertEquals(unsuitable(ExclusionReason.MUCOSA), evaluate(skinArea = SkinArea.MUCOSA))
    }

    @Test
    fun nailIsUnsuitable() {
        assertEquals(unsuitable(ExclusionReason.NAIL), evaluate(skinArea = SkinArea.NAIL))
    }

    @Test
    fun openWoundIsUnsuitable() {
        assertEquals(unsuitable(ExclusionReason.OPEN_WOUND), evaluate(skinArea = SkinArea.OPEN_WOUND))
    }

    @Test
    fun hairOrTattooCoveredIsUnsuitable() {
        assertEquals(unsuitable(ExclusionReason.COVERED), evaluate(skinArea = SkinArea.COVERED))
    }

    @Test
    fun firstApplicableReasonWinsInStepOrder() {
        assertEquals(
            unsuitable(ExclusionReason.UNDER_18),
            evaluate(AgeGroup.UNDER_18, SkinType.VI, SkinArea.NAIL),
        )
        assertEquals(
            unsuitable(ExclusionReason.SKIN_TYPE_V_VI),
            evaluate(AgeGroup.ADULT, SkinType.V, SkinArea.NAIL),
        )
    }

    @Test
    fun stepRulesReturnNullWhenSuitable() {
        assertEquals(null, EligibilityRules.ageReason(AgeGroup.ADULT))
        assertEquals(null, EligibilityRules.skinTypeReason(SkinType.IV))
        assertEquals(null, EligibilityRules.skinAreaReason(SkinArea.NORMAL))
    }

    @Test
    fun regionListHasNineteenEntriesStartingWithHead() {
        assertEquals(19, BodyRegion.entries.size)
        assertEquals(BodyRegion.HEAD_FACE, BodyRegion.entries.first())
    }

    private fun unsuitable(reason: ExclusionReason) = EligibilityResult.Unsuitable(reason)
}
