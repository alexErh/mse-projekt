package de.thm.mse.wise2627.skinsentry.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeTest {

    private val scheme = SkinSentryLightColorScheme

    @Test
    fun colorScheme_primaryAndSecondaryRolesMatchSpec() {
        assertEquals(Color(0xFF24786A), scheme.primary)
        assertEquals(Color(0xFFFFFFFF), scheme.onPrimary)
        assertEquals(Color(0xFFE7F3ED), scheme.primaryContainer)
        assertEquals(Color(0xFF18332F), scheme.onPrimaryContainer)
        assertEquals(Color(0xFF4A6159), scheme.secondary)
        assertEquals(Color(0xFFFFFFFF), scheme.onSecondary)
        assertEquals(Color(0xFFE7F3ED), scheme.secondaryContainer)
        assertEquals(Color(0xFF24786A), scheme.onSecondaryContainer)
        assertEquals(Color(0xFF37657F), scheme.tertiary)
        assertEquals(Color(0xFFEDF4F8), scheme.tertiaryContainer)
        assertEquals(Color(0xFF37657F), scheme.onTertiaryContainer)
    }

    @Test
    fun colorScheme_surfaceRolesMatchSpec() {
        assertEquals(Color(0xFFF7F9F8), scheme.background)
        assertEquals(Color(0xFF18332F), scheme.onBackground)
        assertEquals(Color(0xFFFFFFFF), scheme.surface)
        assertEquals(Color(0xFF18332F), scheme.onSurface)
        val white = Color(0xFFFFFFFF)
        assertEquals(white, scheme.surfaceContainerLowest)
        assertEquals(white, scheme.surfaceContainerLow)
        assertEquals(white, scheme.surfaceContainer)
        assertEquals(white, scheme.surfaceContainerHigh)
        assertEquals(white, scheme.surfaceContainerHighest)
        assertEquals(Color(0xFFEDF2EF), scheme.surfaceVariant)
        assertEquals(Color(0xFF4A6159), scheme.onSurfaceVariant)
        assertEquals(Color(0xFF7C8F88), scheme.outline)
        assertEquals(Color(0xFFE0E9E4), scheme.outlineVariant)
    }

    @Test
    fun colorScheme_errorRolesMatchSpec() {
        assertEquals(Color(0xFFA4463E), scheme.error)
        assertEquals(Color(0xFFFFFFFF), scheme.onError)
        assertEquals(Color(0xFFFBEDE9), scheme.errorContainer)
        assertEquals(Color(0xFFA4463E), scheme.onErrorContainer)
    }

    @Test
    fun riskLevelColors_matchSpec() {
        assertEquals(Color(0xFFE7F3ED), RiskLowContainer)
        assertEquals(Color(0xFF24786A), RiskLowContent)
        assertEquals(Color(0xFFFBF2DE), RiskMediumContainer)
        assertEquals(Color(0xFF936422), RiskMediumContent)
        assertEquals(Color(0xFFFBEDE9), RiskHighContainer)
        assertEquals(Color(0xFFA4463E), RiskHighContent)
    }

    @Test
    fun typography_matchesSpec() {
        val t = SkinSentryTypography
        assertStyle(t.headlineMedium, 28, 36, FontWeight.Bold)
        assertStyle(t.titleLarge, 24, 32, FontWeight.SemiBold)
        assertStyle(t.titleMedium, 18, 24, FontWeight.SemiBold)
        assertStyle(t.titleSmall, 16, 22, FontWeight.SemiBold)
        assertStyle(t.bodyLarge, 16, 24, FontWeight.Normal)
        assertStyle(t.bodyMedium, 14, 20, FontWeight.Normal)
        assertStyle(t.labelLarge, 16, 24, FontWeight.SemiBold)
        assertStyle(t.labelMedium, 12, 16, FontWeight.Medium)
    }

    @Test
    fun shapes_matchSpec() {
        assertEquals(RoundedCornerShape(8.dp), SkinSentryShapes.small)
        assertEquals(RoundedCornerShape(12.dp), SkinSentryShapes.medium)
        assertEquals(RoundedCornerShape(16.dp), SkinSentryShapes.large)
    }

    private fun assertStyle(style: TextStyle, size: Int, lineHeight: Int, weight: FontWeight) {
        assertEquals(FontFamily.Default, style.fontFamily)
        assertEquals(size.sp, style.fontSize)
        assertEquals(lineHeight.sp, style.lineHeight)
        assertEquals(weight, style.fontWeight)
        assertEquals(0.sp, style.letterSpacing)
    }
}
