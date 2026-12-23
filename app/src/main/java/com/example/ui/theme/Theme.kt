package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NewPrakashColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = DeepBlueContainer,
    onPrimaryContainer = SoftBlueText,
    secondary = CyanGlow,
    onSecondary = ObsidianBlack,
    secondaryContainer = HighlightSurface,
    onSecondaryContainer = PureWhite,
    tertiary = OfferGold,
    onTertiary = ObsidianBlack,
    tertiaryContainer = OfferGoldContainer,
    onTertiaryContainer = OfferGold,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = MidnightNavy,
    onSurface = PureWhite,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = CoolSlate,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = HighlightSurface,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder.copy(alpha = 0.6f),
    error = DangerRed,
    onError = PureWhite,
    errorContainer = DangerContainer,
    onErrorContainer = DangerRed
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NewPrakashMobileTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NewPrakashColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
