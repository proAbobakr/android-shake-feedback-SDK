# Feedback SDK - Usage Examples

This document provides comprehensive examples of how to use the Android Feedback SDK with Material 3 Compose theming.

## Table of Contents
- [Basic Setup](#basic-setup)
- [Custom Theming](#custom-theming)
- [Advanced Configuration](#advanced-configuration)
- [Theme Examples](#theme-examples)

## Basic Setup

### Simple Integration (Default Theme)

```kotlin
import com.feedbacksdk.FeedbackSDK
import com.feedbacksdk.FeedbackListener
import com.feedbacksdk.FeedbackData

class MainActivity : AppCompatActivity() {

    private lateinit var feedbackSDK: FeedbackSDK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize SDK with default Material 3 theme
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(
            activity = this,
            listener = object : FeedbackListener {
                override fun onFeedbackSubmitted(feedback: FeedbackData) {
                    Log.d("Feedback", "Submitted: ${feedback.message}")
                    // Send feedback to your backend
                }

                override fun onFeedbackCancelled() {
                    Log.d("Feedback", "Cancelled")
                }
            }
        )

        // Start monitoring
        feedbackSDK.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackSDK.stop()
    }
}
```

## Custom Theming

### Using a Custom Color Scheme

```kotlin
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.feedbacksdk.theme.FeedbackThemeConfig

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create custom theme configuration
        val customTheme = FeedbackThemeConfig(
            colorScheme = lightColorScheme(
                primary = Color(0xFF1976D2),        // Your brand color
                onPrimary = Color.White,
                primaryContainer = Color(0xFFBBDEFB),
                secondary = Color(0xFFFF5722),
                background = Color(0xFFFAFAFA),
                surface = Color.White,
            ),
            useDarkTheme = false
        )

        // Initialize SDK with custom theme
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(
            activity = this,
            themeConfig = customTheme,
            listener = feedbackListener
        )

        feedbackSDK.start()
    }
}
```

### Dark Theme Support

```kotlin
import androidx.compose.material3.darkColorScheme
import com.feedbacksdk.theme.FeedbackThemeConfig

// Create a dark theme
val darkTheme = FeedbackThemeConfig(
    colorScheme = darkColorScheme(
        primary = Color(0xFFBB86FC),
        onPrimary = Color(0xFF3700B3),
        background = Color(0xFF121212),
        surface = Color(0xFF1E1E1E),
        onSurface = Color(0xFFE0E0E0),
    ),
    useDarkTheme = true
)

feedbackSDK.initialize(this, themeConfig = darkTheme)
```

### Using Predefined Theme Examples

```kotlin
import com.feedbacksdk.theme.ThemeExamples

// Use one of the predefined themes
feedbackSDK.initialize(
    activity = this,
    themeConfig = ThemeExamples.BrandLightTheme,  // Or any other predefined theme
    listener = feedbackListener
)
```

Available predefined themes:
- `ThemeExamples.BrandLightTheme` - Custom brand light theme
- `ThemeExamples.BrandDarkTheme` - Custom brand dark theme
- `ThemeExamples.PurpleTealTheme` - Purple and teal theme
- `ThemeExamples.GreenNatureTheme` - Green nature theme
- `ThemeExamples.HighContrastTheme` - High contrast for accessibility
- `ThemeExamples.WarmTheme` - Warm orange and brown tones

## Advanced Configuration

### Dynamically Changing Theme

```kotlin
class MainActivity : AppCompatActivity() {

    private lateinit var feedbackSDK: FeedbackSDK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(this)
        feedbackSDK.start()

        // Later, update the theme based on user preference
        val isDarkMode = // get user preference

        if (isDarkMode) {
            feedbackSDK.setThemeConfig(ThemeExamples.BrandDarkTheme)
        } else {
            feedbackSDK.setThemeConfig(ThemeExamples.BrandLightTheme)
        }
    }
}
```

### Matching App's Theme

```kotlin
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes

// Create a theme that matches your app's Material 3 theme
val appMatchingTheme = FeedbackThemeConfig(
    colorScheme = MaterialTheme.colorScheme,  // Use your app's color scheme
    typography = MaterialTheme.typography,     // Use your app's typography
    shapes = MaterialTheme.shapes,             // Use your app's shapes
    useDarkTheme = isSystemInDarkTheme()
)

feedbackSDK.initialize(
    activity = this,
    themeConfig = appMatchingTheme
)
```

### Selective Feature Enablement

```kotlin
// Initialize SDK
feedbackSDK.initialize(this, themeConfig = customTheme)

// Enable only shake detection
feedbackSDK.setShakeEnabled(true)
feedbackSDK.setScreenshotEnabled(false)

// Start monitoring
feedbackSDK.start()

// Or manually trigger feedback form
feedbackSDK.showFeedbackForm("manual_button_click")
```

### Using Legacy XML UI

If you prefer to use the legacy XML-based UI instead of Compose:

```kotlin
feedbackSDK.initialize(
    activity = this,
    listener = feedbackListener,
    useComposeUI = false  // Use XML-based UI
)
```

## Complete Example

```kotlin
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.feedbacksdk.FeedbackSDK
import com.feedbacksdk.FeedbackListener
import com.feedbacksdk.FeedbackData
import com.feedbacksdk.theme.FeedbackThemeConfig

class MainActivity : AppCompatActivity() {

    private lateinit var feedbackSDK: FeedbackSDK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Define custom theme
        val customTheme = FeedbackThemeConfig(
            colorScheme = lightColorScheme(
                primary = Color(0xFF6200EE),
                onPrimary = Color.White,
                secondary = Color(0xFF03DAC6),
                background = Color(0xFFFFFBFE),
                surface = Color.White,
            )
        )

        // Initialize SDK
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(
            activity = this,
            themeConfig = customTheme,
            listener = object : FeedbackListener {
                override fun onFeedbackSubmitted(feedback: FeedbackData) {
                    Log.d("Feedback", """
                        Type: ${feedback.type}
                        Message: ${feedback.message}
                        Email: ${feedback.email}
                        Source: ${feedback.triggerSource}
                        Timestamp: ${feedback.timestamp}
                    """.trimIndent())

                    // Send to your backend
                    sendFeedbackToServer(feedback)
                }

                override fun onFeedbackCancelled() {
                    Log.d("Feedback", "User cancelled feedback")
                }
            }
        )

        // Configure features
        feedbackSDK.setShakeEnabled(true)
        feedbackSDK.setScreenshotEnabled(true)

        // Start monitoring
        feedbackSDK.start()

        // Optional: Manual trigger button
        findViewById<Button>(R.id.btnFeedback).setOnClickListener {
            feedbackSDK.showFeedbackForm("manual_button")
        }
    }

    override fun onResume() {
        super.onResume()
        feedbackSDK.start()
    }

    override fun onPause() {
        super.onPause()
        feedbackSDK.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        feedbackSDK.destroy()
    }

    private fun sendFeedbackToServer(feedback: FeedbackData) {
        // Implement your backend integration here
    }
}
```

## Theme Customization Tips

1. **Brand Consistency**: Use your app's brand colors in the `primary` and `secondary` color scheme properties
2. **Contrast**: Ensure sufficient contrast between text and background colors for accessibility
3. **Dark Mode**: Provide both light and dark theme variants for better user experience
4. **Testing**: Test your custom themes with different Android versions and screen sizes
5. **Material 3 Guidelines**: Follow [Material Design 3 guidelines](https://m3.material.io) for color systems

## Migration from XML to Compose

If you're migrating from the XML-based UI:

```kotlin
// Old way (XML-based)
feedbackSDK.initialize(this, listener, useComposeUI = false)

// New way (Compose with Material 3)
feedbackSDK.initialize(
    activity = this,
    listener = listener,
    themeConfig = customTheme,
    useComposeUI = true  // This is the default
)
```

The Compose version provides:
- Better theming support
- Material 3 design
- More customization options
- Better performance
- Modern Android development practices
