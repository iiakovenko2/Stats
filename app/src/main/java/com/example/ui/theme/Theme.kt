package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StatPulseExtendedColors(
    val mastered: Color,
    val masteredContainer: Color,
    val onMasteredContainer: Color,
    val needsReview: Color,
    val needsReviewContainer: Color,
    val onNeedsReviewContainer: Color,
    val formulaSurface: Color,
    val onFormulaSurface: Color,
    val formulaAccent: Color,
    val cardElevated: Color
)

private val LightExtendedColors = StatPulseExtendedColors(
    mastered = EmeraldTeal,
    masteredContainer = EmeraldContainerLight,
    onMasteredContainer = OnEmeraldContainerLight,
    needsReview = Terracotta,
    needsReviewContainer = TerracottaContainerLight,
    onNeedsReviewContainer = OnTerracottaContainerLight,
    formulaSurface = FormulaSurfaceLight,
    onFormulaSurface = FormulaTextLight,
    formulaAccent = FormulaAccentLight,
    cardElevated = CrispSurface
)

private val DarkExtendedColors = StatPulseExtendedColors(
    mastered = EmeraldLightDark,
    masteredContainer = EmeraldContainerDark,
    onMasteredContainer = OnEmeraldContainerDark,
    needsReview = TerracottaLightDark,
    needsReviewContainer = TerracottaContainerDark,
    onNeedsReviewContainer = OnTerracottaContainerDark,
    formulaSurface = FormulaSurfaceDark,
    onFormulaSurface = FormulaTextDark,
    formulaAccent = FormulaAccentDark,
    cardElevated = SlateCard
)

val LocalStatPulseColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltInk,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainerLight,
    onSecondaryContainer = OnTerracottaContainerLight,
    tertiary = EmeraldTeal,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = OnEmeraldContainerLight,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = IvoryBackground,
    onSurface = InkPrimary,
    surfaceVariant = WarmPaperVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CrispSurface,
    surfaceContainerLow = Color(0xFFF6F3EC),
    surfaceContainer = WarmPaperVariant,
    surfaceContainerHigh = Color(0xFFE7E2D8),
    outline = WarmOutline,
    outlineVariant = Color(0xFFE4DED4),
    error = ErrorRedLight,
    errorContainer = ErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltLightDark,
    onPrimary = OnCobaltDark,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = OnCobaltContainerDark,
    secondary = TerracottaLightDark,
    onSecondary = OnTerracottaDark,
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = OnTerracottaContainerDark,
    tertiary = EmeraldLightDark,
    onTertiary = OnEmeraldDark,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = SlateMidnight,
    onBackground = TextOnDark,
    surface = SlateMidnight,
    onSurface = TextOnDark,
    surfaceVariant = SlateContainer,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = Color(0xFF0A101B),
    surfaceContainerLow = SlateCard,
    surfaceContainer = SlateContainer,
    surfaceContainerHigh = Color(0xFF2B3B57),
    outline = SlateOutline,
    outlineVariant = Color(0xFF2A3851),
    error = ErrorRedDark,
    errorContainer = ErrorContainerDark
)

val StatPulseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun StatPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalStatPulseColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = StatPulseShapes,
            content = content
        )
    }
}
