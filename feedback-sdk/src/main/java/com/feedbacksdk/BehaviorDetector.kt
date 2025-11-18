package com.feedbacksdk

import android.app.Activity
import android.util.Log
import java.lang.ref.WeakReference

/**
 * Detects user behavior patterns that indicate frustration or blockers
 * Tracks input failures, screen time, and interaction patterns to identify when users need help
 */
class BehaviorDetector(activity: Activity) {

    private var activityRef: WeakReference<Activity> = WeakReference(activity)
    private var onBehaviorBlockerDetected: ((BlockerType, String) -> Unit)? = null

    // Tracking state
    private val screenTimeTracker = mutableMapOf<String, ScreenTimeData>()
    private val inputFailureTracker = mutableMapOf<String, InputFailureData>()
    private var currentScreen: String? = null
    private var currentScreenStartTime: Long = 0

    // Thresholds (configurable)
    private var longScreenTimeThreshold: Long = 120_000 // 2 minutes in milliseconds
    private var inputFailureThreshold: Int = 3 // Number of failures before triggering
    private var inputFailureTimeWindow: Long = 30_000 // 30 seconds

    // Flags to prevent repeated notifications
    private val notifiedScreens = mutableSetOf<String>()
    private val notifiedInputFields = mutableSetOf<String>()

    private var isEnabled = true

    companion object {
        private const val TAG = "BehaviorDetector"
    }

    /**
     * Data class to track screen time
     */
    private data class ScreenTimeData(
        var totalTime: Long = 0,
        var sessionStartTime: Long = System.currentTimeMillis(),
        var visits: Int = 0
    )

    /**
     * Data class to track input failures
     */
    private data class InputFailureData(
        var failureCount: Int = 0,
        var firstFailureTime: Long = System.currentTimeMillis(),
        var lastFailureTime: Long = System.currentTimeMillis()
    )

    /**
     * Types of behavior blockers that can be detected
     */
    enum class BlockerType {
        LONG_SCREEN_TIME,
        MULTIPLE_INPUT_FAILURES,
        REPEATED_SCREEN_VISITS,
        IDLE_TIME
    }

    /**
     * Set listener for when behavior blockers are detected
     */
    fun setOnBehaviorBlockerDetected(listener: (BlockerType, String) -> Unit) {
        this.onBehaviorBlockerDetected = listener
    }

    /**
     * Start tracking user behavior on a screen
     *
     * @param screenName Unique identifier for the screen (e.g., activity name, fragment tag)
     */
    fun startTrackingScreen(screenName: String) {
        if (!isEnabled) return

        currentScreen = screenName
        currentScreenStartTime = System.currentTimeMillis()

        // Initialize or update screen time data
        val screenData = screenTimeTracker.getOrPut(screenName) {
            ScreenTimeData()
        }
        screenData.visits++
        screenData.sessionStartTime = currentScreenStartTime

        Log.d(TAG, "Started tracking screen: $screenName (visit #${screenData.visits})")

        // Check for repeated visits (might indicate user is stuck)
        if (screenData.visits >= 5 && !notifiedScreens.contains("$screenName-visits")) {
            notifiedScreens.add("$screenName-visits")
            Log.d(TAG, "Detected repeated screen visits: $screenName")
            onBehaviorBlockerDetected?.invoke(
                BlockerType.REPEATED_SCREEN_VISITS,
                "You've visited this screen ${screenData.visits} times. Need help?"
            )
        }
    }

    /**
     * Stop tracking the current screen and calculate time spent
     */
    fun stopTrackingScreen() {
        if (!isEnabled || currentScreen == null) return

        val screenName = currentScreen ?: return
        val timeSpent = System.currentTimeMillis() - currentScreenStartTime

        screenTimeTracker[screenName]?.let { screenData ->
            screenData.totalTime += timeSpent

            Log.d(TAG, "Stopped tracking screen: $screenName (spent ${timeSpent}ms, total: ${screenData.totalTime}ms)")

            // Check for long screen time
            if (timeSpent >= longScreenTimeThreshold && !notifiedScreens.contains(screenName)) {
                notifiedScreens.add(screenName)
                val minutes = timeSpent / 60_000
                Log.d(TAG, "Detected long screen time on: $screenName")
                onBehaviorBlockerDetected?.invoke(
                    BlockerType.LONG_SCREEN_TIME,
                    "You've been on this screen for $minutes minutes. Having trouble?"
                )
            }
        }

        currentScreen = null
        currentScreenStartTime = 0
    }

