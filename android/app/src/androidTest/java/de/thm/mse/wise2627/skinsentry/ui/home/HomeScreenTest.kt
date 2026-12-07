package de.thm.mse.wise2627.skinsentry.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int) = context.getString(id)

    @Test
    fun showsTextsFromResources() {
        composeRule.setContent { SkinSentryTheme { HomeScreen() } }

        composeRule.onNodeWithText(str(R.string.app_name)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.home_title))
            .assertIsDisplayed()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        composeRule.onNodeWithText(str(R.string.home_subtitle)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.home_start_check), useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun buttonClickCallsOnStartCheck() {
        var clicks = 0
        composeRule.setContent { SkinSentryTheme { HomeScreen(onStartCheck = { clicks++ }) } }

        composeRule.onNodeWithText(str(R.string.home_start_check))
            .assertHasClickAction()
            .performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun largeFontKeepsButtonReachable() {
        var clicks = 0
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                SkinSentryTheme { HomeScreen(onStartCheck = { clicks++ }) }
            }
        }

        composeRule.onNodeWithText(str(R.string.home_subtitle)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.home_start_check))
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(56.dp)
            .performClick()

        assertEquals(1, clicks)
    }
}
