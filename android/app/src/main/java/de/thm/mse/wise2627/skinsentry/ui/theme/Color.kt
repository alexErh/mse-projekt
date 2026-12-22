package de.thm.mse.wise2627.skinsentry.ui.theme

import androidx.compose.ui.graphics.Color

// Farbwerte nach Mock (docs/konzept/latex/images/ui-mock/01_home.png) und UX-Spezifikation zu #10.

val Green = Color(0xFF24786A)
val GreenLight = Color(0xFFE7F3ED)
val GreenDark = Color(0xFF18332F)
val GreenGrey = Color(0xFF4A6159)
val Blue = Color(0xFF37657F)
val BlueLight = Color(0xFFEDF4F8)
val White = Color(0xFFFFFFFF)
val Background = Color(0xFFF7F9F8)
val SurfaceVariant = Color(0xFFEDF2EF)
val Outline = Color(0xFF7C8F88)
val OutlineVariant = Color(0xFFE0E9E4)
val Red = Color(0xFFA4463E)
val RedLight = Color(0xFFFBEDE9)

// Risikostufen (keine Material-3-Rolle): je Container und Text. Stufe nie nur über Farbe anzeigen.
val RiskLowContainer = GreenLight
val RiskLowContent = Green
val RiskMediumContainer = Color(0xFFFBF2DE)
val RiskMediumContent = Color(0xFF936422)
val RiskHighContainer = RedLight
val RiskHighContent = Red
