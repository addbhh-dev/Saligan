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

enum class TextSizePreference(val label: String, val scaleFactor: Float) {
    SMALL("Small", 0.88f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra large", 1.30f),
    SYSTEM("Match system", 1.0f)
}

val LocalTextSizePreference = staticCompositionLocalOf { TextSizePreference.MEDIUM }

private val SaliganDarkColorScheme = darkColorScheme(
    primary = PastelBluePrimary,
    onPrimary = OnPastelBluePrimary,
    primaryContainer = DarkNavyCard,
    onPrimaryContainer = LightSkyHighlight,
    secondary = LightSkyHighlight,
    onSecondary = OnPastelBluePrimary,
    secondaryContainer = RaisedNavySurface,
    onSecondaryContainer = SoftWhiteText,
    tertiary = PastelBluePrimary,
    onTertiary = OnPastelBluePrimary,
    tertiaryContainer = DarkNavyCard,
    onTertiaryContainer = LightSkyHighlight,
    background = MidnightBackground,
    onBackground = SoftWhiteText,
    surface = MidnightBackground,
    onSurface = SoftWhiteText,
    surfaceVariant = DarkNavyCard,
    onSurfaceVariant = MutedBlueGray,
    surfaceContainerLowest = MidnightBackground,
    surfaceContainerLow = MidnightBackground,
    surfaceContainer = DarkNavyCard,
    surfaceContainerHigh = RaisedNavySurface,
    outline = OutlineDarkNavy,
    outlineVariant = OutlineVariantNavy,
    error = SoftCoralWeak,
    onError = OnPastelBluePrimary,
    errorContainer = SoftCoralContainer,
    onErrorContainer = SoftCoralOnContainer
)

private val SaliganLightColorScheme = lightColorScheme(
    primary = PastelBluePrimary,
    onPrimary = OnPastelBluePrimary,
    primaryContainer = Color(0xFFE3EDFF),
    onPrimaryContainer = Color(0xFF0F2B5C),
    secondary = Color(0xFF3B73C4),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAEFFB),
    onSecondaryContainer = Color(0xFF15346A),
    tertiary = PastelBluePrimary,
    onTertiary = OnPastelBluePrimary,
    tertiaryContainer = Color(0xFFE3EDFF),
    onTertiaryContainer = Color(0xFF0F2B5C),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF7F9FC),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE6EDF5),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F4FA),
    surfaceContainer = Color(0xFFE3EDF5),
    surfaceContainerHigh = Color(0xFFD7E3F2),
    outline = Color(0xFF8FA3C7),
    outlineVariant = Color(0xFFD1DCED),
    error = SoftCoralWeak,
    onError = Color.White,
    errorContainer = Color(0xFFFCE8E6),
    onErrorContainer = Color(0xFF7A140F)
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
