package de.thm.mse.wise2627.skinsentry.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun style(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
)

// Systemschrift statt der Inter-artigen Mock-Schrift (keine Schriftdateien).
val SkinSentryTypography = Typography(
    headlineMedium = style(28, 36, FontWeight.Bold),
    titleLarge = style(24, 32, FontWeight.SemiBold),
    titleMedium = style(18, 24, FontWeight.SemiBold),
    titleSmall = style(16, 22, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    labelLarge = style(16, 24, FontWeight.SemiBold),
    labelMedium = style(12, 16, FontWeight.Medium),
)
