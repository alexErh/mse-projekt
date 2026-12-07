package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavHostTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int) = context.getString(id)
    private lateinit var navController: NavHostController

    @Before
    fun setUp() {
        composeRule.setContent {
            navController = rememberNavController()
            SkinSentryTheme { AppNavHost(navController = navController) }
        }
    }

    private fun back() {
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
    }

    private fun clickNext() {
        composeRule.onNodeWithText(str(R.string.action_next)).performClick()
        composeRule.waitForIdle()
    }

    private fun currentDestination() = navController.currentBackStackEntry!!.destination

    @Test
    fun startToCheckAndBackReturnsToHome() {
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.onNodeWithText(str(R.string.check_eligibility_title)).assertIsDisplayed()
        back()
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
    }

    @Test
    fun checkFlowIsNestedGraphWithThreeSteps() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread {
            assertTrue(currentDestination().hasRoute<CheckEligibility>())
            assertTrue(currentDestination().parent!!.hasRoute<CheckGraph>())
        }

        clickNext()
        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()
        composeRule.runOnUiThread { assertTrue(currentDestination().hasRoute<CheckCamera>()) }
        clickNext()
        composeRule.onNodeWithText(str(R.string.check_result_title)).assertIsDisplayed()
        composeRule.runOnUiThread { assertTrue(currentDestination().hasRoute<CheckResult>()) }
    }

    @Test
    fun backWalksOneStepAtATime() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        clickNext()
        clickNext()
        back()
        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(str(R.string.action_back)).performClick()
        composeRule.onNodeWithText(str(R.string.check_eligibility_title)).assertIsDisplayed()
    }

    @Test
    fun doneRemovesWholeCheckGraphFromBackStack() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        clickNext()
        clickNext()
        composeRule.onNodeWithText(str(R.string.action_done)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        composeRule.runOnUiThread {
            val entries = navController.currentBackStack.value
            assertFalse(entries.any { it.destination.hasRoute<CheckGraph>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckEligibility>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckCamera>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckResult>() })
        }
    }

    private inline fun <reified T : Any> countOnBackStack(): Int {
        var n = 0
        composeRule.runOnUiThread {
            n = navController.currentBackStack.value.count { it.destination.hasRoute<T>() }
        }
        return n
    }

    /** Zwei Klicks, bevor die Oberfläche neu aufgebaut wird (Doppeltipp). */
    private fun doubleTap(node: SemanticsNodeInteraction) {
        composeRule.mainClock.autoAdvance = false
        node.performClick()
        node.performClick()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }

    @Test
    fun doubleTapOpensCheckOnlyOnce() {
        doubleTap(composeRule.onNodeWithText(str(R.string.home_start_check)))
        assertEquals(1, countOnBackStack<CheckGraph>())
        assertEquals(1, countOnBackStack<CheckEligibility>())
    }

    @Test
    fun doubleTapNextAddsStepOnlyOnce() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.waitForIdle()
        doubleTap(composeRule.onNodeWithText(str(R.string.action_next)))
        assertEquals(1, countOnBackStack<CheckCamera>())
        assertEquals(0, countOnBackStack<CheckResult>())
    }

    @Test
    fun doubleTapBackArrowKeepsHome() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.waitForIdle()
        doubleTap(composeRule.onNodeWithContentDescription(str(R.string.action_back)))
        assertEquals(1, countOnBackStack<Home>())
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
    }

    @Test
    fun skinSpotsRouteIsPlaceholderWithoutBackArrowAndButton() {
        composeRule.runOnUiThread { navController.navigate(SkinSpots) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.skin_spots_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.placeholder_body)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(str(R.string.action_back)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.action_next)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.action_done)).assertDoesNotExist()
    }
}
