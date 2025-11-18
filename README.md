# Android Shake Feedback SDK

A powerful and easy-to-use Android SDK that automatically displays a feedback form when users shake their device or take a screenshot. Built with **Jetpack Compose** and featuring modern Material Design 3 UI with support for **image and file attachments**.

## Features

- **Shake Detection**: Automatically detects when users shake their device
- **Screenshot Detection**: Monitors when users take screenshots
- **Auto Screenshot Inclusion**: Automatically suggests attaching detected screenshots to feedback
- **Image Attachments**: Support for attaching multiple images to feedback
- **File Attachments**: Support for attaching any type of file to feedback
- **Jetpack Compose UI**: Modern, fully Compose-based feedback form
- **Material Design 3**: Beautiful Material You design language
- **Easy Integration**: Simple API with minimal setup required
- **Customizable**: Enable/disable features, customize feedback types
- **Lifecycle Aware**: Properly handles Android activity lifecycle

## Screenshots

The feedback form now includes:
- Automatic screenshot detection and suggestion banner
- Image picker for selecting multiple images
- File picker for attaching any type of file
- Preview thumbnails for attached files
- Modern Material Design 3 UI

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

In your `Activity` (using Compose):

```kotlin
import com.feedbacksdk.FeedbackSDK
import com.feedbacksdk.FeedbackListener
import com.feedbacksdk.FeedbackData
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity(), FeedbackListener {

    private lateinit var feedbackSDK: FeedbackSDK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize the SDK
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(this, this)
        feedbackSDK.start()

        setContent {
            MaterialTheme {
                // Your Compose UI
                YourApp()
            }
        }
    }

    override fun onFeedbackSubmitted(feedback: FeedbackData) {
        // Handle feedback submission
        println("Feedback: ${feedback.message}")
        println("Type: ${feedback.type}")
        println("Triggered by: ${feedback.triggerSource}") // "shake", "screenshot", or "manual"
        println("Attachments: ${feedback.attachments.size} files")

        // Access attachment URIs
        feedback.attachments.forEach { uri ->
            println("Attachment: $uri")
        }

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

You can also show the feedback form manually, optionally with a screenshot URI:

```kotlin
// Show feedback form manually
feedbackSDK.showFeedbackForm("manual")

// Show feedback form with a specific screenshot
val screenshotUri: Uri = // ... your screenshot URI
feedbackSDK.showFeedbackForm("manual", screenshotUri)
```

### Update Activity Reference

If you need to update the activity reference (e.g., when navigating between activities):

```kotlin
class SecondActivity : ComponentActivity() {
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
    val type: String,                  // "Bug Report", "Feature Request", etc.
    val message: String,               // User's feedback message
    val email: String?,                // User's email (optional)
    val triggerSource: String,         // "shake", "screenshot", or "manual"
    val timestamp: Long,               // Unix timestamp in milliseconds
    val attachments: List<Uri> = emptyList()  // List of attached file URIs
)
```

## Attachment Features

### Auto Screenshot Suggestion

When a screenshot is detected, the SDK will:
1. Trigger the feedback form
2. Display a prominent suggestion banner asking if the user wants to include the screenshot
3. If accepted, automatically add the screenshot to the attachments

### Manual Attachments

Users can manually add attachments in two ways:
- **Add Images**: Opens the system image picker (up to 5 images)
- **Add Files**: Opens the system file picker for any file type

### Attachment Preview

All attached files are displayed as thumbnail previews with the ability to remove individual attachments.

### Handling Attachments

Attachments are provided as Android `Uri` objects. To upload them to your backend:

```kotlin
override fun onFeedbackSubmitted(feedback: FeedbackData) {
    // Upload attachments to your backend
    feedback.attachments.forEach { uri ->
        uploadFile(uri, feedback.timestamp)
    }
}

private fun uploadFile(uri: Uri, feedbackId: Long) {
    val contentResolver = contentResolver
    val inputStream = contentResolver.openInputStream(uri)
    val mimeType = contentResolver.getType(uri)

    // Upload to your backend server
    // ...
}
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
3. **Backend Integration**: Send feedback and attachments to your backend server for proper storage
4. **User Privacy**: Inform users about screenshot monitoring in your privacy policy
5. **Testing**: Test on real devices for accurate shake detection
6. **Attachment Handling**: Process attachment URIs with appropriate permissions and error handling

## Example App

The SDK includes a complete example app demonstrating all features built with Jetpack Compose. See the `app` module for implementation details.

## Requirements

- Android SDK 21 (Lollipop) or higher
- Kotlin 1.9.0 or higher
- AndroidX libraries
- Jetpack Compose BOM 2024.02.00 or higher

## Dependencies

The SDK uses the following libraries:
- Jetpack Compose (UI, Material3)
- AndroidX Activity Compose
- AndroidX Lifecycle (ViewModel, Runtime)
- Coil (Image loading)
- Material Components

## Architecture

The SDK consists of four main components:

1. **ShakeDetector**: Uses device accelerometer to detect shake gestures
2. **ScreenshotDetector**: Monitors MediaStore for new screenshots and captures their URIs
3. **FeedbackFormDialog**: Jetpack Compose-based dialog with Material Design 3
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
- Ensure SDK is initialized with a valid FragmentActivity/ComponentActivity

### Attachments not working
- Ensure your app has appropriate permissions
- Verify the file URIs are accessible
- Check that your Activity extends ComponentActivity (required for Compose activity results)

## Migration from View-based UI

This SDK now uses 100% Jetpack Compose. If you're upgrading from a previous version:
- Your Activity should extend `ComponentActivity` (or `FragmentActivity`)
- No XML layouts are used for the feedback form
- The `FeedbackData` class now includes an `attachments` field

## License

[Add your license here]

## Contributing

[Add contributing guidelines here]

## Support

For issues, questions, or contributions, please [create an issue](your-repo-url/issues).
