package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BurnishedGoldDark
import com.example.ui.theme.CoolSlateGrayDark
import com.example.ui.theme.DarkInkOnGold
import com.example.ui.theme.DeepMarineDark
import com.example.ui.theme.DeepMarineHoverDark
import com.example.ui.theme.LocalIsSaliganDark
import com.example.ui.theme.MidnightElevatedDark
import com.example.ui.theme.MidnightSlateDark
import com.example.ui.theme.MutedSteelBorderDark
import com.example.ui.theme.MutedSteelNavyDark
import com.example.ui.theme.NavyGradientBottomDark
import com.example.ui.theme.NavyGradientDeepDark
import com.example.ui.theme.NavyGradientMidDark
import com.example.ui.theme.NavyGradientTopDark
import com.example.ui.theme.ObsidianBackgroundDark
import com.example.ui.theme.SemanticRedContainerDark
import com.example.ui.theme.SemanticRedDark
import com.example.ui.theme.SemanticRedOnContainerDark
import com.example.ui.theme.SemanticRedOnDark
import com.example.ui.theme.WarmAlabasterDark

val StarryNightColorScheme = darkColorScheme(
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

val StarryCardSurface = MidnightSlateDark.copy(alpha = 0.94f)
val StarryCardElevatedSurface = MidnightElevatedDark.copy(alpha = 0.96f)
val StarryCardBorder = MutedSteelBorderDark
val StarryGoldAccent = BurnishedGoldDark

private val StarryPrimaryButtonContainer = BurnishedGoldDark
private val StarryPrimaryButtonContent = DarkInkOnGold
private val StarryPrimaryButtonBorder = BurnishedGoldDark.copy(alpha = 0.72f)

private val StarryTonalButtonContainer = DeepMarineDark
private val StarryTonalButtonContent = WarmAlabasterDark
private val StarryTonalButtonBorder = MutedSteelBorderDark

private val StarryOutlinedButtonContainer = MidnightSlateDark.copy(alpha = 0.92f)
private val StarryOutlinedButtonContent = WarmAlabasterDark
private val StarryOutlinedButtonBorder = MutedSteelBorderDark

private val StarryToggleSelectedContainer = DeepMarineHoverDark
private val StarryToggleSelectedContent = WarmAlabasterDark
private val StarryToggleUnselectedContainer = MidnightSlateDark.copy(alpha = 0.92f)
private val StarryToggleUnselectedContent = CoolSlateGrayDark

val LocalIsStarryNight = staticCompositionLocalOf { false }

@Composable
fun starryPrimaryButtonColors(): ButtonColors {
    return if (LocalIsStarryNight.current) {
        ButtonDefaults.buttonColors(
            containerColor = StarryPrimaryButtonContainer,
            contentColor = StarryPrimaryButtonContent,
            disabledContainerColor = DeepMarineDark,
            disabledContentColor = CoolSlateGrayDark
        )
    } else {
        ButtonDefaults.buttonColors()
    }
}

@Composable
fun starryPrimaryButtonBorder(): BorderStroke? {
    return if (LocalIsStarryNight.current) {
        BorderStroke(1.dp, StarryPrimaryButtonBorder)
    } else {
        null
    }
}

@Composable
fun starryTonalButtonColors(): ButtonColors {
    return if (LocalIsStarryNight.current) {
        ButtonDefaults.filledTonalButtonColors(
            containerColor = StarryTonalButtonContainer,
            contentColor = StarryTonalButtonContent,
            disabledContainerColor = MidnightSlateDark,
            disabledContentColor = CoolSlateGrayDark.copy(alpha = 0.65f)
        )
    } else {
        ButtonDefaults.filledTonalButtonColors()
    }
}

@Composable
fun starryTonalButtonBorder(): BorderStroke? {
    return if (LocalIsStarryNight.current) {
        BorderStroke(1.dp, StarryTonalButtonBorder)
    } else {
        null
    }
}

@Composable
fun starryOutlinedButtonColors(): ButtonColors {
    return if (LocalIsStarryNight.current) {
        ButtonDefaults.outlinedButtonColors(
            containerColor = StarryOutlinedButtonContainer,
            contentColor = StarryOutlinedButtonContent
        )
    } else {
        ButtonDefaults.outlinedButtonColors()
    }
}

@Composable
fun starryOutlinedButtonBorder(): BorderStroke {
    return if (LocalIsStarryNight.current) {
        BorderStroke(1.dp, StarryOutlinedButtonBorder)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun starryDangerOutlinedButtonColors(): ButtonColors {
    return if (LocalIsStarryNight.current) {
        ButtonDefaults.outlinedButtonColors(
            containerColor = SemanticRedContainerDark.copy(alpha = 0.65f),
            contentColor = MaterialTheme.colorScheme.error
        )
    } else {
        ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun starryDangerOutlinedButtonBorder(): BorderStroke {
    return if (LocalIsStarryNight.current) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun starryToggleButtonColors(selected: Boolean): ButtonColors {
    return if (LocalIsStarryNight.current) {
        if (selected) {
            ButtonDefaults.buttonColors(
                containerColor = StarryToggleSelectedContainer,
                contentColor = StarryToggleSelectedContent
            )
        } else {
            ButtonDefaults.filledTonalButtonColors(
                containerColor = StarryToggleUnselectedContainer,
                contentColor = StarryToggleUnselectedContent
            )
        }
    } else {
        if (selected) {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun starryToggleButtonBorder(selected: Boolean): BorderStroke? {
    return if (LocalIsStarryNight.current) {
        if (selected) {
            BorderStroke(1.dp, MutedSteelNavyDark)
        } else {
            BorderStroke(1.dp, StarryCardBorder)
        }
    } else {
        null
    }
}

@Composable
fun starryFilterChipColors(): SelectableChipColors {
    return if (LocalIsStarryNight.current) {
        FilterChipDefaults.filterChipColors(
            containerColor = StarryOutlinedButtonContainer,
            labelColor = CoolSlateGrayDark,
            iconColor = MutedSteelNavyDark,
            selectedContainerColor = DeepMarineHoverDark,
            selectedLabelColor = WarmAlabasterDark,
            selectedLeadingIconColor = MutedSteelNavyDark
        )
    } else {
        FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun starryFilterChipBorder(selected: Boolean): BorderStroke {
    return if (LocalIsStarryNight.current) {
        FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = StarryCardBorder,
            selectedBorderColor = MutedSteelNavyDark,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp
        )
    } else {
        FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected
        )
    }
}

private data class StarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val twinkleGroup: Int,
    val warmGold: Boolean = false,
    val sparkle: Boolean = false
)

private val starryField = listOf(
    StarSpec(0.07f, 0.04f, 1.3f, 0.75f, 0),
    StarSpec(0.14f, 0.08f, 2.0f, 0.90f, 1, warmGold = true, sparkle = true),
    StarSpec(0.22f, 0.03f, 1.0f, 0.55f, 2),
    StarSpec(0.31f, 0.11f, 1.4f, 0.70f, 0),
    StarSpec(0.39f, 0.05f, 1.1f, 0.60f, 1),
    StarSpec(0.47f, 0.09f, 1.7f, 0.82f, 2),
    StarSpec(0.56f, 0.04f, 1.2f, 0.65f, 0),
    StarSpec(0.64f, 0.13f, 1.5f, 0.78f, 1),
    StarSpec(0.71f, 0.06f, 2.2f, 0.92f, 2, sparkle = true),
    StarSpec(0.79f, 0.10f, 1.3f, 0.72f, 0),
    StarSpec(0.86f, 0.04f, 1.8f, 0.86f, 1, warmGold = true),
    StarSpec(0.93f, 0.08f, 1.2f, 0.68f, 2),
    StarSpec(0.05f, 0.16f, 1.1f, 0.55f, 2),
    StarSpec(0.18f, 0.19f, 1.4f, 0.72f, 0),
    StarSpec(0.28f, 0.22f, 0.9f, 0.45f, 1),
    StarSpec(0.42f, 0.17f, 1.6f, 0.78f, 2, warmGold = true),
    StarSpec(0.53f, 0.21f, 1.1f, 0.52f, 0),
    StarSpec(0.66f, 0.20f, 1.3f, 0.66f, 1),
    StarSpec(0.76f, 0.16f, 1.9f, 0.88f, 0, sparkle = true),
    StarSpec(0.88f, 0.18f, 1.5f, 0.74f, 2),
    StarSpec(0.95f, 0.23f, 1.0f, 0.50f, 1),
    StarSpec(0.10f, 0.29f, 1.7f, 0.82f, 1, sparkle = true),
    StarSpec(0.24f, 0.33f, 1.1f, 0.58f, 2),
    StarSpec(0.35f, 0.28f, 1.3f, 0.64f, 0),
    StarSpec(0.49f, 0.32f, 1.0f, 0.48f, 1),
    StarSpec(0.61f, 0.27f, 1.5f, 0.70f, 2, warmGold = true),
    StarSpec(0.73f, 0.34f, 1.2f, 0.60f, 0),
    StarSpec(0.84f, 0.30f, 1.4f, 0.68f, 1),
    StarSpec(0.92f, 0.36f, 1.1f, 0.52f, 2),
    StarSpec(0.06f, 0.43f, 1.2f, 0.55f, 0),
    StarSpec(0.17f, 0.48f, 1.5f, 0.72f, 2),
    StarSpec(0.29f, 0.44f, 1.0f, 0.45f, 1),
    StarSpec(0.44f, 0.41f, 1.4f, 0.65f, 0),
    StarSpec(0.58f, 0.46f, 1.1f, 0.50f, 2),
    StarSpec(0.69f, 0.42f, 1.8f, 0.82f, 1, warmGold = true, sparkle = true),
    StarSpec(0.81f, 0.47f, 1.2f, 0.56f, 0),
    StarSpec(0.94f, 0.49f, 1.4f, 0.66f, 2),
    StarSpec(0.09f, 0.58f, 1.3f, 0.62f, 1),
    StarSpec(0.21f, 0.62f, 1.0f, 0.46f, 0),
    StarSpec(0.36f, 0.56f, 1.6f, 0.74f, 2),
    StarSpec(0.51f, 0.61f, 1.2f, 0.54f, 1),
    StarSpec(0.64f, 0.57f, 1.0f, 0.44f, 0),
    StarSpec(0.77f, 0.63f, 1.5f, 0.68f, 2, warmGold = true),
    StarSpec(0.89f, 0.59f, 1.1f, 0.50f, 1),
    StarSpec(0.04f, 0.73f, 1.4f, 0.62f, 2),
    StarSpec(0.16f, 0.78f, 1.1f, 0.48f, 0),
    StarSpec(0.31f, 0.72f, 1.8f, 0.78f, 1, sparkle = true),
    StarSpec(0.46f, 0.76f, 1.0f, 0.45f, 2),
    StarSpec(0.60f, 0.71f, 1.3f, 0.58f, 0),
    StarSpec(0.74f, 0.79f, 1.2f, 0.52f, 1),
    StarSpec(0.87f, 0.74f, 1.5f, 0.68f, 2, warmGold = true),
    StarSpec(0.96f, 0.80f, 1.0f, 0.45f, 0),
    StarSpec(0.08f, 0.88f, 1.2f, 0.54f, 1),
    StarSpec(0.23f, 0.92f, 1.5f, 0.66f, 2),
    StarSpec(0.38f, 0.87f, 1.1f, 0.48f, 0),
    StarSpec(0.55f, 0.93f, 1.4f, 0.60f, 1),
    StarSpec(0.72f, 0.89f, 1.7f, 0.74f, 0, warmGold = true),
    StarSpec(0.85f, 0.94f, 1.1f, 0.50f, 2),
    StarSpec(0.93f, 0.90f, 1.3f, 0.58f, 1)
)

private val constellationLinks = listOf(
    1 to 3,
    3 to 5,
    5 to 8,
    8 to 10,
    8 to 18,
    18 to 19
)

@Composable
fun StarryNightSkyBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "starry_sky_twinkle")
    val twinkle0 by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle_0"
    )
    val twinkle1 by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle_1"
    )
    val twinkle2 by transition.animateFloat(
        initialValue = 0.62f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle_2"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    NavyGradientTopDark,
                    NavyGradientMidDark,
                    NavyGradientDeepDark,
                    NavyGradientBottomDark
                )
            )
        )

        // Top-right subtle muted steel-navy ambient glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    MutedSteelNavyDark.copy(alpha = 0.14f),
                    DeepMarineDark.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.maxDimension * 0.52f
            ),
            radius = size.maxDimension * 0.52f,
            center = Offset(size.width * 0.85f, size.height * 0.12f)
        )

        // Bottom-left deep ambient accent
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    MutedSteelNavyDark.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.15f, size.height * 0.78f),
                radius = size.maxDimension * 0.48f
            ),
            radius = size.maxDimension * 0.48f,
            center = Offset(size.width * 0.15f, size.height * 0.78f)
        )

        // Subtle constellation lines
        val lineColor = MutedSteelNavyDark.copy(alpha = 0.14f)
        val lineStroke = 1.dp.toPx()
        constellationLinks.forEach { (startIdx, endIdx) ->
            val a = starryField[startIdx]
            val b = starryField[endIdx]
            drawLine(
                color = lineColor,
                start = Offset(size.width * a.xFraction, size.height * a.yFraction),
                end = Offset(size.width * b.xFraction, size.height * b.yFraction),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
        }

        // Stars
        starryField.forEach { star ->
            val twinkleFactor = when (star.twinkleGroup) {
                0 -> twinkle0
                1 -> twinkle1
                else -> twinkle2
            }
            val alpha = (star.baseAlpha * twinkleFactor * 0.62f).coerceIn(0.10f, 0.58f)
            val center = Offset(size.width * star.xFraction, size.height * star.yFraction)
            val radiusPx = star.radiusDp.dp.toPx()
            val tint = if (star.warmGold) BurnishedGoldDark else WarmAlabasterDark

            if (star.sparkle) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tint.copy(alpha = alpha * 0.42f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radiusPx * 5.5f
                    ),
                    radius = radiusPx * 5.5f,
                    center = center
                )
                val flareLength = radiusPx * 3.4f
                val flareStroke = (radiusPx * 0.55f).coerceAtLeast(1f)
                drawLine(
                    color = tint.copy(alpha = alpha * 0.85f),
                    start = Offset(center.x - flareLength, center.y),
                    end = Offset(center.x + flareLength, center.y),
                    strokeWidth = flareStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint.copy(alpha = alpha * 0.85f),
                    start = Offset(center.x, center.y - flareLength),
                    end = Offset(center.x, center.y + flareLength),
                    strokeWidth = flareStroke,
                    cap = StrokeCap.Round
                )
            }

            drawCircle(
                color = tint.copy(alpha = alpha),
                radius = radiusPx,
                center = center
            )
        }
    }
}

@Composable
fun StarryNightTabContainer(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier) {
            content()
        }
        return
    }

    CompositionLocalProvider(
        LocalIsSaliganDark provides true,
        LocalIsStarryNight provides true
    ) {
        MaterialTheme(
            colorScheme = StarryNightColorScheme,
            typography = MaterialTheme.typography,
            shapes = MaterialTheme.shapes
        ) {
            Box(modifier = modifier) {
                StarryNightSkyBackground(modifier = Modifier.fillMaxSize())
                content()
            }
        }
    }
}
