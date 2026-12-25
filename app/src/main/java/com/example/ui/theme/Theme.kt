package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SmartPlayDarkScheme = darkColorScheme(
    primary = RoyalViolet,
    onPrimary = TextPrimary,
    primaryContainer = VioletDeep,
    onPrimaryContainer = VioletBright,
    secondary = ElectricBlue,
    onSecondary = ObsidianDeep,
    secondaryContainer = ElectricBlueDeep,
    onSecondaryContainer = CyanSoft,
    tertiary = LuxuryGold,
    onTertiary = ObsidianDeep,
    tertiaryContainer = GoldAntique,
    onTertiaryContainer = GoldChampagne,
    background = ObsidianDeep,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianNight,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianCard,
    surfaceContainerHighest = ObsidianElevated,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineBright,
    error = RoseAlert,
    onError = ObsidianDeep,
    errorContainer = RoseDeep,
    onErrorContainer = TextPrimary
)

private val SmartPlayHighContrastScheme = SmartPlayDarkScheme.copy(
    background = HighContrastBg,
    surface = HighContrastBg,
    surfaceVariant = HighContrastCard,
    surfaceContainer = HighContrastCard,
    outline = HighContrastOutline,
    primary = VioletBright,
    secondary = ElectricBlue,
    tertiary = GoldChampagne
)

val SmartPlayShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SmartPlayMahnTheme(
    isArabic: Boolean = true,
    highContrast: Boolean = false,
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val colorScheme = if (highContrast) SmartPlayHighContrastScheme else SmartPlayDarkScheme
    val typography = buildAppTypography(
        isArabic = isArabic,
        scaleMultiplier = if (largeText) 1.15f else 1.0f
    )

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = SmartPlayShapes,
            content = content
        )
    }
}
