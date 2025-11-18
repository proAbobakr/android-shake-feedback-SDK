# Android Shake Feedback SDK

A powerful and easy-to-use Android SDK that automatically displays a feedback form when users shake their device or take a screenshot. Perfect for collecting user feedback, bug reports, and feature requests in your Android applications.

## Features

- **Shake Detection**: Automatically detects when users shake their device
- **Screenshot Detection**: Monitors when users take screenshots
- **Beautiful Feedback Form**: Material Design feedback dialog with customizable options
- **Easy Integration**: Simple API with minimal setup required
- **Customizable**: Enable/disable features, customize feedback types
- **Lifecycle Aware**: Properly handles Android activity lifecycle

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

        // Initialize the SDK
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

## Architecture

The SDK consists of four main components:

1. **ShakeDetector**: Uses device accelerometer to detect shake gestures
2. **ScreenshotDetector**: Monitors MediaStore for new screenshots
3. **FeedbackFormDialog**: Material Design dialog for collecting feedback
4. **FeedbackSDK**: Main SDK class that coordinates all components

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
