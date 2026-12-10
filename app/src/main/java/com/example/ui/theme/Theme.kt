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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsSaliganDark = staticCompositionLocalOf { true }

enum class ThemePreference(val label: String) {
    DARK("Dark (Black-to-Blue)"),
    LIGHT("Light"),
    SYSTEM("System Default")
}

private val SaliganDarkColorScheme = darkColorScheme(
    primary = SkyBlueDark,
    onPrimary = OnSkyBlueDark,
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = OnBlueContainerDark,
    secondary = SkyBlueDark,
    onSecondary = OnSkyBlueDark,
    secondaryContainer = BlueContainerDark,
    onSecondaryContainer = OnBlueContainerDark,
    tertiary = SkyBlueDark,
    onTertiary = OnSkyBlueDark,
    tertiaryContainer = BlueContainerDark,
    onTertiaryContainer = OnBlueContainerDark,
    background = MidnightBg,
    onBackground = ParchmentTextDark,
    surface = MidnightBg,
    onSurface = ParchmentTextDark,
    surfaceVariant = SlateVariantDark,
    onSurfaceVariant = SlateMutedTextDark,
    surfaceContainerLowest = SurfaceLowestDark,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainer = SurfaceMidDark,
    surfaceContainerHigh = SurfaceHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = WeakRedDark,
    onError = Color(0xFF410E0B),
    errorContainer = WeakRedContainerDark,
    onErrorContainer = WeakRedOnContainerDark
)

private val SaliganLightColorScheme = lightColorScheme(
    primary = SaliganBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SaliganBlueContainer,
    onPrimaryContainer = SaliganBlueDark,
    secondary = SaliganBlueMid,
    onSecondary = Color.White,
    secondaryContainer = SaliganBlueContainer,
    onSecondaryContainer = SaliganBlueDark,
    tertiary = SaliganBluePrimary,
    onTertiary = Color.White,
    tertiaryContainer = SaliganBlueContainer,
    onTertiaryContainer = SaliganBlueDark,
    background = ParchmentBg,
    onBackground = InkText,
    surface = ParchmentBg,
    onSurface = InkText,
    surfaceVariant = LinenSurfaceVariant,
    onSurfaceVariant = SlateVariantText,
    surfaceContainerLowest = SurfaceLowestLight,
    surfaceContainerLow = SurfaceLowLight,
    surfaceContainer = SurfaceMidLight,
    surfaceContainerHigh = SurfaceHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = WeakRed,
    onError = Color.White,
    errorContainer = WeakRedContainer,
    onErrorContainer = WeakRedOnContainer
)

val SaliganShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SaliganTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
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

    CompositionLocalProvider(
        LocalTextSelectionColors provides selectionColors,
        LocalIsSaliganDark provides useDarkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SaliganTypography,
            shapes = SaliganShapes,
            content = content
        )
    }
}
