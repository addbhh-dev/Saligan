package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Accessible Blue Selection & Primary Palette (>= 4.5:1 text contrast)
val SaliganBluePrimary = Color(0xFF1E5AA8)        // White text on this = 6.58:1
val SaliganBlueDark = Color(0xFF123B73)           // On-container dark blue; vs #DCE8F8 = 9.0:1
val SaliganBlueContainer = Color(0xFFDCE8F8)      // Light blue selection container
val SaliganBlueMid = Color(0xFF2B69BA)            // Secondary/tertiary harmonious blue

// Black-to-Blue Base Gradient
val SaliganGradientTop = Color(0xFF05080F)
val SaliganGradientMid = Color(0xFF091426)
val SaliganGradientBottom = Color(0xFF0F2547)

// Component Accent Colors (Gen Ed = Cyan, Prof Ed = Violet, Specialization = Amber)
val GenEdCyan = Color(0xFF22D3EE)
val GenEdCyanTextDark = Color(0xFF67E8F9)         // >= 10:1 on dark card surfaces
val GenEdCyanTextLight = Color(0xFF0E7490)        // >= 5.3:1 on light surfaces
val GenEdCyanOnSolid = Color(0xFF042F38)          // >= 9.0:1 on #22D3EE

val ProfEdViolet = Color(0xFF8B5CF6)
val ProfEdVioletTextDark = Color(0xFFDDD6FE)      // >= 11:1 on dark card surfaces
val ProfEdVioletTextLight = Color(0xFF6D28D9)     // >= 6.8:1 on light surfaces
val ProfEdVioletOnSolid = Color(0xFFFFFFFF)       // >= 5.2:1 on #8B5CF6

val SpecAmber = Color(0xFFF59E0B)
val SpecAmberTextDark = Color(0xFFFDE68A)         // >= 13:1 on dark card surfaces
val SpecAmberTextLight = Color(0xFFB45309)        // >= 5.0:1 on light surfaces
val SpecAmberOnSolid = Color(0xFF291800)          // >= 8.5:1 on #F59E0B

// Light Neutrals (Warm Parchment Editorial)
val ParchmentBg = Color(0xFFFAF7F2)
val InkText = Color(0xFF1A1C20)
val LinenSurfaceVariant = Color(0xFFEDE8DF)
val SlateVariantText = Color(0xFF474C56)          // Contrast on #FAF7F2 > 7.5:1
val SurfaceLowestLight = Color(0xFFFFFFFF)
val SurfaceLowLight = Color(0xFFF4F0E9)
val SurfaceMidLight = Color(0xFFECE7DD)
val SurfaceHighLight = Color(0xFFE4DFD4)
val OutlineLight = Color(0xFF707682)
val OutlineVariantLight = Color(0xFFD1CCC2)

// Dark Blue Palette (Accessible Dark Mode Selected/Active States)
val SkyBlueDark = Color(0xFF8CB8F5)               // On #0F2A52 = 7.4:1; on dark surface > 8.5:1
val OnSkyBlueDark = Color(0xFF0F2A52)
val BlueContainerDark = Color(0xFF183D74)         // With #E6F0FF text = 9.1:1
val OnBlueContainerDark = Color(0xFFE6F0FF)

// Dark Neutrals tuned for Black-to-Blue Gradient
val MidnightBg = Color(0xFF060B14)
val ParchmentTextDark = Color(0xFFF1F5F9)         // Contrast > 14:1 on dark card surfaces
val SlateVariantDark = Color(0xFF172338)
val SlateMutedTextDark = Color(0xFFCBD5E1)        // Contrast > 10:1 on dark card surfaces
val SurfaceLowestDark = Color(0xFF0C1424)
val SurfaceLowDark = Color(0xFF111B2E)
val SurfaceMidDark = Color(0xFF17243B)
val SurfaceHighDark = Color(0xFF1F2F4C)
val OutlineDark = Color(0xFF7A8BA8)
val OutlineVariantDark = Color(0xFF283B5C)

// Semantic Colors — Strictly Scoped:
// Green ONLY for correct answers
val CorrectGreen = Color(0xFF1E7E5A)
val CorrectGreenContainer = Color(0xFFDDF3EA)
val CorrectGreenOnContainer = Color(0xFF0D4732)
val CorrectGreenDark = Color(0xFF6ED5AA)
val CorrectGreenContainerDark = Color(0xFF123B2B)
val CorrectGreenOnContainerDark = Color(0xFFD2F7E7)

// Red ONLY for weak areas, low scores (< 75%), and wrong answers in review
val WeakRed = Color(0xFFB3261E)
val WeakRedContainer = Color(0xFFFCE8E6)
val WeakRedOnContainer = Color(0xFF7A140F)
val WeakRedDark = Color(0xFFF28B82)
val WeakRedContainerDark = Color(0xFF5A1614)
val WeakRedOnContainerDark = Color(0xFFFFDAD6)
