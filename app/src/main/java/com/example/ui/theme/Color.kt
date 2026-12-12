package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Saligan Soft Pastel & Black-to-Blue Theme Tokens
// Base Gradient (#050B18 to #0B1F44), dark navy cards (#0F2A5C) and raised surfaces (#153A7A).

// Black-to-Blue Base Gradient
val SaliganGradientTop = Color(0xFF050B18)
val SaliganGradientMid = Color(0xFF07152E)
val SaliganGradientBottom = Color(0xFF0B1F44)

// Soft Pastel Accents & Palette
val PastelBluePrimary = Color(0xFF8DB4FF)       // Primary / selected state (filled buttons, active chips)
val OnPastelBluePrimary = Color(0xFF07142B)     // Dark navy text on filled primary buttons (WCAG AAA)
val LightSkyHighlight = Color(0xFFB8D4FF)       // Highlights and active icons
val MutedBlueGray = Color(0xFFB7C3DA)           // Secondary text and dividers
val SoftWhiteText = Color(0xFFF2F6FF)           // Main text on dark surfaces

// Component Pastels
val PastelCyanGenEd = Color(0xFF9BE7F2)         // General Education accent
val PastelLavenderProfEd = Color(0xFFC3B1F5)    // Professional Education accent
val PastelPerivinkleSpec = Color(0xFFA6AEFF)    // Specialization (Social Studies) accent

// Semantic Scoped Colors
val SoftCoralWeak = Color(0xFFFF9B9B)           // Weak, low (< 75%), or wrong states ONLY
val SoftCoralContainer = Color(0xFF5A1E1E)
val SoftCoralOnContainer = Color(0xFFFFD6D6)

val PastelMintCorrect = Color(0xFFA8E6C3)       // Correct or strong states
val PastelMintContainer = Color(0xFF14402D)
val PastelMintOnContainer = Color(0xFFD2F7E4)

// Dark Neutrals for Cards and Surfaces
val DarkNavyCard = Color(0xFF0F2A5C)
val RaisedNavySurface = Color(0xFF153A7A)
val MidnightBackground = Color(0xFF050B18)
val OutlineDarkNavy = Color(0xFF32538C)
val OutlineVariantNavy = Color(0xFF1D3C73)