    /**
     * Track an input validation failure
     *
     * @param inputFieldId Unique identifier for the input field
     * @param errorMessage The validation error message shown to user
     */
    fun trackInputFailure(inputFieldId: String, errorMessage: String = "") {
        if (!isEnabled) return

        val now = System.currentTimeMillis()
        val failureData = inputFailureTracker.getOrPut(inputFieldId) {
            InputFailureData()
        }

        // Reset counter if outside time window
        if (now - failureData.firstFailureTime > inputFailureTimeWindow) {
            failureData.failureCount = 1
            failureData.firstFailureTime = now
        } else {
            failureData.failureCount++
        }

        failureData.lastFailureTime = now

        Log.d(TAG, "Input failure tracked for '$inputFieldId': ${failureData.failureCount} failures")

        // Check if threshold exceeded
        if (failureData.failureCount >= inputFailureThreshold &&
            !notifiedInputFields.contains(inputFieldId)) {
            notifiedInputFields.add(inputFieldId)
            Log.d(TAG, "Detected multiple input failures for: $inputFieldId")
            onBehaviorBlockerDetected?.invoke(
                BlockerType.MULTIPLE_INPUT_FAILURES,
                "You've encountered ${failureData.failureCount} validation errors on this field. Need assistance?"
            )
        }
    }

    /**
     * Track successful input (can be used to reset failure counter)
     *
     * @param inputFieldId Unique identifier for the input field
     */
    fun trackInputSuccess(inputFieldId: String) {
        if (!isEnabled) return

        // Remove from failure tracking when user succeeds
        inputFailureTracker.remove(inputFieldId)
        notifiedInputFields.remove(inputFieldId)
        Log.d(TAG, "Input success for '$inputFieldId', cleared failure tracking")
    }

    /**
     * Manually trigger behavior analysis (useful for periodic checks)
     */
    fun analyzeCurrentBehavior() {
        if (!isEnabled || currentScreen == null) return

        val currentTime = System.currentTimeMillis()
        val currentSessionTime = currentTime - currentScreenStartTime

        // Check for idle time (user not interacting)
        if (currentSessionTime >= longScreenTimeThreshold) {
            Log.d(TAG, "User might be idle or stuck")
            // You could implement idle detection with touch event tracking
        }
    }

    /**
     * Configure the long screen time threshold
     *
     * @param milliseconds Time in milliseconds before triggering long screen time alert
     */
    fun setLongScreenTimeThreshold(milliseconds: Long) {
        this.longScreenTimeThreshold = milliseconds
        Log.d(TAG, "Long screen time threshold set to ${milliseconds}ms")
    }

    /**
     * Configure the input failure threshold
     *
     * @param count Number of failures before triggering alert
     */
    fun setInputFailureThreshold(count: Int) {
        this.inputFailureThreshold = count
        Log.d(TAG, "Input failure threshold set to $count")
    }

    /**
     * Configure the input failure time window
     *
     * @param milliseconds Time window in milliseconds for counting failures
     */
    fun setInputFailureTimeWindow(milliseconds: Long) {
        this.inputFailureTimeWindow = milliseconds
        Log.d(TAG, "Input failure time window set to ${milliseconds}ms")
    }

    /**
     * Enable or disable behavior detection
     */
    fun setEnabled(enabled: Boolean) {
        this.isEnabled = enabled
        Log.d(TAG, "Behavior detection ${if (enabled) "enabled" else "disabled"}")
    }

    /**
     * Get behavior insights for the current session
     */
    fun getBehaviorInsights(): BehaviorInsights {
        return BehaviorInsights(
            screenTimeData = screenTimeTracker.toMap(),
            inputFailureData = inputFailureTracker.toMap(),
            currentScreen = currentScreen,
            totalScreensVisited = screenTimeTracker.size,
            totalInputFailures = inputFailureTracker.values.sumOf { it.failureCount }
        )
    }

    /**
     * Reset all behavior tracking data
     */
    fun reset() {
        screenTimeTracker.clear()
        inputFailureTracker.clear()
        notifiedScreens.clear()
        notifiedInputFields.clear()
        currentScreen = null
        currentScreenStartTime = 0
        Log.d(TAG, "Behavior tracking data reset")
    }

    /**
     * Clean up resources
     */
    fun destroy() {
        reset()
        activityRef.clear()
        onBehaviorBlockerDetected = null
    }
}

/**
 * Data class containing behavior insights
 */
data class BehaviorInsights(
    val screenTimeData: Map<String, Any>,
    val inputFailureData: Map<String, Any>,
    val currentScreen: String?,
    val totalScreensVisited: Int,
    val totalInputFailures: Int
)
