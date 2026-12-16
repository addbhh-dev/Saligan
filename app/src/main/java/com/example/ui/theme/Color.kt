package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Saligan Centralized Color Tokens — Dark Navy-Black Reading-Optimized System & Light Mode
// Restraint over brightness: subdued antique gold CTA, muted steel-navy links,
// Warm Alabaster reading ink (#E8ECF4) — never pure white (#FFFFFF) on dark surfaces.

// Dark Mode Core Palette (Deep Navy Blue Gradient + Reading-Optimized Midnight Slate)
val NavyGradientTopDark = Color(0xFF03060E)         // Deepest abyssal navy (top)
val NavyGradientMidDark = Color(0xFF070E1D)         // Rich dark midnight navy (upper-mid)
val NavyGradientDeepDark = Color(0xFF0A1428)        // Luminous deep sapphire navy (lower-mid)
val NavyGradientBottomDark = Color(0xFF040812)      // Anchored abyssal navy (bottom)

val ObsidianBackgroundDark = Color(0xFF070E1D)      // Fallback solid deep navy
val MidnightSlateDark = Color(0xE810192D)           // Cards & Containers (91% translucent navy slate)
val MidnightElevatedDark = Color(0xEE142038)        // Subtle nested card layer
val DeepMarineDark = Color(0xE2182640)              // Pills, Buttons & Interactive Surfaces
val DeepMarineHoverDark = Color(0xEC1F3152)         // Raised interactive container
val MutedSteelBorderDark = Color(0xFF283A5C)        // Borders & Dividers (1dp)

val TranslucentDrillContainerDark = Color(0x5A1C3563)  // Translucent navy-glass drill CTA fill
val TranslucentDrillBorderDark = Color(0xA65A7FB5)     // Crisp steel-blue hairline border
val TranslucentDrillSubtleDark = Color(0x38172B4F)     // Softer translucent fill for Weak/Saved drills

val BurnishedGoldDark = Color(0xFFC49742)           // Primary CTA / Accent (subdued antique gold)
val DarkInkOnGold = Color(0xFF14110A)               // Primary CTA ink on Burnished Gold
val MutedSteelNavyDark = Color(0xFF5377AB)          // Secondary Interactive / Links (calm dark blue)

val WarmAlabasterDark = Color(0xFFE8ECF4)           // Primary Reading Text (~14:1 on #10192D)
val CoolSlateGrayDark = Color(0xFF9AA8C2)           // Secondary / Captions

// Subject Tag Accents (used with 12-15% subtle tint in SaliganComponents)
val GenEdMutedGoldDark = Color(0xFFB88A3B)          // General Education
val ProfEdMutedIrisDark = Color(0xFF8272AB)         // Professional Education
val SpecDeepSteelBlueDark = Color(0xFF3C5A85)       // Specialization

// Light Mode Palette (Off-White Background + Deep Navy Primary/Accent + Dark Navy Text)
val OffWhiteBackgroundLight = Color(0xFFF6F8FC)
val WhiteSurfaceLight = Color(0xFFFFFFFF)
val SurfaceLowLight = Color(0xFFF0F4FA)
val SurfaceContainerLight = Color(0xFFE6EDF6)
val SurfaceHighLight = Color(0xFFDCE5F2)

val NavyAccentLight = Color(0xFF112D5E)
val OnNavyAccentLight = Color(0xFFFFFFFF)
val NavyContainerLight = Color(0xFFD6E2F5)
val OnNavyContainerLight = Color(0xFF0A1D3D)

val DarkNavyTextLight = Color(0xFF0F172A)
val NeutralGreyLight = Color(0xFF475569)
val OutlineNavyLight = Color(0xFF94A3B8)
val OutlineVariantLight = Color(0xFFD4DFEC)

// Semantic Colors ONLY (Subdued Sage Green, Desaturated Coral Red, Muted Gold Warning)
val SemanticGreenDark = Color(0xFF5EAA83)
val SemanticGreenContainerDark = Color(0xFF12261E)
val SemanticGreenOnContainerDark = Color(0xFFCFE8DA)
val SemanticGreenOnSolidDark = Color(0xFF0B1610)

val SemanticGreenLight = Color(0xFF1B6E43)
val SemanticGreenContainerLight = Color(0xFFE1F5E9)
val SemanticGreenOnContainerLight = Color(0xFF0E472A)

val SemanticRedDark = Color(0xFFD87A74)
val SemanticRedOnDark = Color(0xFF280D0B)
val SemanticRedContainerDark = Color(0xFF2E1618)
val SemanticRedOnContainerDark = Color(0xFFF2D4D1)

val SemanticRedLight = Color(0xFFB3261E)
val SemanticRedOnLight = Color(0xFFFFFFFF)
val SemanticRedContainerLight = Color(0xFFFCE8E6)
val SemanticRedOnContainerLight = Color(0xFF6E140F)

val SemanticAmberDark = Color(0xFFB88A3B)
val SemanticAmberContainerDark = Color(0xFF241D12)
val SemanticAmberOnContainerDark = Color(0xFFE5D2AE)

val SemanticAmberLight = Color(0xFF8A6116)
val SemanticAmberContainerLight = Color(0xFFF7EEDB)
val SemanticAmberOnContainerLight = Color(0xFF5A3D09)
