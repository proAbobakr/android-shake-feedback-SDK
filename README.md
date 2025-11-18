# Android Shake Feedback SDK

A powerful and easy-to-use Android SDK that automatically displays a feedback form when users shake their device or take a screenshot. Perfect for collecting user feedback, bug reports, and feature requests in your Android applications.

## Features

- **Shake Detection**: Automatically detects when users shake their device
- **Screenshot Detection**: Monitors when users take screenshots
- **Screen Timeout Detection**: Prompts feedback when users are stuck on a screen for 2+ minutes
- **Field Focus Timeout Detection**: Prompts feedback when users focus on a field for 30+ seconds
- **Smart Timeout Prompts**: Optional feedback dialog with multiple action choices
- **Beautiful Feedback Form**: Material Design feedback dialog with customizable options
- **Easy Integration**: Simple API with minimal setup required
- **Customizable**: Enable/disable features, customize feedback types and timeout durations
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

You can selectively enable or disable any detection feature:

```kotlin
// Disable shake detection
feedbackSDK.setShakeEnabled(false)

// Disable screenshot detection
feedbackSDK.setScreenshotEnabled(false)

// Disable screen timeout detection
feedbackSDK.setScreenTimeoutEnabled(false)

// Disable field focus timeout detection
feedbackSDK.setFieldFocusTimeoutEnabled(false)

// Re-enable them
feedbackSDK.setShakeEnabled(true)
feedbackSDK.setScreenshotEnabled(true)
feedbackSDK.setScreenTimeoutEnabled(true)
feedbackSDK.setFieldFocusTimeoutEnabled(true)
```

### Customize Timeout Durations

You can customize the timeout durations to suit your app's needs:

```kotlin
// Set screen timeout to 3 minutes (default is 2 minutes)
feedbackSDK.setScreenTimeoutDuration(180_000)

// Set field focus timeout to 45 seconds (default is 30 seconds)
feedbackSDK.setFieldFocusTimeoutDuration(45_000)
```

### Monitor Specific Input Fields

To monitor specific input fields for focus timeout:

```kotlin
// Get the field focus timeout detector
val fieldDetector = feedbackSDK.getFieldFocusTimeoutDetector()

// Monitor specific EditText fields in your layout
val emailField = findViewById<EditText>(R.id.etEmail)
val passwordField = findViewById<EditText>(R.id.etPassword)

fieldDetector?.monitorField(emailField)
fieldDetector?.monitorField(passwordField)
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
    val triggerSource: String,  // "shake", "screenshot", "manual", "timeout_screen_timeout", "timeout_field_timeout", "timeout_issue", or "timeout_screenshot"
    val timestamp: Long         // Unix timestamp in milliseconds
)
```

### Trigger Sources

The SDK can trigger feedback collection from multiple sources:
- `"shake"` - User shook their device
- `"screenshot"` - User took a screenshot
- `"manual"` - Manually triggered via `showFeedbackForm()`
- `"timeout_screen_timeout"` - User was stuck on screen for 2+ minutes
- `"timeout_field_timeout"` - User focused on a field for 30+ seconds
- `"timeout_issue"` - User chose "Report Issue" from timeout prompt
- `"timeout_screenshot"` - User chose "Include Screenshot" from timeout prompt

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

The SDK consists of seven main components:

1. **ShakeDetector**: Uses device accelerometer to detect shake gestures
2. **ScreenshotDetector**: Monitors MediaStore for new screenshots
3. **ScreenTimeoutDetector**: Tracks how long users stay on a screen (default: 2 minutes)
4. **FieldFocusTimeoutDetector**: Monitors how long users focus on input fields (default: 30 seconds)
5. **FeedbackFormDialog**: Material Design dialog for collecting detailed feedback
6. **TimeoutPromptDialog**: Smart prompt dialog offering multiple feedback options when timeout occurs
7. **FeedbackSDK**: Main SDK class that coordinates all components

### Timeout Detection Flow

When a timeout is detected:
1. **Screen Timeout**: Monitors total time on current screen → Shows timeout prompt after 2 minutes
2. **Field Focus Timeout**: Monitors time spent on individual input fields → Shows timeout prompt after 30 seconds
3. **Timeout Prompt**: User sees options:
   - Send Feedback
   - Report Issue / Complaint
   - Include Screenshot
   - No Thanks (dismiss)
4. **Feedback Form**: If user chooses an action, shows detailed feedback form with appropriate context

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

### Timeout detection not triggering
- Verify timeout detection is enabled: `setScreenTimeoutEnabled(true)` or `setFieldFocusTimeoutEnabled(true)`
- Check timeout durations - default is 2 minutes for screen, 30 seconds for fields
- For field focus timeout, ensure you've called `monitorField()` on your EditText fields
- Check logcat for timeout detection logs
- Timeout only triggers once per screen/field session

## License

[Add your license here]

## Contributing

[Add contributing guidelines here]

## Support

For issues, questions, or contributions, please [create an issue](your-repo-url/issues).
