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
import com.example.ui.theme.LocalIsSaliganDark
import com.example.ui.theme.PastelCyanGenEd
import com.example.ui.theme.PastelLavenderProfEd
import com.example.ui.theme.PastelMintCorrect
import com.example.ui.theme.PastelPerivinkleSpec
import com.example.ui.theme.SaliganGradientBottom
import com.example.ui.theme.SaliganGradientMid
import com.example.ui.theme.SaliganGradientTop
import com.example.ui.theme.SoftCoralWeak
import com.example.ui.theme.JetBrainsMonoFamily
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
            accent = PastelCyanGenEd,
            border = PastelCyanGenEd.copy(alpha = if (isDark) 0.55f else 0.70f),
            icon = PastelCyanGenEd,
            progress = PastelCyanGenEd,
            track = PastelCyanGenEd.copy(alpha = if (isDark) 0.20f else 0.16f),
            chipContainer = PastelCyanGenEd.copy(alpha = if (isDark) 0.16f else 0.13f),
            chipText = PastelCyanGenEd,
            solidBadgeContainer = PastelCyanGenEd,
            solidBadgeText = Color(0xFF042F38)
        )
        BleptComponent.PROFESSIONAL_EDUCATION -> ComponentColorPalette(
            accent = PastelLavenderProfEd,
            border = PastelLavenderProfEd.copy(alpha = if (isDark) 0.62f else 0.65f),
            icon = PastelLavenderProfEd,
            progress = PastelLavenderProfEd,
            track = PastelLavenderProfEd.copy(alpha = if (isDark) 0.22f else 0.16f),
            chipContainer = PastelLavenderProfEd.copy(alpha = if (isDark) 0.22f else 0.12f),
            chipText = PastelLavenderProfEd,
            solidBadgeContainer = PastelLavenderProfEd,
            solidBadgeText = Color(0xFF231442)
        )
        BleptComponent.SOCIAL_STUDIES -> ComponentColorPalette(
            accent = PastelPerivinkleSpec,
            border = PastelPerivinkleSpec.copy(alpha = if (isDark) 0.58f else 0.70f),
            icon = PastelPerivinkleSpec,
            progress = PastelPerivinkleSpec,
            track = PastelPerivinkleSpec.copy(alpha = if (isDark) 0.22f else 0.16f),
            chipContainer = PastelPerivinkleSpec.copy(alpha = if (isDark) 0.18f else 0.14f),
            chipText = PastelPerivinkleSpec,
            solidBadgeContainer = PastelPerivinkleSpec,
            solidBadgeText = Color(0xFF0F1733)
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
fun correctGreenColor(): Color = PastelMintCorrect

@Composable
fun correctGreenContainerColor(): Color = Color(0xFF14402D)

@Composable
fun correctGreenOnContainerColor(): Color = Color(0xFFD2F7E4)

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
