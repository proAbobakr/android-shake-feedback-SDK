package com.feedbacksdk.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Example theme configurations that can be used with the Feedback SDK
 * These examples demonstrate how to create custom themes for the feedback form
 */
object ThemeExamples {

    /**
     * Example: Custom brand colors with light theme
     */
    val BrandLightTheme = FeedbackThemeConfig(
        colorScheme = lightColorScheme(
            primary = Color(0xFF1976D2),           // Custom brand blue
            onPrimary = Color.White,
            primaryContainer = Color(0xFFBBDEFB),
            onPrimaryContainer = Color(0xFF0D47A1),
            secondary = Color(0xFFFF5722),         // Custom accent orange
            onSecondary = Color.White,
            background = Color(0xFFFAFAFA),
            surface = Color.White,
            onSurface = Color(0xFF212121),
        ),
        useDarkTheme = false
    )

    /**
     * Example: Custom brand colors with dark theme
     */
    val BrandDarkTheme = FeedbackThemeConfig(
        colorScheme = darkColorScheme(
            primary = Color(0xFF64B5F6),           // Lighter blue for dark theme
            onPrimary = Color(0xFF0D47A1),
            primaryContainer = Color(0xFF1976D2),
            onPrimaryContainer = Color(0xFFE3F2FD),
            secondary = Color(0xFFFF8A65),         // Lighter orange for dark theme
            onSecondary = Color(0xFF424242),
            background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E),
            onSurface = Color(0xFFE0E0E0),
        ),
        useDarkTheme = true
    )

    /**
     * Example: Purple and teal theme
     */
    val PurpleTealTheme = FeedbackThemeConfig(
        colorScheme = lightColorScheme(
            primary = Color(0xFF6200EE),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFBB86FC),
            onPrimaryContainer = Color(0xFF3700B3),
            secondary = Color(0xFF03DAC6),
            onSecondary = Color.Black,
            tertiary = Color(0xFF018786),
        ),
        useDarkTheme = false
    )

    /**
     * Example: Green nature theme
     */
    val GreenNatureTheme = FeedbackThemeConfig(
        colorScheme = lightColorScheme(
            primary = Color(0xFF2E7D32),           // Forest green
            onPrimary = Color.White,
            primaryContainer = Color(0xFFA5D6A7),
            onPrimaryContainer = Color(0xFF1B5E20),
            secondary = Color(0xFF66BB6A),
            onSecondary = Color.White,
            background = Color(0xFFF1F8F4),
            surface = Color.White,
        ),
        useDarkTheme = false
    )

    /**
     * Example: High contrast theme for accessibility
     */
    val HighContrastTheme = FeedbackThemeConfig(
        colorScheme = lightColorScheme(
            primary = Color.Black,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF424242),
            onPrimaryContainer = Color.White,
            secondary = Color(0xFF0D47A1),
            onSecondary = Color.White,
            background = Color.White,
            surface = Color.White,
            onSurface = Color.Black,
            outline = Color.Black,
        ),
        useDarkTheme = false
    )

    /**
     * Example: Warm theme with orange and brown tones
     */
    val WarmTheme = FeedbackThemeConfig(
        colorScheme = lightColorScheme(
            primary = Color(0xFFE64A19),           // Deep orange
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFCCBC),
            onPrimaryContainer = Color(0xFFBF360C),
            secondary = Color(0xFF8D6E63),         // Brown
            onSecondary = Color.White,
            background = Color(0xFFFFF8F5),
            surface = Color(0xFFFFFBF0),
        ),
        useDarkTheme = false
    )
}
