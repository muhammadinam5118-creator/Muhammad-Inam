package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Brand Colors (Elegant Dark Identity)
val InamPrimary = Color(0xFF8257E5)       // Brand Royal Violet (#8257e5)
val InamPrimaryLight = Color(0xFFA78BFA)  // Soft Violet / Lavender
val InamPrimaryDark = Color(0xFF5B21B6)   // Deep Royal Violet
val InamAccentOrange = Color(0xFFFF4E00)  // Sunset Electric Orange (#ff4e00)
val InamAccentCyan = Color(0xFF38BDF8)    // Sleek Sky Cyan
val InamAccentNeon = Color(0xFF8257E5)    // Brand Accent
val InamAccentPink = Color(0xFFEC4899)    // Neon Magenta
val InamAccentAmber = Color(0xFFF59E0B)   // Golden Amber
val InamSuccess = Color(0xFF10B981)       // Emerald Green
val InamError = Color(0xFFEF4444)         // Crimson Red

// Elegant Dark Canvas Palette (Obsidian & Graphite)
val DarkBackground = Color(0xFF0B0B0C)    // Deep Obsidian (#0B0B0C)
val DarkSurface = Color(0xFF1A1A1C)       // Graphite Card Container (#1A1A1C)
val DarkSurfaceNav = Color(0xFF121214)    // Bottom Nav & Top Bar Surface (#121214)
val DarkSurfaceVariant = Color(0xFF27272A)// Elevated Accent Surface
val DarkCardBorder = Color(0x33475569)    // Slate Border (border-slate-800/50)
val DarkTextPrimary = Color(0xFFF1F5F9)   // Slate 100
val DarkTextSecondary = Color(0xFF94A3B8) // Slate 400
val DarkTextTertiary = Color(0xFF64748B)  // Slate 500

// Light Canvas Palette
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightCardBorder = Color(0xFFE2E8F0)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
val LightTextTertiary = Color(0xFF94A3B8)

// Gradients
val InamGradientPrimary = Brush.linearGradient(
    colors = listOf(InamPrimary, InamAccentOrange)
)

val InamGradientCyanBlue = Brush.linearGradient(
    colors = listOf(InamAccentCyan, InamPrimary)
)

val InamGradientPurplePink = Brush.horizontalGradient(
    colors = listOf(InamPrimary, InamAccentPink)
)

val InamGradientGlow = Brush.radialGradient(
    colors = listOf(InamPrimary.copy(alpha = 0.35f), Color.Transparent)
)

val InamGradientCard = Brush.verticalGradient(
    colors = listOf(Color(0xFF1A1A1C), Color(0xFF121214))
)

