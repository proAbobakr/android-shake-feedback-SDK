# Android Shake Feedback SDK

A powerful and easy-to-use Android SDK that automatically displays a feedback form when users shake their device or take a screenshot. Perfect for collecting user feedback, bug reports, and feature requests in your Android applications.

## Features

- **Shake Detection**: Automatically detects when users shake their device
- **Screenshot Detection**: Monitors when users take screenshots
- **Material 3 Compose UI**: Modern Jetpack Compose-based feedback form with Material 3 design
- **Customizable Theming**: Full Material 3 theme customization with default themes included
- **Dark Mode Support**: Built-in support for light and dark themes
- **Easy Integration**: Simple API with minimal setup required
- **Flexible Configuration**: Enable/disable features, customize feedback types, and choose between Compose or XML UI
- **Lifecycle Aware**: Properly handles Android activity lifecycle
- **Backward Compatible**: Legacy XML-based UI available for compatibility

## Installation

### Gradle

1. Add the feedback-sdk module to your project

2. In your app's `build.gradle`:

```gradle
dependencies {
    implementation project(':feedback-sdk')
}
```

### Permissions

The SDK requires the following permissions (already included in the SDK manifest):

```xml
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" /> <!-- For Android 13+ -->
```

**Note**: You need to request these permissions at runtime for screenshot detection to work.

## Quick Start

### 1. Initialize the SDK

#### Basic Setup (Default Material 3 Theme)

In your `Activity`:

```kotlin
import com.feedbacksdk.FeedbackSDK
import com.feedbacksdk.FeedbackListener
import com.feedbacksdk.FeedbackData

class MainActivity : AppCompatActivity(), FeedbackListener {

    private lateinit var feedbackSDK: FeedbackSDK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize the SDK with default Material 3 theme
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(this, this)
        feedbackSDK.start()
    }

    override fun onFeedbackSubmitted(feedback: FeedbackData) {
        // Handle feedback submission
        println("Feedback: ${feedback.message}")
        println("Type: ${feedback.type}")
        println("Triggered by: ${feedback.triggerSource}") // "shake", "screenshot", or "manual"

        // Send feedback to your backend
        sendToBackend(feedback)
    }

    override fun onFeedbackCancelled() {
        // User cancelled the feedback form
        println("Feedback cancelled")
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
}
```

#### With Custom Theme

```kotlin
import com.feedbacksdk.theme.FeedbackThemeConfig
import com.feedbacksdk.theme.ThemeExamples
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Option 1: Use a predefined theme
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(
            activity = this,
            themeConfig = ThemeExamples.BrandLightTheme,
            listener = feedbackListener
        )

        // Option 2: Create a custom theme
        val customTheme = FeedbackThemeConfig(
            colorScheme = lightColorScheme(
                primary = Color(0xFF1976D2),        // Your brand color
                onPrimary = Color.White,
                secondary = Color(0xFFFF5722),
                background = Color(0xFFFAFAFA),
            )
        )

        feedbackSDK.initialize(
            activity = this,
            themeConfig = customTheme,
            listener = feedbackListener
        )

        feedbackSDK.start()
    }

    override fun onFeedbackSubmitted(feedback: FeedbackData) {
        // Handle feedback submission
        println("Feedback: ${feedback.message}")
        println("Type: ${feedback.type}")
        println("Triggered by: ${feedback.triggerSource}") // "shake", "screenshot", or "manual"

        // Send feedback to your backend
        sendToBackend(feedback)
    }

    override fun onFeedbackCancelled() {
        // User cancelled the feedback form
        println("Feedback cancelled")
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
}
```

### 2. Request Permissions

For screenshot detection to work, you need to request storage permissions:

```kotlin
private fun requestPermissions() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        // Android 13+
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                PERMISSION_REQUEST_CODE
            )
        }
    } else {
        // Android 12 and below
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                PERMISSION_REQUEST_CODE
            )
        }
    }
}
```

## Advanced Usage

### Custom Theming

#### Using Predefined Themes

The SDK includes several predefined themes:

```kotlin
import com.feedbacksdk.theme.ThemeExamples

// Available predefined themes:
feedbackSDK.initialize(this, themeConfig = ThemeExamples.BrandLightTheme)
feedbackSDK.initialize(this, themeConfig = ThemeExamples.BrandDarkTheme)
feedbackSDK.initialize(this, themeConfig = ThemeExamples.PurpleTealTheme)
feedbackSDK.initialize(this, themeConfig = ThemeExamples.GreenNatureTheme)
feedbackSDK.initialize(this, themeConfig = ThemeExamples.HighContrastTheme)
feedbackSDK.initialize(this, themeConfig = ThemeExamples.WarmTheme)
```

#### Dynamic Theme Changes

```kotlin
// Update theme at runtime
val isDarkMode = resources.configuration.uiMode and
                 Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

if (isDarkMode) {
    feedbackSDK.setThemeConfig(ThemeExamples.BrandDarkTheme)
} else {
    feedbackSDK.setThemeConfig(ThemeExamples.BrandLightTheme)
}
```

#### Creating Custom Themes

