package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.MainActivity
import de.thm.mse.wise2627.skinsentry.R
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
    fun recreateKeepsRouteAndBackStack() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.onNodeWithText(str(R.string.action_next)).performClick()
        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()

        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.onNodeWithText(str(R.string.check_eligibility_title)).assertIsDisplayed()
    }
}
