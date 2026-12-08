package de.thm.mse.wise2627.skinsentry.ui.check

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.domain.AgeGroup
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.SkinArea
import de.thm.mse.wise2627.skinsentry.domain.SkinType
import de.thm.mse.wise2627.skinsentry.ui.navigation.CheckFlowViewModel

@StringRes
private fun BodyRegion.label(): Int = when (this) {
    BodyRegion.HEAD_FACE -> R.string.region_head_face
    BodyRegion.NECK -> R.string.region_neck
    BodyRegion.CHEST -> R.string.region_chest
    BodyRegion.ABDOMEN -> R.string.region_abdomen
    BodyRegion.UPPER_BACK -> R.string.region_upper_back
    BodyRegion.LOWER_BACK -> R.string.region_lower_back
    BodyRegion.BUTTOCKS -> R.string.region_buttocks
    BodyRegion.LEFT_UPPER_ARM -> R.string.region_left_upper_arm
    BodyRegion.RIGHT_UPPER_ARM -> R.string.region_right_upper_arm
    BodyRegion.LEFT_FOREARM -> R.string.region_left_forearm
    BodyRegion.RIGHT_FOREARM -> R.string.region_right_forearm
    BodyRegion.LEFT_HAND -> R.string.region_left_hand
    BodyRegion.RIGHT_HAND -> R.string.region_right_hand
    BodyRegion.LEFT_THIGH -> R.string.region_left_thigh
    BodyRegion.RIGHT_THIGH -> R.string.region_right_thigh
    BodyRegion.LEFT_LOWER_LEG -> R.string.region_left_lower_leg
    BodyRegion.RIGHT_LOWER_LEG -> R.string.region_right_lower_leg
    BodyRegion.LEFT_FOOT -> R.string.region_left_foot
    BodyRegion.RIGHT_FOOT -> R.string.region_right_foot
}

@StringRes
private fun SkinType.label(): Int = when (this) {
    SkinType.I -> R.string.skin_type_1
    SkinType.II -> R.string.skin_type_2
    SkinType.III -> R.string.skin_type_3
    SkinType.IV -> R.string.skin_type_4
    SkinType.V -> R.string.skin_type_5
    SkinType.VI -> R.string.skin_type_6
}

@StringRes
private fun SkinArea.label(): Int = when (this) {
    SkinArea.NORMAL -> R.string.skin_area_normal
    SkinArea.MUCOSA -> R.string.skin_area_mucosa
    SkinArea.NAIL -> R.string.skin_area_nail
    SkinArea.OPEN_WOUND -> R.string.skin_area_open_wound
    SkinArea.COVERED -> R.string.skin_area_covered
}

@Composable
private fun eligibilityHeader(index: Int) = StepHeader(
    line = stringResource(R.string.step_eligibility),
    subLine = stringResource(R.string.step_eligibility_sub, index),
    spokenLine = stringResource(R.string.step_eligibility_a11y, index),
    progress = 0.5f,
)

@Composable
private fun eligibilityFooter(@StringRes footer: Int) = StepFooter(
    infoCard = stringResource(R.string.eligibility_info_card),
    footer = stringResource(footer),
)

/** Schritt 1: Körperstelle. */
@Composable
fun RegionStep(viewModel: CheckFlowViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val selected by viewModel.region.collectAsState()
    val line = stringResource(R.string.step_region)
    EligibilityStepScreen(
        appBarTitle = stringResource(R.string.check_region_title),
        header = StepHeader(line = line, progress = 0.25f),
        question = stringResource(R.string.region_question),
        explanation = stringResource(R.string.region_explanation),
        options = BodyRegion.entries.map { StepOption(it, stringResource(it.label())) },
        selected = selected,
        onSelect = viewModel::selectRegion,
        onBack = onBack,
        onNext = onNext,
    )
}

/** Schritt 2a: Alter. */
@Composable
fun AgeStep(viewModel: CheckFlowViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val selected by viewModel.age.collectAsState()
    EligibilityStepScreen(
        appBarTitle = stringResource(R.string.check_eligibility_title),
        header = eligibilityHeader(1),
        question = stringResource(R.string.age_question),
        explanation = stringResource(R.string.age_explanation),
        options = listOf(
            StepOption(AgeGroup.ADULT, stringResource(R.string.age_adult)),
            StepOption(AgeGroup.UNDER_18, stringResource(R.string.age_under_18)),
        ),
        selected = selected,
        onSelect = viewModel::selectAge,
        onBack = onBack,
        onNext = onNext,
        footer = eligibilityFooter(R.string.eligibility_footer),
    )
}

/** Schritt 2b: Hauttyp. */
@Composable
fun SkinTypeStep(viewModel: CheckFlowViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val selected by viewModel.skinType.collectAsState()
    val unsupported = stringResource(R.string.skin_type_unsupported)
    EligibilityStepScreen(
        appBarTitle = stringResource(R.string.check_eligibility_title),
        header = eligibilityHeader(2),
        question = stringResource(R.string.skin_type_question),
        explanation = stringResource(R.string.skin_type_explanation),
        options = SkinType.entries.map {
            val note = if (it == SkinType.V || it == SkinType.VI) unsupported else null
            StepOption(it, stringResource(it.label()), note)
        },
        selected = selected,
        onSelect = viewModel::selectSkinType,
        onBack = onBack,
        onNext = onNext,
        footer = eligibilityFooter(R.string.eligibility_footer),
    )
}

/** Schritt 2c: Hautbereich. */
@Composable
fun SkinAreaStep(viewModel: CheckFlowViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val selected by viewModel.skinArea.collectAsState()
    EligibilityStepScreen(
        appBarTitle = stringResource(R.string.check_eligibility_title),
        header = eligibilityHeader(3).copy(progress = 0.5f),
        question = stringResource(R.string.skin_area_question),
        explanation = stringResource(R.string.skin_area_explanation),
        options = SkinArea.entries.map { StepOption(it, stringResource(it.label())) },
        selected = selected,
        onSelect = viewModel::selectSkinArea,
        onBack = onBack,
        onNext = onNext,
        footer = eligibilityFooter(R.string.skin_area_footer),
    )
}
