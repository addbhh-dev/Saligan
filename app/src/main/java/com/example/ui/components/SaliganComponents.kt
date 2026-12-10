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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.SaliganContentCatalog
import com.example.domain.model.BleptComponent
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.CorrectGreenContainerDark
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.CorrectGreenOnContainer
import com.example.ui.theme.CorrectGreenOnContainerDark
import com.example.ui.theme.GenEdCyan
import com.example.ui.theme.GenEdCyanOnSolid
import com.example.ui.theme.GenEdCyanTextDark
import com.example.ui.theme.GenEdCyanTextLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalIsSaliganDark
import com.example.ui.theme.ProfEdViolet
import com.example.ui.theme.ProfEdVioletOnSolid
import com.example.ui.theme.ProfEdVioletTextDark
import com.example.ui.theme.ProfEdVioletTextLight
import com.example.ui.theme.SaliganGradientBottom
import com.example.ui.theme.SaliganGradientMid
import com.example.ui.theme.SaliganGradientTop
import com.example.ui.theme.SpecAmber
import com.example.ui.theme.SpecAmberOnSolid
import com.example.ui.theme.SpecAmberTextDark
import com.example.ui.theme.SpecAmberTextLight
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
    if (LocalIsSaliganDark.current) {
        this.background(
            Brush.verticalGradient(
                colors = listOf(
                    SaliganGradientTop,
                    SaliganGradientMid,
                    SaliganGradientBottom
                )
            )
        )
    } else {
        this.background(MaterialTheme.colorScheme.background)
    }
}

@Composable
fun componentAccentPalette(component: BleptComponent): ComponentColorPalette {
    val isDark = LocalIsSaliganDark.current
    return when (component) {
        BleptComponent.GENERAL_EDUCATION -> ComponentColorPalette(
            accent = GenEdCyan,
            border = GenEdCyan.copy(alpha = if (isDark) 0.55f else 0.70f),
            icon = if (isDark) GenEdCyan else GenEdCyanTextLight,
            progress = GenEdCyan,
            track = GenEdCyan.copy(alpha = if (isDark) 0.20f else 0.16f),
            chipContainer = GenEdCyan.copy(alpha = if (isDark) 0.16f else 0.13f),
            chipText = if (isDark) GenEdCyanTextDark else GenEdCyanTextLight,
            solidBadgeContainer = GenEdCyan,
            solidBadgeText = GenEdCyanOnSolid
        )
        BleptComponent.PROFESSIONAL_EDUCATION -> ComponentColorPalette(
            accent = ProfEdViolet,
            border = ProfEdViolet.copy(alpha = if (isDark) 0.62f else 0.65f),
            icon = if (isDark) ProfEdViolet else ProfEdVioletTextLight,
            progress = ProfEdViolet,
            track = ProfEdViolet.copy(alpha = if (isDark) 0.22f else 0.16f),
            chipContainer = ProfEdViolet.copy(alpha = if (isDark) 0.22f else 0.12f),
            chipText = if (isDark) ProfEdVioletTextDark else ProfEdVioletTextLight,
            solidBadgeContainer = ProfEdViolet,
            solidBadgeText = ProfEdVioletOnSolid
        )
        BleptComponent.SOCIAL_STUDIES -> ComponentColorPalette(
            accent = SpecAmber,
            border = SpecAmber.copy(alpha = if (isDark) 0.58f else 0.70f),
            icon = if (isDark) SpecAmber else SpecAmberTextLight,
            progress = SpecAmber,
            track = SpecAmber.copy(alpha = if (isDark) 0.22f else 0.16f),
            chipContainer = SpecAmber.copy(alpha = if (isDark) 0.18f else 0.14f),
            chipText = if (isDark) SpecAmberTextDark else SpecAmberTextLight,
            solidBadgeContainer = SpecAmber,
            solidBadgeText = SpecAmberOnSolid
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
fun correctGreenColor(): Color = if (LocalIsSaliganDark.current) CorrectGreenDark else CorrectGreen

@Composable
fun correctGreenContainerColor(): Color = if (LocalIsSaliganDark.current) CorrectGreenContainerDark else CorrectGreenContainer

@Composable
fun correctGreenOnContainerColor(): Color = if (LocalIsSaliganDark.current) CorrectGreenOnContainerDark else CorrectGreenOnContainer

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
