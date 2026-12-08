package de.thm.mse.wise2627.skinsentry.domain

import kotlinx.serialization.Serializable

enum class AgeGroup { ADULT, UNDER_18 }

/** Hauttyp nach Fitzpatrick. */
enum class SkinType { I, II, III, IV, V, VI }

/** Beschaffenheit der Stelle; [NORMAL] ist die einzige geeignete Ausprägung. */
enum class SkinArea { NORMAL, MUCOSA, NAIL, OPEN_WOUND, COVERED }

/** Die sechs Ausschlussgründe der Eignungsprüfung. */
@Serializable
enum class ExclusionReason { UNDER_18, SKIN_TYPE_V_VI, MUCOSA, NAIL, OPEN_WOUND, COVERED }

sealed interface EligibilityResult {
    data object Suitable : EligibilityResult
    data class Unsuitable(val reason: ExclusionReason) : EligibilityResult
}
