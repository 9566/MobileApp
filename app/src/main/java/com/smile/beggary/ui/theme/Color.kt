package com.smile.beggary.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 🏛️ SMILE Official "Gov-Grade" Palette (Refined)
 * This palette is optimized for field visibility, authority, and reduced eye-strain.
 */

// 🏛️ Primary — Stately Oxford Navy
val SmileBlue = Color(0xFF002B5B)         // Official Government Blue
val SmileBlueDark = Color(0xFF001A38)
val SmileBlueLight = Color(0xFF1B3D6D)
val SmileBlueMuted = Color(0xFFE6EEFA)

// 🧡 Action — National Saffron
val SmileAccent = Color(0xFFE67E22)       // Rich Saffron (Official Action)
val SmileAccentLight = Color(0xFFFFF2E6)

// 🏠 Surface & Structural Clarity
val SmileSurface = Color(0xFFF3F5F7)      // Slightly muted background for outdoor usage
val SmileCardLight = Color(0xFFFFFFFF)    // Sharp foreground cards
val SmileCardDark = Color(0xFF121212)

// ✅ Functional Status (Material 3 Standards)
val SmileSuccess = Color(0xFF1B5E20)      // High-trust Green
val SmileSuccessLight = Color(0xFFE8F5E9)
val SmileError = Color(0xFFBF360C)        // Direct, Serious Red
val SmileErrorLight = Color(0xFFFFEBEE)
val SmileWarning = Color(0xFFB3541E)      // Deep Amber/Orange
val SmileWarningLight = Color(0xFFFFF3E0)
val SmileInfo = Color(0xFF0D47A1)
val SmileInfoLight = Color(0xFFE3F2FD)

// 📝 Official Typography (WCAG AAA Contrast)
val TextPrimary = Color(0xFF1C1C1C)       // Near Black for sharp readability
val TextSecondary = Color(0xFF454B54)     // Formal Gray for sub-labels
val TextHint = Color(0xFF7D838B)
val TextOnBlue = Color(0xFFFFFFFF)

// 🚦 Neutrals
val NeutralGray50 = Color(0xFFFAFAFA)
val NeutralGray100 = Color(0xFFF1F0F4)
val NeutralGray200 = Color(0xFFE1E2EC)
val NeutralGray400 = Color(0xFF8E9199)
val NeutralGray600 = Color(0xFF44474E)

// 📊 Global Visual Gradients
val GradientStart = Color(0xFF001A38)     // Oxford start
val GradientMid = Color(0xFF002B5B)       // SMILE Navy
val GradientEnd = Color(0xFF1B3D6D)       // Consistent finish

// Status Mappings restored for logic
val StatusPending = SmileWarning
val StatusApproved = SmileSuccess
val StatusRejected = SmileError
val StatusDraft = NeutralGray600
