package com.feedbacksdk.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Configuration class for customizing the feedback form theme
 */
data class FeedbackThemeConfig(
    val colorScheme: ColorScheme? = null,
    val typography: Typography? = null,
    val shapes: Shapes? = null,
    val useDarkTheme: Boolean = false
) {
    companion object {
        /**
         * Default theme configuration with Material 3 defaults
         */
        val Default = FeedbackThemeConfig()
    }
}

/**
 * Default light color scheme for feedback form
 */
private val DefaultLightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBB86FC),
    onPrimaryContainer = Color(0xFF3700B3),
    secondary = Color(0xFF03DAC6),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF018786),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFF03DAC6),
    onTertiary = Color.Black,
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
)

/**
 * Default dark color scheme for feedback form
 */
private val DefaultDarkColorScheme = darkColorScheme(
    primary = Color(0xFFBB86FC),
    onPrimary = Color(0xFF3700B3),
    primaryContainer = Color(0xFF6200EE),
    onPrimaryContainer = Color(0xFFEFDBFF),
    secondary = Color(0xFF03DAC6),
    onSecondary = Color(0xFF003734),
    secondaryContainer = Color(0xFF018786),
    onSecondaryContainer = Color(0xFF54DBD2),
    tertiary = Color(0xFF03DAC6),
    onTertiary = Color(0xFF003734),
    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
)

/**
 * Main theme composable for feedback form
 * Applies custom theme configuration or uses defaults
 */
@Composable
fun FeedbackTheme(
    config: FeedbackThemeConfig = FeedbackThemeConfig.Default,
    content: @Composable () -> Unit
) {
    val colorScheme = config.colorScheme ?: if (config.useDarkTheme) {
        DefaultDarkColorScheme
    } else {
        DefaultLightColorScheme
    }

    val typography = config.typography ?: MaterialTheme.typography
    val shapes = config.shapes ?: MaterialTheme.shapes

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}
