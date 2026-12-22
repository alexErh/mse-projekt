package de.thm.mse.wise2627.skinsentry.ui.check

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.domain.ExclusionReason
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExcludedScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int) = context.getString(id)

    private data class Texts(val title: Int, val reason: Int, val advice: Int)

    private val texts = mapOf(
        ExclusionReason.UNDER_18 to Texts(R.string.excluded_under_18_title, R.string.excluded_under_18_reason, R.string.excluded_under_18_advice),
        ExclusionReason.SKIN_TYPE_V_VI to Texts(R.string.excluded_skin_type_title, R.string.excluded_skin_type_reason, R.string.excluded_skin_type_advice),
        ExclusionReason.MUCOSA to Texts(R.string.excluded_mucosa_title, R.string.excluded_mucosa_reason, R.string.excluded_mucosa_advice),
        ExclusionReason.NAIL to Texts(R.string.excluded_nail_title, R.string.excluded_nail_reason, R.string.excluded_nail_advice),
        ExclusionReason.OPEN_WOUND to Texts(R.string.excluded_open_wound_title, R.string.excluded_open_wound_reason, R.string.excluded_open_wound_advice),
        ExclusionReason.COVERED to Texts(R.string.excluded_covered_title, R.string.excluded_covered_reason, R.string.excluded_covered_advice),
    )

    private var reason by mutableStateOf(ExclusionReason.UNDER_18)
    private var backCount = 0
    private var homeCount = 0

    private fun show(initial: ExclusionReason) {
        reason = initial
        composeRule.setContent {
            SkinSentryTheme {
                ExcludedScreen(reason = reason, onBack = { backCount++ }, onBackHome = { homeCount++ })
            }
        }
    }

    @Test
    fun everyReasonShowsOwnTitleReasonAndAdviceFromResources() {
        show(ExclusionReason.UNDER_18)
        assertEquals(ExclusionReason.entries.toSet(), texts.keys)
        for (r in ExclusionReason.entries) {
            composeRule.runOnUiThread { reason = r }
            composeRule.waitForIdle()
            val t = texts.getValue(r)
            composeRule.onNodeWithText(str(R.string.check_excluded_title)).assertIsDisplayed()
            composeRule.onNodeWithText(str(R.string.excluded_heading)).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(str(t.title)).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(str(t.reason)).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(str(R.string.excluded_advice_title)).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(str(t.advice)).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(str(R.string.excluded_note)).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(str(R.string.action_back_home)).assertIsDisplayed()
        }
    }

    @Test
    fun textsDifferPairwisePerReason() {
        val all = texts.values.flatMap { listOf(str(it.title), str(it.reason), str(it.advice)) }
        assertEquals(18, all.size)
        assertEquals(18, all.toSet().size)
        assertTrue(all.none { it.isBlank() })
    }

    @Test
    fun skinTypeReasonUsesNeutralText() {
        assertEquals(
            "Für diese Hauttypen kann die App noch keine verlässliche Einschätzung geben. " +
                "Die Grenze liegt an der App, nicht an deiner Haut.",
            str(R.string.excluded_skin_type_reason),
        )
    }

    @Test
    fun buttonAndArrowCallTheirCallbacks() {
        show(ExclusionReason.NAIL)
        composeRule.onNodeWithContentDescription(str(R.string.action_back)).performClick()
        assertEquals(1, backCount)
        composeRule.onNodeWithText(str(R.string.action_back_home)).performClick()
        assertEquals(1, homeCount)
    }
}
