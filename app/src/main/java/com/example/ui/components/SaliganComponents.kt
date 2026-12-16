package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.domain.model.BleptComponent
import com.example.ui.theme.CoolSlateGrayDark
import com.example.ui.theme.DarkInkOnGold
import com.example.ui.theme.DeepMarineDark
import com.example.ui.theme.GenEdMutedGoldDark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalIsSaliganDark
import com.example.ui.theme.MutedSteelBorderDark
import com.example.ui.theme.MutedSteelNavyDark
import com.example.ui.theme.NavyAccentLight
import com.example.ui.theme.NavyGradientBottomDark
import com.example.ui.theme.NavyGradientDeepDark
import com.example.ui.theme.NavyGradientMidDark
import com.example.ui.theme.NavyGradientTopDark
import com.example.ui.theme.OffWhiteBackgroundLight
import com.example.ui.theme.ProfEdMutedIrisDark
import com.example.ui.theme.SemanticAmberContainerDark
import com.example.ui.theme.SemanticAmberContainerLight
import com.example.ui.theme.SemanticAmberDark
import com.example.ui.theme.SemanticAmberLight
import com.example.ui.theme.SemanticAmberOnContainerDark
import com.example.ui.theme.SemanticAmberOnContainerLight
import com.example.ui.theme.SemanticGreenContainerDark
import com.example.ui.theme.SemanticGreenContainerLight
import com.example.ui.theme.SemanticGreenDark
import com.example.ui.theme.SemanticGreenLight
import com.example.ui.theme.SemanticGreenOnContainerDark
import com.example.ui.theme.SemanticGreenOnContainerLight
import com.example.ui.theme.SpecDeepSteelBlueDark
import com.example.ui.theme.SurfaceLowLight
import com.example.ui.theme.TranslucentDrillBorderDark
import com.example.ui.theme.TranslucentDrillContainerDark
import com.example.ui.theme.TranslucentDrillSubtleDark
import com.example.ui.theme.WarmAlabasterDark
import java.util.Locale

data class ComponentColorPalette(
    val accent: Color,
    val border: Color,
    val icon: Color,
    val progress: Color,
    val track: Color,
    val chipContainer: Color,
    val chipText: Color,
    val solidBadgeContainer: Color,
    val solidBadgeText: Color
)

fun Modifier.saliganBaseBackground(): Modifier = composed {
    val isDark = LocalIsSaliganDark.current
    if (isDark) {
        this.drawBehind {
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
            // Soft upper-right sapphire glow for depth while keeping text areas calm
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MutedSteelNavyDark.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.10f),
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(size.width * 0.88f, size.height * 0.10f)
            )
            // Soft lower-left deep marine glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A3666).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.84f),
                    radius = size.maxDimension * 0.50f
                ),
                radius = size.maxDimension * 0.50f,
                center = Offset(size.width * 0.12f, size.height * 0.84f)
            )
        }
    } else {
        this.background(
            Brush.verticalGradient(
                colors = listOf(
                    OffWhiteBackgroundLight,
                    SurfaceLowLight
                )
            )
        )
    }
}

@Composable
fun saliganTranslucentDrillButtonColors(
    isSecondary: Boolean = false
): ButtonColors {
    val isDark = LocalIsSaliganDark.current
    return if (isDark) {
        ButtonDefaults.buttonColors(
            containerColor = if (isSecondary) TranslucentDrillSubtleDark else TranslucentDrillContainerDark,
            contentColor = WarmAlabasterDark,
            disabledContainerColor = Color(0x22101A2E),
            disabledContentColor = CoolSlateGrayDark.copy(alpha = 0.55f)
        )
    } else {
        ButtonDefaults.buttonColors(
            containerColor = NavyAccentLight.copy(alpha = if (isSecondary) 0.08f else 0.14f),
            contentColor = NavyAccentLight,
            disabledContainerColor = NavyAccentLight.copy(alpha = 0.05f),
            disabledContentColor = NavyAccentLight.copy(alpha = 0.42f)
        )
    }
}

@Composable
fun saliganTranslucentDrillButtonBorder(
    enabled: Boolean = true,
    isSecondary: Boolean = false
): BorderStroke {
    val isDark = LocalIsSaliganDark.current
    val borderColor = if (isDark) {
        when {
            !enabled -> MutedSteelBorderDark.copy(alpha = 0.5f)
            isSecondary -> MutedSteelNavyDark.copy(alpha = 0.58f)
            else -> TranslucentDrillBorderDark
        }
    } else {
        when {
            !enabled -> NavyAccentLight.copy(alpha = 0.18f)
            isSecondary -> NavyAccentLight.copy(alpha = 0.32f)
            else -> NavyAccentLight.copy(alpha = 0.52f)
        }
    }
    return BorderStroke(1.dp, borderColor)
}

