# Android Shake Feedback SDK

A powerful and easy-to-use Android SDK that automatically displays a feedback form when users shake their device or take a screenshot. Perfect for collecting user feedback, bug reports, and feature requests in your Android applications.

## Features

- **Shake Detection**: Automatically detects when users shake their device
- **Screenshot Detection**: Monitors when users take screenshots
- **Behavior Detection**: AI-powered detection of user frustration and blockers
  - Tracks input validation failures
  - Monitors time spent on screens
  - Detects repeated screen visits
  - Proactively shows feedback when users struggle
- **Beautiful Feedback Form**: Material Design feedback dialog with customizable options
- **Easy Integration**: Simple API with minimal setup required
- **Customizable**: Enable/disable features, customize feedback types, configure thresholds
- **Lifecycle Aware**: Properly handles Android activity lifecycle
- **ML Model Support**: TensorFlow Lite integration for advanced behavior prediction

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

You can selectively enable or disable shake, screenshot, and behavior detection:

```kotlin
// Disable shake detection
feedbackSDK.setShakeEnabled(false)

// Disable screenshot detection
feedbackSDK.setScreenshotEnabled(false)

// Enable behavior detection (disabled by default)
feedbackSDK.setBehaviorDetectionEnabled(true)

// Re-enable them
feedbackSDK.setShakeEnabled(true)
feedbackSDK.setScreenshotEnabled(true)
```

### Behavior Detection

The SDK can automatically detect when users are struggling and proactively show feedback:

```kotlin
// Enable behavior detection
feedbackSDK.setBehaviorDetectionEnabled(true)

// Configure detection thresholds
feedbackSDK.configureBehaviorDetection(
    longScreenTimeMs = 120_000L,      // 2 minutes
    inputFailureThreshold = 3,         // 3 failures
    inputFailureWindowMs = 30_000L    // within 30 seconds
)

// Enable automatic screen time tracking for your activity
class MyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableBehaviorTracking()  // Extension function
    }
}
```

### Input Validation Tracking

Track input validation failures to detect user frustration:

```kotlin
import com.feedbacksdk.trackValidation
import com.feedbacksdk.Validators

// Track email validation
editTextEmail.trackValidation(
    fieldId = "user_email",
    validator = Validators.email()
)

// Track with custom validation
editTextName.trackValidation(
    fieldId = "user_name",
    validator = Validators.minLength(3, "Name")
)

// Track with completely custom logic
editTextPassword.trackValidation(
    fieldId = "password",
    validator = { input ->
        if (input.length < 8) "Password must be at least 8 characters"
        else if (!input.any { it.isDigit() }) "Password must contain a number"
        else null
    }
)
```

### Available Validators

The SDK provides common validators out of the box:

```kotlin
Validators.email()                          // Email validation
Validators.phoneNumber()                    // Phone number validation
Validators.url()                           // URL validation
Validators.required("Field name")          // Required field
Validators.minLength(length, "Field")      // Minimum length
Validators.maxLength(length, "Field")      // Maximum length
Validators.numeric("Field name")           // Numeric validation
Validators.custom("Error message") { ... } // Custom validation
```

### Behavior Insights

Get insights about user behavior in the current session:

```kotlin
val insights = feedbackSDK.getBehaviorInsights()
insights?.let {
    println("Screens visited: ${it.totalScreensVisited}")
    println("Input failures: ${it.totalInputFailures}")
    println("Current screen: ${it.currentScreen}")
}
```

### ML Model Integration (Advanced)

Load a custom TensorFlow Lite model for advanced behavior prediction:

```kotlin
// Place your .tflite model in assets folder
feedbackSDK.loadBehaviorModel("behavior_model.tflite")

// Get the ML model for custom predictions
val mlModel = feedbackSDK.getBehaviorMLModel()
val insights = feedbackSDK.getBehaviorInsights()

insights?.let {
    val prediction = mlModel?.predictFromInsights(it)
    if (mlModel?.isUserBlocked(prediction ?: 0f) == true) {
        // User is likely experiencing a blocker
        feedbackSDK.showFeedbackForm("ml-prediction", "We noticed you might need help")
    }
}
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

The SDK consists of seven main components:

1. **ShakeDetector**: Uses device accelerometer to detect shake gestures
2. **ScreenshotDetector**: Monitors MediaStore for new screenshots
3. **BehaviorDetector**: Tracks user behavior patterns and detects frustration indicators
4. **BehaviorMLModel**: TensorFlow Lite wrapper for ML-based behavior prediction
5. **FeedbackFormDialog**: Material Design dialog for collecting feedback
6. **FeedbackSDK**: Main SDK class that coordinates all components
7. **BehaviorTrackingExtensions**: Helper functions for easy integration

### Behavior Detection System

The behavior detection system monitors:

- **Screen Time**: How long users spend on each screen
- **Screen Visits**: How many times users return to the same screen
- **Input Failures**: Validation errors and failed form submissions
- **Interaction Patterns**: Touch events and navigation patterns (with ML model)

When a blocker is detected, the SDK automatically shows a contextual feedback form with a helpful message.

## Behavior Detection Triggers

The SDK automatically shows feedback when it detects:

| Blocker Type | Default Threshold | Description |
|--------------|------------------|-------------|
| Long Screen Time | 2 minutes | User spends extended time on one screen |
| Multiple Input Failures | 3 failures in 30s | User repeatedly encounters validation errors |
| Repeated Screen Visits | 5+ visits | User keeps returning to the same screen |

You can customize these thresholds using `configureBehaviorDetection()`.

## Training Your Own ML Model

To create a custom behavior prediction model:

1. **Collect Training Data**: Use `getBehaviorInsights()` to collect behavior data from your app
2. **Label Data**: Mark which sessions had user frustration/blockers
3. **Train Model**: Use TensorFlow to train a model with these features:
   - Input failures count
   - Screen time (normalized)
   - Screen visit count
   - Touch event frequency
   - Navigation patterns
   - Custom app-specific features
4. **Export to TFLite**: Convert your model to TensorFlow Lite format
5. **Integrate**: Place the `.tflite` file in your assets folder and load it with `loadBehaviorModel()`

Example input features for the model:
```python
features = [
    input_failures,           # Number of input validation failures
    screen_time_minutes,      # Time on current screen in minutes
    screen_visits,            # Number of visits to this screen
    touch_events_per_minute,  # Touch event frequency
    idle_time_minutes,        # Time without interaction
    # Add up to 10 features total
]
```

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

### Behavior detection not triggering
- Ensure behavior detection is enabled: `setBehaviorDetectionEnabled(true)`
- Check that you're calling `enableBehaviorTracking()` in your activities
- Verify thresholds are appropriate for your use case
- Check logcat for behavior tracking events

### Input validation tracking not working
- Ensure you're using the `trackValidation()` extension function
- Verify the validator function is returning proper error messages
- Check that behavior detection is enabled

## License

[Add your license here]

## Contributing

[Add contributing guidelines here]

## Support

For issues, questions, or contributions, please [create an issue](your-repo-url/issues).