```kotlin
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import com.feedbacksdk.theme.FeedbackThemeConfig

// Light theme
val myLightTheme = FeedbackThemeConfig(
    colorScheme = lightColorScheme(
        primary = Color(0xFF6200EE),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFBB86FC),
        secondary = Color(0xFF03DAC6),
        background = Color(0xFFFFFBFE),
        surface = Color.White,
        onSurface = Color(0xFF1C1B1F),
    ),
    useDarkTheme = false
)

// Dark theme
val myDarkTheme = FeedbackThemeConfig(
    colorScheme = darkColorScheme(
        primary = Color(0xFFBB86FC),
        onPrimary = Color(0xFF3700B3),
        background = Color(0xFF121212),
        surface = Color(0xFF1E1E1E),
        onSurface = Color(0xFFE6E1E5),
    ),
    useDarkTheme = true
)

feedbackSDK.initialize(this, themeConfig = myLightTheme)
```

For more theme customization examples, see [USAGE_EXAMPLES.md](USAGE_EXAMPLES.md).

### Enable/Disable Features

You can selectively enable or disable shake and screenshot detection:

```kotlin
// Disable shake detection
feedbackSDK.setShakeEnabled(false)

// Disable screenshot detection
feedbackSDK.setScreenshotEnabled(false)

// Re-enable them
feedbackSDK.setShakeEnabled(true)
feedbackSDK.setScreenshotEnabled(true)
```

### Manual Feedback Form

You can also show the feedback form manually:

```kotlin
findViewById<Button>(R.id.btnFeedback).setOnClickListener {
    feedbackSDK.showFeedbackForm("manual")
}
```

### Using Legacy XML UI

If you prefer the legacy XML-based UI instead of Compose:

```kotlin
feedbackSDK.initialize(
    activity = this,
    listener = feedbackListener,
    useComposeUI = false  // Use XML-based UI instead of Compose
)
```

### Update Activity Reference

If you need to update the activity reference (e.g., when navigating between activities):

```kotlin
class SecondActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Update the activity reference
        FeedbackSDK.getInstance().updateActivity(this)
    }
}
```

## Feedback Data Structure

When feedback is submitted, you receive a `FeedbackData` object with the following properties:

```kotlin
data class FeedbackData(
    val type: String,           // "Bug Report", "Feature Request", etc.
    val message: String,        // User's feedback message
    val email: String?,         // User's email (optional)
    val triggerSource: String,  // "shake", "screenshot", or "manual"
    val timestamp: Long         // Unix timestamp in milliseconds
)
```

## Customization

### Feedback Types

The feedback form includes the following predefined types:
- Bug Report
- Feature Request
- General Feedback
- Question

You can customize these by modifying `res/values/strings.xml`:

```xml
<string-array name="feedback_types">
    <item>Bug Report</item>
    <item>Feature Request</item>
    <item>General Feedback</item>
    <item>Question</item>
    <item>Your Custom Type</item>
</string-array>
```

### Shake Sensitivity

You can adjust shake sensitivity by modifying the `SHAKE_THRESHOLD` constant in `ShakeDetector.kt`:

```kotlin
companion object {
    private const val SHAKE_THRESHOLD = 12.0f // Lower = more sensitive
}
```

## Best Practices

1. **Lifecycle Management**: Always call `start()` in `onResume()` and `stop()` in `onPause()`
2. **Permissions**: Request permissions before initializing the SDK for full functionality
3. **Backend Integration**: Send feedback to your backend server for proper storage and analysis
4. **User Privacy**: Inform users about screenshot monitoring in your privacy policy
5. **Testing**: Test on real devices for accurate shake detection

## Example App

The SDK includes a complete example app demonstrating all features. See the `app` module for implementation details.

## Requirements

- Android SDK 21 (Lollipop) or higher
- Kotlin 1.9.0 or higher
- AndroidX libraries
- Jetpack Compose (for Material 3 UI)
- Material 3 components

## Architecture

The SDK consists of the following main components:

1. **ShakeDetector**: Uses device accelerometer to detect shake gestures
2. **ScreenshotDetector**: Monitors MediaStore for new screenshots
3. **FeedbackFormComposeDialog**: Material 3 Compose-based dialog for collecting feedback
4. **FeedbackFormDialog**: Legacy XML-based dialog (for backward compatibility)
5. **FeedbackTheme**: Theme system supporting Material 3 customization
6. **FeedbackSDK**: Main SDK class that coordinates all components

### UI Components

- **Compose UI** (default): Modern Material 3 design with full theming support
- **XML UI** (legacy): Traditional XML layouts with Material Components

### Theme System

- Configurable color schemes (light/dark)
- Custom typography support
- Shape customization
- Predefined theme examples
- Runtime theme switching

## Troubleshooting

### Screenshot detection not working
- Ensure you've requested and been granted storage permissions
- Check that screenshot detection is enabled: `setScreenshotEnabled(true)`
- Verify permissions in Android Settings

### Shake detection not working
- Test on a real device (emulator shake simulation may not work reliably)
- Adjust the shake sensitivity threshold
- Ensure shake detection is enabled: `setShakeEnabled(true)`

### Feedback form not showing
- Verify the activity is not finishing or destroyed
- Check logcat for error messages
- Ensure SDK is initialized with a valid FragmentActivity

## License

[Add your license here]

## Contributing

[Add contributing guidelines here]

## Support

For issues, questions, or contributions, please [create an issue](your-repo-url/issues).