@Composable
fun componentAccentPalette(component: BleptComponent): ComponentColorPalette {
    val isDark = LocalIsSaliganDark.current
    return when (component) {
        BleptComponent.GENERAL_EDUCATION -> ComponentColorPalette(
            accent = if (isDark) GenEdMutedGoldDark else Color(0xFFD97706),
            border = if (isDark) GenEdMutedGoldDark.copy(alpha = 0.34f) else Color(0xFFD97706).copy(alpha = 0.35f),
            icon = if (isDark) GenEdMutedGoldDark else Color(0xFFD97706),
            progress = if (isDark) GenEdMutedGoldDark else Color(0xFFD97706),
            track = if (isDark) DeepMarineDark else Color(0xFFFFFAEB),
            chipContainer = if (isDark) GenEdMutedGoldDark.copy(alpha = 0.14f) else Color(0xFFFFFAEB),
            chipText = if (isDark) Color(0xFFDCC08A) else Color(0xFF92400E),
            solidBadgeContainer = if (isDark) GenEdMutedGoldDark else Color(0xFFD97706),
            solidBadgeText = if (isDark) DarkInkOnGold else Color(0xFFFFFFFF)
        )
        BleptComponent.PROFESSIONAL_EDUCATION -> ComponentColorPalette(
            accent = if (isDark) ProfEdMutedIrisDark else Color(0xFF7C3AED),
            border = if (isDark) ProfEdMutedIrisDark.copy(alpha = 0.34f) else Color(0xFF7C3AED).copy(alpha = 0.35f),
            icon = if (isDark) ProfEdMutedIrisDark else Color(0xFF7C3AED),
            progress = if (isDark) ProfEdMutedIrisDark else Color(0xFF7C3AED),
            track = if (isDark) DeepMarineDark else Color(0xFFF5F3FF),
            chipContainer = if (isDark) ProfEdMutedIrisDark.copy(alpha = 0.14f) else Color(0xFFF5F3FF),
            chipText = if (isDark) Color(0xFFCBC1E2) else Color(0xFF5B21B6),
            solidBadgeContainer = if (isDark) ProfEdMutedIrisDark else Color(0xFF7C3AED),
            solidBadgeText = if (isDark) WarmAlabasterDark else Color(0xFFFFFFFF)
        )
        BleptComponent.SOCIAL_STUDIES -> ComponentColorPalette(
            accent = if (isDark) MutedSteelNavyDark else Color(0xFF0284C7),
            border = if (isDark) SpecDeepSteelBlueDark.copy(alpha = 0.45f) else Color(0xFF0284C7).copy(alpha = 0.35f),
            icon = if (isDark) MutedSteelNavyDark else Color(0xFF0284C7),
            progress = if (isDark) MutedSteelNavyDark else Color(0xFF0284C7),
            track = if (isDark) DeepMarineDark else Color(0xFFF0F9FF),
            chipContainer = if (isDark) SpecDeepSteelBlueDark.copy(alpha = 0.15f) else Color(0xFFF0F9FF),
            chipText = if (isDark) Color(0xFFBACBE2) else Color(0xFF0369A1),
            solidBadgeContainer = if (isDark) SpecDeepSteelBlueDark else Color(0xFF0284C7),
            solidBadgeText = if (isDark) WarmAlabasterDark else Color(0xFFFFFFFF)
        )
    }
}

@Composable
fun domainAccentPalette(domainId: String): ComponentColorPalette {
    val component = SaliganContentCatalog.findDomain(domainId)?.component
        ?: BleptComponent.SOCIAL_STUDIES
    return componentAccentPalette(component)
}

fun componentHeaderIcon(component: BleptComponent): ImageVector {
    return when (component) {
        BleptComponent.GENERAL_EDUCATION -> Icons.Filled.MenuBook
        BleptComponent.PROFESSIONAL_EDUCATION -> Icons.Filled.Psychology
        BleptComponent.SOCIAL_STUDIES -> Icons.Filled.Public
    }
}

@Composable
fun DomainAccentColor(domainId: String): Color {
    return domainAccentPalette(domainId).accent
}

@Composable
fun correctGreenColor(): Color =
    if (LocalIsSaliganDark.current) SemanticGreenDark else SemanticGreenLight

@Composable
fun correctGreenContainerColor(): Color =
    if (LocalIsSaliganDark.current) SemanticGreenContainerDark else SemanticGreenContainerLight

@Composable
fun correctGreenOnContainerColor(): Color =
    if (LocalIsSaliganDark.current) SemanticGreenOnContainerDark else SemanticGreenOnContainerLight

@Composable
fun warningAmberColor(): Color =
    if (LocalIsSaliganDark.current) SemanticAmberDark else SemanticAmberLight

@Composable
fun warningAmberContainerColor(): Color =
    if (LocalIsSaliganDark.current) SemanticAmberContainerDark else SemanticAmberContainerLight

@Composable
fun warningAmberOnContainerColor(): Color =
    if (LocalIsSaliganDark.current) SemanticAmberOnContainerDark else SemanticAmberOnContainerLight

@Composable
fun SaliganPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color? = null,
    monospace: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = if (monospace) JetBrainsMonoFamily else MaterialTheme.typography.labelMedium.fontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
        }
    }
}

fun formatDurationTimer(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun formatRelativeDate(timestampMillis: Long): String {
    val diff = System.currentTimeMillis() - timestampMillis
    val mins = diff / 60_000
    val hours = diff / 3_600_000
    val days = diff / 86_400_000
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> "${days / 7}w ago"
    }
}

fun formatTimeOfDay(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%d:%02d %s", displayHour, minute, amPm)
}
