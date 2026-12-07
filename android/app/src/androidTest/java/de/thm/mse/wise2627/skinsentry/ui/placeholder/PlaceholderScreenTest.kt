package de.thm.mse.wise2627.skinsentry.ui.placeholder

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
class PlaceholderScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int) = context.getString(id)

    @Test
    fun showsTitleAsHeadingBodyAndCallbacks() {
        var back = 0
        var action = 0
        composeRule.setContent {
            SkinSentryTheme {
                PlaceholderScreen(
                    title = str(R.string.check_eligibility_title),
                    onBack = { back++ },
                    actionLabel = str(R.string.action_next),
                    onAction = { action++ },
                )
            }
        }
        composeRule.onNodeWithText(str(R.string.check_eligibility_title))
            .assertIsDisplayed()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        composeRule.onNodeWithText(str(R.string.placeholder_body)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(str(R.string.action_back)).performClick()
        composeRule.onNodeWithText(str(R.string.action_next))
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        assertEquals(1, back)
        assertEquals(1, action)
    }

    @Test
    fun largeFontKeepsButtonReachable() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2.0f)) {
                SkinSentryTheme {
                    PlaceholderScreen(
                        title = str(R.string.check_eligibility_title),
                        onBack = {},
                        actionLabel = str(R.string.action_next),
                        onAction = {},
                    )
                }
            }
        }
        composeRule.onNodeWithText(str(R.string.placeholder_body)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.action_next)).performScrollTo().assertIsDisplayed()
    }
}
