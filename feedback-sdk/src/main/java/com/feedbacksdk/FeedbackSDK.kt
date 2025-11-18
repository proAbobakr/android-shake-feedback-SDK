package com.feedbacksdk

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import java.lang.ref.WeakReference

/**
 * Main SDK class for managing feedback collection through:
 * - Shake detection
 * - Screenshot detection
 * - Screen timeout detection (when user is stuck on screen for 2+ minutes)
 * - Field focus timeout detection (when user is stuck on a field for 30+ seconds)
 */
class FeedbackSDK private constructor() {

    private var shakeDetector: ShakeDetector? = null
    private var screenshotDetector: ScreenshotDetector? = null
    private var screenTimeoutDetector: ScreenTimeoutDetector? = null
    private var fieldFocusTimeoutDetector: FieldFocusTimeoutDetector? = null
    private var feedbackListener: FeedbackListener? = null
    private var activityRef: WeakReference<FragmentActivity>? = null
    private var isShakeEnabled = true
    private var isScreenshotEnabled = true
    private var isScreenTimeoutEnabled = true
    private var isFieldFocusTimeoutEnabled = true
    private var isInitialized = false

    companion object {
        private const val TAG = "FeedbackSDK"

        @Volatile
        private var instance: FeedbackSDK? = null

        /**
         * Get singleton instance of FeedbackSDK
         */
        fun getInstance(): FeedbackSDK {
            return instance ?: synchronized(this) {
                instance ?: FeedbackSDK().also { instance = it }
            }
        }
    }

    /**
     * Initialize the SDK with an activity context
     *
     * @param activity The FragmentActivity to use for displaying dialogs
     * @param listener Callback listener for feedback events
     */
    fun initialize(activity: FragmentActivity, listener: FeedbackListener? = null) {
        if (isInitialized) {
            Log.w(TAG, "SDK already initialized")
            return
        }

        this.activityRef = WeakReference(activity)
        this.feedbackListener = listener

        // Initialize shake detector
        shakeDetector = ShakeDetector(activity).apply {
            setOnShakeListener {
                if (isShakeEnabled) {
                    Log.d(TAG, "Shake detected")
                    showFeedbackForm("shake")
                }
            }
        }

        // Initialize screenshot detector
        screenshotDetector = ScreenshotDetector(activity).apply {
            setOnScreenshotListener {
                if (isScreenshotEnabled) {
                    Log.d(TAG, "Screenshot detected")
                    showFeedbackForm("screenshot")
                }
            }
        }

        // Initialize screen timeout detector
        screenTimeoutDetector = ScreenTimeoutDetector(activity).apply {
            setOnScreenTimeoutListener { duration ->
                if (isScreenTimeoutEnabled) {
                    Log.d(TAG, "Screen timeout detected after ${duration}ms")
                    showTimeoutPrompt(TimeoutPromptDialog.TYPE_SCREEN)
                }
            }
        }

        // Initialize field focus timeout detector
        fieldFocusTimeoutDetector = FieldFocusTimeoutDetector().apply {
            setOnFieldFocusTimeoutListener { view, duration ->
                if (isFieldFocusTimeoutEnabled) {
                    Log.d(TAG, "Field focus timeout detected after ${duration}ms")
                    showTimeoutPrompt(TimeoutPromptDialog.TYPE_FIELD)
                }
            }
        }

        isInitialized = true
        Log.d(TAG, "SDK initialized successfully")
    }

    /**
     * Start monitoring for shake, screenshot, and timeout events
     */
    fun start() {
        if (!isInitialized) {
            Log.e(TAG, "SDK not initialized. Call initialize() first.")
            return
        }

        if (isShakeEnabled) {
            shakeDetector?.start()
            Log.d(TAG, "Shake detection started")
        }

        if (isScreenshotEnabled) {
            screenshotDetector?.start()
            Log.d(TAG, "Screenshot detection started")
        }

        if (isScreenTimeoutEnabled) {
            screenTimeoutDetector?.start()
            Log.d(TAG, "Screen timeout detection started")
        }

        // Note: Field focus timeout is monitored on specific fields, not globally started
        Log.d(TAG, "Field focus timeout detection enabled: $isFieldFocusTimeoutEnabled")
    }

    /**
     * Stop monitoring for all events
     */
    fun stop() {
        shakeDetector?.stop()
        screenshotDetector?.stop()
        screenTimeoutDetector?.stop()
        fieldFocusTimeoutDetector?.stop()
        Log.d(TAG, "All detection stopped")
    }

    /**
     * Enable or disable shake detection
     */
    fun setShakeEnabled(enabled: Boolean) {
        isShakeEnabled = enabled
        if (!enabled) {
            shakeDetector?.stop()
        } else if (isInitialized) {
            shakeDetector?.start()
        }
        Log.d(TAG, "Shake detection ${if (enabled) "enabled" else "disabled"}")
    }

