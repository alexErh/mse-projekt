package de.thm.mse.wise2627.skinsentry.ui.placeholder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** UX-Spezifikation #11, Zustände: Scroll-Position bleibt beim Neuaufbau (Drehen) erhalten. */
@RunWith(AndroidJUnit4::class)
class PlaceholderScrollRestoreTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun scrollPositionSurvivesRecreation() {
        val tester = StateRestorationTester(composeRule)
        tester.setContent {
            SkinSentryTheme {
                // Niedriger Bereich, damit der Inhalt scrollen muss.
                Box(Modifier.height(180.dp)) {
                    PlaceholderScreen(title = "Titel", onBack = {}, actionLabel = "Weiter")
                }
            }
        }
        val button = composeRule.onNodeWithText("Weiter")
        val topBefore = button.getUnclippedBoundsInRoot().top
        button.performScrollTo()
        composeRule.waitForIdle()
        val topScrolled = button.getUnclippedBoundsInRoot().top
        assertTrue("Inhalt muss gescrollt sein", topScrolled < topBefore)

        tester.emulateSavedInstanceStateRestore()

        assertEquals(topScrolled, composeRule.onNodeWithText("Weiter").getUnclippedBoundsInRoot().top)
    }
}
