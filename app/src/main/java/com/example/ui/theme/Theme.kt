package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalIsSaliganDark = staticCompositionLocalOf { true }

enum class ThemePreference(val label: String) {
    DARK("Dark (Navy)"),
    LIGHT("Light (Off-White)"),
    SYSTEM("System Default")
}

enum class TextSizePreference(val label: String, val scaleFactor: Float) {
    SMALL("Small", 0.88f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra large", 1.30f),
    SYSTEM("Match system", 1.0f)
}

val LocalTextSizePreference = staticCompositionLocalOf { TextSizePreference.MEDIUM }

private val SaliganDarkColorScheme = darkColorScheme(
    primary = BurnishedGoldDark,
    onPrimary = DarkInkOnGold,
    primaryContainer = DeepMarineDark,
    onPrimaryContainer = WarmAlabasterDark,
    secondary = MutedSteelNavyDark,
    onSecondary = WarmAlabasterDark,
    secondaryContainer = DeepMarineDark,
    onSecondaryContainer = WarmAlabasterDark,
    tertiary = MutedSteelNavyDark,
    onTertiary = WarmAlabasterDark,
    tertiaryContainer = DeepMarineHoverDark,
    onTertiaryContainer = WarmAlabasterDark,
    background = ObsidianBackgroundDark,
    onBackground = WarmAlabasterDark,
    surface = ObsidianBackgroundDark,
    onSurface = WarmAlabasterDark,
    surfaceVariant = DeepMarineDark,
    onSurfaceVariant = CoolSlateGrayDark,
    surfaceContainerLowest = MidnightSlateDark,
    surfaceContainerLow = MidnightElevatedDark,
    surfaceContainer = DeepMarineDark,
    surfaceContainerHigh = DeepMarineHoverDark,
    outline = MutedSteelBorderDark,
    outlineVariant = MutedSteelBorderDark,
    error = SemanticRedDark,
    onError = SemanticRedOnDark,
    errorContainer = SemanticRedContainerDark,
    onErrorContainer = SemanticRedOnContainerDark
)

private val SaliganLightColorScheme = lightColorScheme(
    primary = NavyAccentLight,
    onPrimary = OnNavyAccentLight,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = OnNavyContainerLight,
    secondary = NavyAccentLight,
    onSecondary = OnNavyAccentLight,
    secondaryContainer = SurfaceContainerLight,
    onSecondaryContainer = DarkNavyTextLight,
    tertiary = NavyAccentLight,
    onTertiary = OnNavyAccentLight,
    tertiaryContainer = NavyContainerLight,
    onTertiaryContainer = OnNavyContainerLight,
    background = OffWhiteBackgroundLight,
    onBackground = DarkNavyTextLight,
    surface = OffWhiteBackgroundLight,
    onSurface = DarkNavyTextLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = NeutralGreyLight,
    surfaceContainerLowest = WhiteSurfaceLight,
    surfaceContainerLow = SurfaceLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceHighLight,
    outline = OutlineNavyLight,
    outlineVariant = OutlineVariantLight,
    error = SemanticRedLight,
    onError = SemanticRedOnLight,
    errorContainer = SemanticRedContainerLight,
    onErrorContainer = SemanticRedOnContainerLight
)

val SaliganShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SaliganTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    textSizePreference: TextSizePreference = TextSizePreference.MEDIUM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (useDarkTheme) SaliganDarkColorScheme else SaliganLightColorScheme
    val selectionColors = TextSelectionColors(
        handleColor = colorScheme.primary,
        backgroundColor = colorScheme.primaryContainer.copy(alpha = 0.6f)
    )

    val scaledTypography = rememberScaledTypography(textSizePreference)

    CompositionLocalProvider(
        LocalTextSelectionColors provides selectionColors,
        LocalIsSaliganDark provides useDarkTheme,
        LocalTextSizePreference provides textSizePreference
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography,
            shapes = SaliganShapes,
            content = content
        )
    }
}