    /**
     * Enable or disable screenshot detection
     */
    fun setScreenshotEnabled(enabled: Boolean) {
        isScreenshotEnabled = enabled
        if (!enabled) {
            screenshotDetector?.stop()
        } else if (isInitialized) {
            screenshotDetector?.start()
        }
        Log.d(TAG, "Screenshot detection ${if (enabled) "enabled" else "disabled"}")
    }

    /**
     * Enable or disable screen timeout detection
     */
    fun setScreenTimeoutEnabled(enabled: Boolean) {
        isScreenTimeoutEnabled = enabled
        if (!enabled) {
            screenTimeoutDetector?.stop()
        } else if (isInitialized) {
            screenTimeoutDetector?.start()
        }
        Log.d(TAG, "Screen timeout detection ${if (enabled) "enabled" else "disabled"}")
    }

    /**
     * Enable or disable field focus timeout detection
     */
    fun setFieldFocusTimeoutEnabled(enabled: Boolean) {
        isFieldFocusTimeoutEnabled = enabled
        if (!enabled) {
            fieldFocusTimeoutDetector?.stop()
        }
        Log.d(TAG, "Field focus timeout detection ${if (enabled) "enabled" else "disabled"}")
    }

    /**
     * Set custom screen timeout duration (default: 2 minutes)
     * @param millis Timeout duration in milliseconds
     */
    fun setScreenTimeoutDuration(millis: Long) {
        screenTimeoutDetector?.timeoutMillis = millis
        Log.d(TAG, "Screen timeout duration set to ${millis}ms")
    }

    /**
     * Set custom field focus timeout duration (default: 30 seconds)
     * @param millis Timeout duration in milliseconds
     */
    fun setFieldFocusTimeoutDuration(millis: Long) {
        fieldFocusTimeoutDetector?.timeoutMillis = millis
        Log.d(TAG, "Field focus timeout duration set to ${millis}ms")
    }

    /**
     * Get the field focus timeout detector for manual field monitoring
     * Use this to call monitorField(editText) on specific input fields
     */
    fun getFieldFocusTimeoutDetector(): FieldFocusTimeoutDetector? {
        return fieldFocusTimeoutDetector
    }

    /**
     * Manually show the feedback form
     */
    fun showFeedbackForm(triggerSource: String = "manual") {
        activityRef?.get()?.let { activity ->
            if (!activity.isFinishing && !activity.isDestroyed) {
                val dialog = FeedbackFormDialog.newInstance(triggerSource)
                feedbackListener?.let { listener ->
                    dialog.setFeedbackListener(listener)
                }
                dialog.show(activity.supportFragmentManager, "FeedbackDialog")
            }
        } ?: run {
            Log.e(TAG, "Activity reference is null or destroyed")
        }
    }

    /**
     * Show the timeout prompt dialog
     * @param timeoutType The type of timeout (screen or field)
     */
    private fun showTimeoutPrompt(timeoutType: String) {
        activityRef?.get()?.let { activity ->
            if (!activity.isFinishing && !activity.isDestroyed) {
                val dialog = TimeoutPromptDialog.newInstance(timeoutType)
                dialog.setOnActionSelectedListener(object : TimeoutPromptDialog.OnActionSelectedListener {
                    override fun onSendFeedback() {
                        Log.d(TAG, "User chose to send feedback from timeout prompt")
                        showFeedbackForm("timeout_$timeoutType")
                    }

                    override fun onReportIssue() {
                        Log.d(TAG, "User chose to report issue from timeout prompt")
                        showFeedbackForm("timeout_issue")
                    }

                    override fun onTakeScreenshot() {
                        Log.d(TAG, "User chose to take screenshot from timeout prompt")
                        // Show feedback form with screenshot trigger
                        showFeedbackForm("timeout_screenshot")
                    }

                    override fun onDismiss() {
                        Log.d(TAG, "User dismissed timeout prompt")
                    }
                })
                dialog.show(activity.supportFragmentManager, "TimeoutPromptDialog")
            }
        } ?: run {
            Log.e(TAG, "Activity reference is null or destroyed")
        }
    }

    /**
     * Update the activity reference (useful for activity lifecycle changes)
     */
    fun updateActivity(activity: FragmentActivity) {
        this.activityRef = WeakReference(activity)
        screenTimeoutDetector?.updateActivity(activity)
    }

    /**
     * Set or update the feedback listener
     */
    fun setFeedbackListener(listener: FeedbackListener) {
        this.feedbackListener = listener
    }

    /**
     * Clean up resources
     */
    fun destroy() {
        stop()
        shakeDetector = null
        screenshotDetector = null
        screenTimeoutDetector?.destroy()
        screenTimeoutDetector = null
        fieldFocusTimeoutDetector?.destroy()
        fieldFocusTimeoutDetector = null
        feedbackListener = null
        activityRef = null
        isInitialized = false
        Log.d(TAG, "SDK destroyed")
    }
}
