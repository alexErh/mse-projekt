package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.MainActivity
import de.thm.mse.wise2627.skinsentry.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** K4: Activity-Neuaufbau (Drehen) behält Route und Back-Stack. */
@RunWith(AndroidJUnit4::class)
class RotationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int) = context.getString(id)

    @Test
    fun recreateKeepsRouteSelectionAndBackStack() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.onNodeWithText(str(R.string.region_chest)).performScrollTo().performClick()
        composeRule.onNodeWithText(str(R.string.action_next)).performClick()
        composeRule.onNodeWithText(str(R.string.age_adult)).performClick()
        composeRule.onNodeWithText(str(R.string.age_adult)).assertIsSelected()

        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithText(str(R.string.age_question)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.age_adult)).assertIsSelected()
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.onNodeWithText(str(R.string.region_question)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.region_chest)).assertIsSelected()
    }

    /**
     * Prüft eine Position vor dem Listenende: Ganz unten kappt Compose sie beim Neuaufbau um die
     * Höhe der Systemleisten, weil deren Insets im ersten Layout noch fehlen.
     */
    @Test
    fun recreateKeepsScrollPositionOfRegionList() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.onNodeWithText(str(R.string.region_right_lower_leg)).performScrollTo()
        val before = scrollPosition()
        assertTrue("Liste muss gescrollt sein", before > 0f)

        composeRule.activityRule.scenario.recreate()

        assertEquals(before, scrollPosition())
        composeRule.onNodeWithText(str(R.string.region_right_lower_leg)).assertIsDisplayed()
    }

    private fun scrollPosition(): Float =
        composeRule.onNode(hasScrollAction()).fetchSemanticsNode()
            .config[SemanticsProperties.VerticalScrollAxisRange].value()
}
