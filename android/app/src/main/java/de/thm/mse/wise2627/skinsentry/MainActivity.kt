package de.thm.mse.wise2627.skinsentry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.thm.mse.wise2627.skinsentry.ui.home.HomeScreen
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            SkinSentryTheme {
                HomeScreen()
            }
        }
    }
}