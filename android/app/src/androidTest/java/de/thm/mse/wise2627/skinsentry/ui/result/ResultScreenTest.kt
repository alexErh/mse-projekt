package de.thm.mse.wise2627.skinsentry.ui.result

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResultScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int) = context.getString(id)

    private var primary = 0
    private var finish = 0

    private fun show(level: RiskLevel?) {
        composeRule.setContent {
            SkinSentryTheme {
                ResultScreen(
                    riskLevel = level,
                    region = BodyRegion.CHEST,
                    takenAt = Instant.parse("2026-12-22T08:41:00Z"),
                    photoFile = null,
                    onBack = {},
                    onPrimary = { primary++ },
                    onFinishWithoutSaving = { finish++ },
                )
            }
        }
    }

    private fun assertShown(vararg textRes: Int) = textRes.forEach {
        composeRule.onNodeWithText(str(it)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun lowShowsLevelTextAndAdvice() {
        show(RiskLevel.LOW)
        assertShown(
            R.string.result_low_title, R.string.result_low_text,
            R.string.result_low_advice_title, R.string.result_low_advice,
            R.string.result_disclaimer, R.string.region_chest,
        )
    }

    @Test
    fun mediumShowsLevelTextAndAdvice() {
        show(RiskLevel.MEDIUM)
        assertShown(
            R.string.result_medium_title, R.string.result_medium_text,
            R.string.result_medium_advice_title, R.string.result_medium_advice,
            R.string.result_disclaimer,
        )
    }

    @Test
    fun highShowsLevelTextAndAdvice() {
        show(RiskLevel.HIGH)
        assertShown(
            R.string.result_high_title, R.string.result_high_text,
            R.string.result_high_advice_title, R.string.result_high_advice,
            R.string.result_disclaimer,
        )
    }

    @Test
    fun withoutLevelShowsNeutralCardDisclaimerAndDone() {
        show(null)
        assertShown(R.string.result_none_title, R.string.result_none_text, R.string.result_disclaimer)
        composeRule.onNodeWithText(str(R.string.action_done)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.action_finish_without_saving)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.action_save)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.result_low_advice_title)).assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.action_done)).performClick()
        assertEquals(1, primary)
    }

    @Test
    fun withLevelOffersSaveAndFinishWithoutSaving() {
        show(RiskLevel.HIGH)
        composeRule.onNodeWithText(str(R.string.action_save)).performClick()
        composeRule.onNodeWithText(str(R.string.action_finish_without_saving)).performClick()
        assertEquals(1, primary)
        assertEquals(1, finish)
        composeRule.onNodeWithText(str(R.string.action_done)).assertDoesNotExist()
    }

    @Test
    fun takenAtShowsDateAndTime() {
        show(RiskLevel.LOW)
        composeRule.onNodeWithText(" · ", substring = true).assertIsDisplayed()
    }
}
