package de.thm.mse.wise2627.skinsentry

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.thm.mse.wise2627.skinsentry.ui.navigation.AppNavHost
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Nur helles Theme: dunkle Systemleisten-Icons auch im System-Dunkelmodus.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        val app = application as SkinSentryApplication
        setContent {
            SkinSentryTheme {
                AppNavHost(
                    skinSpotRepository = app.skinSpotRepository,
                    saveNewSkinSpot = app.saveNewSkinSpot,
                    riskAssessor = app.riskAssessor,
                )
            }
        }
    }
}