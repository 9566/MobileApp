package com.smile.beggary.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SmileLightColorScheme = lightColorScheme(
    primary = SmileBlue,            // Deep Oxford Navy
    onPrimary = TextOnBlue,
    primaryContainer = SmileBlueMuted,
    onPrimaryContainer = SmileBlue,
    secondary = SmileAccent,        // National Saffron
    onSecondary = TextOnBlue,
    secondaryContainer = SmileAccentLight,
    onSecondaryContainer = SmileAccent,
    background = SmileSurface,      // Field-stable Surface
    onBackground = TextPrimary,
    surface = SmileCardLight,
    onSurface = TextPrimary,
    surfaceVariant = NeutralGray50,
    onSurfaceVariant = TextSecondary,
    error = SmileError,
    onError = TextOnBlue,
    errorContainer = SmileErrorLight,
    onErrorContainer = SmileError,
    outline = NeutralGray400,
    outlineVariant = NeutralGray100,
)

private val SmileDarkColorScheme = darkColorScheme(
    primary = SmileBlueLight,
    onPrimary = TextOnBlue,
    primaryContainer = SmileBlueDark,
    onPrimaryContainer = TextOnBlue,
    secondary = SmileAccent,
    onSecondary = TextPrimary,
    background = Color(0xFF0F1216),
    surface = Color(0xFF1B1F26),
    onSurface = TextOnBlue,
    error = SmileError,
    onError = TextOnBlue,
)

@Composable
fun SmileBeggaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SmileDarkColorScheme else SmileLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // 🛡️ Enforcing "Official Navy" Status Bar
            window.statusBarColor = Color(0xFF00152F).toArgb() // Deepest Navy for the system area
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SmileTypography,
        shapes = SmileShapes, // 🎨 Structural stability enforcement
        content = content
    )
}

