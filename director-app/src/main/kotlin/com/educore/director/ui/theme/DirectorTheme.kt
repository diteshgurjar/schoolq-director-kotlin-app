package com.educore.director.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object DirectorPalette {
    val NavyPrimary = Color(0xFF1E3A8A)
    val NavyDark = Color(0xFF102A56)
    val RoyalBlue = Color(0xFF1D4ED8)
    val BgLight = Color(0xFFF3F6FB)
    val SurfaceLight = Color(0xFFFFFFFF)
    val CardBorderLight = Color(0xFFE2E8F0)
    val TextPrimaryLight = Color(0xFF0F172A)
    val TextMutedLight = Color(0xFF64748B)

    val BgDark = Color(0xFF0B1220)
    val SurfaceDark = Color(0xFF131D33)
    val CardBorderDark = Color(0xFF233252)
    val TextPrimaryDark = Color(0xFFF1F5F9)
    val TextMutedDark = Color(0xFF94A3B8)

    val PresentGreen = Color(0xFF15803D)
    val PresentBgLight = Color(0xFFDCFCE7)
    val PresentBgDark = Color(0xFF0F2D1D)

    val AbsentRed = Color(0xFFDC2626)
    val AbsentBgLight = Color(0xFFFEE2E2)
    val AbsentBgDark = Color(0xFF331418)

    val WarningAmber = Color(0xFFD97706)
    val WarningBgLight = Color(0xFFFEF3C7)
    val WarningBgDark = Color(0xFF33260E)

    val InfoBlue = Color(0xFF1D4ED8)
    val InfoBgLight = Color(0xFFDBEAFE)
    val InfoBgDark = Color(0xFF16284C)
}

@Immutable
data class DirectorColors(
    val headerGradientStart: Color,
    val headerGradientEnd: Color,
    val cardBorder: Color,
    val presentFg: Color,
    val presentBg: Color,
    val absentFg: Color,
    val absentBg: Color,
    val warningFg: Color,
    val warningBg: Color,
    val infoFg: Color,
    val infoBg: Color,
    val mutedTileBg: Color
)

val LocalDirectorColors = staticCompositionLocalOf {
    DirectorColors(
        headerGradientStart = DirectorPalette.NavyDark,
        headerGradientEnd = DirectorPalette.NavyPrimary,
        cardBorder = DirectorPalette.CardBorderLight,
        presentFg = DirectorPalette.PresentGreen,
        presentBg = DirectorPalette.PresentBgLight,
        absentFg = DirectorPalette.AbsentRed,
        absentBg = DirectorPalette.AbsentBgLight,
        warningFg = DirectorPalette.WarningAmber,
        warningBg = DirectorPalette.WarningBgLight,
        infoFg = DirectorPalette.InfoBlue,
        infoBg = DirectorPalette.InfoBgLight,
        mutedTileBg = Color(0xFFF8FAFC)
    )
}

private val LightColors = lightColorScheme(
    primary = DirectorPalette.NavyPrimary,
    onPrimary = Color.White,
    secondary = DirectorPalette.RoyalBlue,
    onSecondary = Color.White,
    background = DirectorPalette.BgLight,
    onBackground = DirectorPalette.TextPrimaryLight,
    surface = DirectorPalette.SurfaceLight,
    onSurface = DirectorPalette.TextPrimaryLight,
    surfaceVariant = Color(0xFFEEF2F7),
    onSurfaceVariant = DirectorPalette.TextMutedLight,
    error = DirectorPalette.AbsentRed
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0A1428),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF081426),
    background = DirectorPalette.BgDark,
    onBackground = DirectorPalette.TextPrimaryDark,
    surface = DirectorPalette.SurfaceDark,
    onSurface = DirectorPalette.TextPrimaryDark,
    surfaceVariant = Color(0xFF1A2844),
    onSurfaceVariant = DirectorPalette.TextMutedDark,
    error = Color(0xFFF87171)
)

@Composable
fun DirectorTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val ext = if (darkTheme) {
        DirectorColors(
            headerGradientStart = Color(0xFF0D1D3A),
            headerGradientEnd = Color(0xFF18305E),
            cardBorder = DirectorPalette.CardBorderDark,
            presentFg = Color(0xFF4ADE80),
            presentBg = DirectorPalette.PresentBgDark,
            absentFg = Color(0xFFF87171),
            absentBg = DirectorPalette.AbsentBgDark,
            warningFg = Color(0xFFFBBF24),
            warningBg = DirectorPalette.WarningBgDark,
            infoFg = Color(0xFF93C5FD),
            infoBg = DirectorPalette.InfoBgDark,
            mutedTileBg = Color(0xFF18243E)
        )
    } else {
        DirectorColors(
            headerGradientStart = DirectorPalette.NavyDark,
            headerGradientEnd = DirectorPalette.NavyPrimary,
            cardBorder = DirectorPalette.CardBorderLight,
            presentFg = DirectorPalette.PresentGreen,
            presentBg = DirectorPalette.PresentBgLight,
            absentFg = DirectorPalette.AbsentRed,
            absentBg = DirectorPalette.AbsentBgLight,
            warningFg = DirectorPalette.WarningAmber,
            warningBg = DirectorPalette.WarningBgLight,
            infoFg = DirectorPalette.InfoBlue,
            infoBg = DirectorPalette.InfoBgLight,
            mutedTileBg = Color(0xFFF8FAFC)
        )
    }

    CompositionLocalProvider(LocalDirectorColors provides ext) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            content = content
        )
    }
}
