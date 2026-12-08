package de.thm.mse.wise2627.skinsentry.domain

/**
 * Regeln der Eignungsprüfung, rein und ohne Android- oder Klassifikator-Abhängigkeit.
 * Je Schritt liefert die Regel den Ausschlussgrund oder null.
 */
object EligibilityRules {

    fun ageReason(age: AgeGroup): ExclusionReason? =
        if (age == AgeGroup.UNDER_18) ExclusionReason.UNDER_18 else null

    fun skinTypeReason(skinType: SkinType): ExclusionReason? = when (skinType) {
        SkinType.V, SkinType.VI -> ExclusionReason.SKIN_TYPE_V_VI
        else -> null
    }

    fun skinAreaReason(skinArea: SkinArea): ExclusionReason? = when (skinArea) {
        SkinArea.NORMAL -> null
        SkinArea.MUCOSA -> ExclusionReason.MUCOSA
        SkinArea.NAIL -> ExclusionReason.NAIL
        SkinArea.OPEN_WOUND -> ExclusionReason.OPEN_WOUND
        SkinArea.COVERED -> ExclusionReason.COVERED
    }

    /** Der erste zutreffende Grund in der Reihenfolge Alter, Hauttyp, Hautbereich entscheidet. */
    fun evaluate(age: AgeGroup, skinType: SkinType, skinArea: SkinArea): EligibilityResult {
        val reason = ageReason(age) ?: skinTypeReason(skinType) ?: skinAreaReason(skinArea)
        return if (reason == null) EligibilityResult.Suitable else EligibilityResult.Unsuitable(reason)
    }
}
