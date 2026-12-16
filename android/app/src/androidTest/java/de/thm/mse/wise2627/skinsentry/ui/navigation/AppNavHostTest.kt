package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.SkinSentryApplication
import de.thm.mse.wise2627.skinsentry.domain.ExclusionReason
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
        val app = context.applicationContext as SkinSentryApplication
        composeRule.setContent {
            navController = rememberNavController()
            SkinSentryTheme {
                AppNavHost(
                    skinSpotRepository = app.skinSpotRepository,
                    saveNewSkinSpot = app.saveNewSkinSpot,
                    navController = navController,
                )
            }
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

    private fun choose(labelRes: Int) {
        composeRule.onNodeWithText(str(labelRes)).performScrollTo().performClick()
    }

    private fun chooseAndNext(labelRes: Int) {
        choose(labelRes)
        clickNext()
    }

    private fun startCheck() {
        composeRule.onNodeWithText(str(R.string.home_start_check)).performClick()
        composeRule.waitForIdle()
    }

    private fun toAge() {
        startCheck()
        chooseAndNext(R.string.region_chest)
    }

    private fun toSkinType() {
        toAge()
        chooseAndNext(R.string.age_adult)
    }

    private fun toSkinArea() {
        toSkinType()
        chooseAndNext(R.string.skin_type_3)
    }

    private fun currentDestination() = navController.currentBackStackEntry!!.destination

    private fun assertOnRoute(check: (androidx.navigation.NavDestination) -> Boolean) {
        composeRule.runOnUiThread { assertTrue(check(currentDestination())) }
    }

    @Test
    fun startToCheckAndBackReturnsToHome() {
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        startCheck()
        composeRule.onNodeWithText(str(R.string.check_region_title)).assertIsDisplayed()
        back()
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
    }

    @Test
    fun suitableInputRunsRegionAgeSkinTypeSkinAreaCamera() {
        startCheck()
        assertOnRoute { it.hasRoute<CheckRegion>() && it.parent!!.hasRoute<CheckGraph>() }
        composeRule.onNodeWithText(str(R.string.step_region)).assertIsDisplayed()
        chooseAndNext(R.string.region_chest)

        assertOnRoute { it.hasRoute<CheckAge>() }
        composeRule.onNodeWithText(str(R.string.check_eligibility_title)).assertIsDisplayed()
        chooseAndNext(R.string.age_adult)

        assertOnRoute { it.hasRoute<CheckSkinType>() }
        chooseAndNext(R.string.skin_type_3)

        assertOnRoute { it.hasRoute<CheckSkinArea>() }
        chooseAndNext(R.string.skin_area_normal)

        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()
        assertOnRoute { it.hasRoute<CheckCamera>() }
    }

    @Test
    fun stepsShowStepLineAndEligibilityCounter() {
        toAge()
        composeRule.onNodeWithText(context.getString(R.string.step_eligibility_a11y, 1)).assertIsDisplayed()
        chooseAndNext(R.string.age_adult)
        composeRule.onNodeWithText(context.getString(R.string.step_eligibility_a11y, 2)).assertIsDisplayed()
        chooseAndNext(R.string.skin_type_1)
        composeRule.onNodeWithText(context.getString(R.string.step_eligibility_a11y, 3)).assertIsDisplayed()
    }

    @Test
    fun nextIsDisabledWithoutSelectionInEveryStep() {
        startCheck()
        composeRule.onNodeWithText(str(R.string.action_next)).assertIsNotEnabled()
        choose(R.string.region_neck)
        composeRule.onNodeWithText(str(R.string.action_next)).assertIsEnabled()
        clickNext()
        composeRule.onNodeWithText(str(R.string.action_next)).assertIsNotEnabled()
        chooseAndNext(R.string.age_adult)
        composeRule.onNodeWithText(str(R.string.action_next)).assertIsNotEnabled()
        chooseAndNext(R.string.skin_type_2)
        composeRule.onNodeWithText(str(R.string.action_next)).assertIsNotEnabled()
        choose(R.string.skin_area_normal)
        composeRule.onNodeWithText(str(R.string.action_next)).assertIsEnabled()
    }

    @Test
    fun lastRegionIsReachableByScrollingAndSelectable() {
        startCheck()
        choose(R.string.region_right_foot)
        composeRule.onNodeWithText(str(R.string.region_right_foot)).assertIsSelected()
        clickNext()
        assertOnRoute { it.hasRoute<CheckAge>() }
    }

    @Test
    fun backWalksOneStepAtATimeAndKeepsSelection() {
        toSkinType()
        choose(R.string.skin_type_4)
        back()
        composeRule.onNodeWithText(str(R.string.age_question)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.age_adult)).assertIsSelected()
        composeRule.onNodeWithContentDescription(str(R.string.action_back)).performClick()
        composeRule.onNodeWithText(str(R.string.region_question)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.region_chest)).assertIsSelected()
        chooseAndNext(R.string.region_chest)
        chooseAndNext(R.string.age_adult)
        composeRule.onNodeWithText(str(R.string.skin_type_4)).assertIsSelected()
    }

    @Test
    fun tappingSelectedOptionAgainKeepsSelection() {
        startCheck()
        choose(R.string.region_neck)
        choose(R.string.region_neck)
        composeRule.onNodeWithText(str(R.string.region_neck)).assertIsSelected()
    }

    private fun assertExcluded(reason: ExclusionReason) {
        composeRule.onNodeWithText(str(R.string.check_excluded_title)).assertIsDisplayed()
        composeRule.runOnUiThread {
            assertTrue(currentDestination().hasRoute<CheckExcluded>())
            assertEquals(reason, navController.currentBackStackEntry!!.toRoute<CheckExcluded>().reason)
        }
    }

    @Test
    fun underEighteenEndsCheckBeforeSkinType() {
        toAge()
        chooseAndNext(R.string.age_under_18)
        assertExcluded(ExclusionReason.UNDER_18)
        assertEquals(0, countOnBackStack<CheckSkinType>())
    }

    @Test
    fun skinTypeVAndVIAreSelectableAndExcluded() {
        toSkinType()
        chooseAndNext(R.string.skin_type_5)
        assertExcluded(ExclusionReason.SKIN_TYPE_V_VI)
        back()
        chooseAndNext(R.string.skin_type_6)
        assertExcluded(ExclusionReason.SKIN_TYPE_V_VI)
    }

    @Test
    fun eachSkinAreaReasonIsPassedToExcludedScreen() {
        listOf(
            R.string.skin_area_mucosa to ExclusionReason.MUCOSA,
            R.string.skin_area_nail to ExclusionReason.NAIL,
            R.string.skin_area_open_wound to ExclusionReason.OPEN_WOUND,
            R.string.skin_area_covered to ExclusionReason.COVERED,
        ).forEachIndexed { index, (label, reason) ->
            if (index == 0) toSkinArea() else back()
            chooseAndNext(label)
            assertExcluded(reason)
        }
    }

    @Test
    fun backFromExcludedReturnsToTriggeringStepWithSelection() {
        toSkinArea()
        chooseAndNext(R.string.skin_area_nail)
        back()
        composeRule.onNodeWithText(str(R.string.skin_area_question)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.skin_area_nail)).assertIsSelected()
        chooseAndNext(R.string.skin_area_normal)
        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()
    }

    @Test
    fun backGestureOnExcludedNeverReachesPhotoOrResult() {
        toSkinArea()
        chooseAndNext(R.string.skin_area_nail)
        back()
        assertOnRoute { it.hasRoute<CheckSkinArea>() }
        assertNoPhotoOrResultOnBackStack()
        composeRule.onNodeWithText(str(R.string.skin_area_nail)).assertIsSelected()
    }

    @Test
    fun backArrowAndHomeButtonOnExcludedLeaveNoPhotoOrResult() {
        toAge()
        chooseAndNext(R.string.age_under_18)
        assertNoPhotoOrResultOnBackStack()
        composeRule.onNodeWithContentDescription(str(R.string.action_back)).performClick()
        composeRule.waitForIdle()
        assertOnRoute { it.hasRoute<CheckAge>() }
        assertNoPhotoOrResultOnBackStack()
        clickNext()
        composeRule.onNodeWithText(str(R.string.action_back_home)).performClick()
        composeRule.waitForIdle()
        assertNoPhotoOrResultOnBackStack()
        back()
        assertNoPhotoOrResultOnBackStack()
    }

    private fun assertNoPhotoOrResultOnBackStack() {
        assertEquals(0, countOnBackStack<CheckCamera>())
        assertEquals(0, countOnBackStack<CheckQuality>())
        assertEquals(0, countOnBackStack<CheckResult>())
    }

    @Test
    fun excludedBackToHomeRemovesWholeCheckGraph() {
        toAge()
        chooseAndNext(R.string.age_under_18)
        composeRule.onNodeWithText(str(R.string.action_back_home)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        assertCheckGraphGone()
    }

    private fun assertCheckGraphGone() {
        composeRule.runOnUiThread {
            val entries = navController.currentBackStack.value
            assertFalse(entries.any { it.destination.hasRoute<CheckGraph>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckRegion>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckAge>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckSkinType>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckSkinArea>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckExcluded>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckCamera>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckQuality>() })
            assertFalse(entries.any { it.destination.hasRoute<CheckResult>() })
        }
    }

    @Test
    fun newCheckAfterLeavingStartsEmpty() {
        toAge()
        chooseAndNext(R.string.age_under_18)
        composeRule.onNodeWithText(str(R.string.action_back_home)).performClick()
        composeRule.waitForIdle()
        startCheck()
        composeRule.onNodeWithText(str(R.string.region_chest)).performScrollTo()
        composeRule.onNodeWithText(str(R.string.action_next)).assertIsNotEnabled()
    }

    @Test
    fun doneRemovesWholeCheckGraphFromBackStack() {
        toSkinArea()
        chooseAndNext(R.string.skin_area_normal)
        // Foto und Bildprüfung überspringen: hier zählt nur, was „Fertig“ vom Back-Stack entfernt.
        composeRule.runOnUiThread { navController.navigate(CheckResult) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.action_done)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        assertCheckGraphGone()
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
        assertEquals(1, countOnBackStack<CheckRegion>())
    }

    @Test
    fun doubleTapNextAddsStepOnlyOnce() {
        startCheck()
        choose(R.string.region_chest)
        doubleTap(composeRule.onNodeWithText(str(R.string.action_next)))
        assertEquals(1, countOnBackStack<CheckAge>())
        assertEquals(0, countOnBackStack<CheckSkinType>())
    }

    @Test
    fun doubleTapNextOnExcludingStepOpensExcludedOnlyOnce() {
        toAge()
        choose(R.string.age_under_18)
        doubleTap(composeRule.onNodeWithText(str(R.string.action_next)))
        assertEquals(1, countOnBackStack<CheckExcluded>())
    }

    @Test
    fun doubleTapBackArrowKeepsHome() {
        startCheck()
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
