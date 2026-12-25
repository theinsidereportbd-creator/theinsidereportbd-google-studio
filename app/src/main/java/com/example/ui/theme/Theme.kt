package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

@Immutable
data class EditorialPalette(
    val navyDeep: Color,
    val navyCard: Color,
    val navyElevated: Color,
    val goldDeep: Color,
    val gold: Color,
    val goldLight: Color,
    val goldShine: Color,
    val borderGold: Color,
    val borderGoldSubtle: Color,
    val textMain: Color,
    val textMuted: Color,
    val goldContainer: Color,
    val liveRed: Color,
)

val StandardEditorialPalette = EditorialPalette(
    navyDeep = Navy950,
    navyCard = Navy900,
    navyElevated = Navy800,
    goldDeep = Gold600,
    gold = Gold500,
    goldLight = Gold300,
    goldShine = GoldShine,
    borderGold = BorderGold,
    borderGoldSubtle = BorderGoldSubtle,
    textMain = TextMain,
    textMuted = TextMuted,
    goldContainer = GoldContainer,
    liveRed = LiveRed,
)

val HighContrastEditorialPalette = EditorialPalette(
    navyDeep = HcNavy950,
    navyCard = HcNavy900,
    navyElevated = HcNavy800,
    goldDeep = Gold600,
    gold = Gold500,
    goldLight = HcBorderGold,
    goldShine = GoldShine,
    borderGold = HcBorderGold,
    borderGoldSubtle = BorderGold,
    textMain = Color.White,
    textMuted = HcTextMuted,
    goldContainer = Color(0x40DEA11C),
    liveRed = LiveRed,
)

val LocalEditorialPalette = staticCompositionLocalOf { StandardEditorialPalette }

private val StandardColorScheme = darkColorScheme(
    primary = Gold500,
    onPrimary = Navy950,
    primaryContainer = GoldContainer,
    onPrimaryContainer = Gold300,
    secondary = Gold600,
    onSecondary = TextMain,
    secondaryContainer = Navy800,
    onSecondaryContainer = Gold300,
    tertiary = LiveRed,
    onTertiary = Color.White,
    background = Navy950,
    onBackground = TextMain,
    surface = Navy900,
    onSurface = TextMain,
    surfaceVariant = Navy800,
    onSurfaceVariant = TextMuted,
    outline = BorderGold,
    outlineVariant = BorderGoldSubtle,
    error = LiveRed,
    onError = Color.White,
)

private val HighContrastColorScheme = darkColorScheme(
    primary = Gold500,
    onPrimary = HcNavy950,
    primaryContainer = Color(0x40DEA11C),
    onPrimaryContainer = HcBorderGold,
    secondary = Gold600,
    onSecondary = Color.White,
    secondaryContainer = HcNavy800,
    onSecondaryContainer = Color.White,
    tertiary = LiveRed,
    onTertiary = Color.White,
    background = HcNavy950,
    onBackground = Color.White,
    surface = HcNavy900,
    onSurface = Color.White,
    surfaceVariant = HcNavy800,
    onSurfaceVariant = HcTextMuted,
    outline = HcBorderGold,
    outlineVariant = BorderGold,
    error = LiveRed,
    onError = Color.White,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun InsideReportTheme(
    highContrast: Boolean = false,
    userFontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (highContrast) HighContrastColorScheme else StandardColorScheme
    val palette = if (highContrast) HighContrastEditorialPalette else StandardEditorialPalette
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * userFontScale).coerceIn(0.8f, 1.45f),
    )

    CompositionLocalProvider(
        LocalEditorialPalette provides palette,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
