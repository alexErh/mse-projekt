package de.thm.mse.wise2627.skinsentry.ui.placeholder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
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
                // Niedriger Bereich und große Schrift, damit der Inhalt auf jedem Gerät
                // scrollen muss (Höhe von App-Leiste und Insets hängt vom API-Level ab).
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                    Box(Modifier.height(160.dp)) {
                        PlaceholderScreen(title = "Titel", onBack = {}, actionLabel = "Weiter")
                    }
                }
            }
        }
        val button = composeRule.onNodeWithText("Weiter")
        val topBefore = button.getUnclippedBoundsInRoot().top
        button.performScrollTo()
        composeRule.waitForIdle()
        val topScrolled = button.getUnclippedBoundsInRoot().top
        assertTrue("Inhalt muss gescrollt sein: vorher=$topBefore nachher=$topScrolled root=${composeRule.onRoot().getUnclippedBoundsInRoot()}", topScrolled < topBefore)

        tester.emulateSavedInstanceStateRestore()

        assertEquals(topScrolled, composeRule.onNodeWithText("Weiter").getUnclippedBoundsInRoot().top)
    }
}
