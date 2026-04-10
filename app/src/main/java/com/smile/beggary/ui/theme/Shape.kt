package com.smile.beggary.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 🏛️ SMILE Official "Gov-Grade" Shapes
 * Moving from "Playful Rounded" to "Structured & Formal".
 */
val SmileShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),      // Standard for Cards & Sections
    large = RoundedCornerShape(16.dp),       // Main Banners
    extraLarge = RoundedCornerShape(20.dp)   // Login/Auth bottom sheets
)
