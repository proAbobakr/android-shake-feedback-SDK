package com.feedbacksdk

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import com.feedbacksdk.theme.FeedbackThemeConfig
import java.lang.ref.WeakReference

/**
 * Main SDK class for managing feedback collection through shake and screenshot detection
 */
class FeedbackSDK private constructor() {

    private var shakeDetector: ShakeDetector? = null
    private var screenshotDetector: ScreenshotDetector? = null
    private var feedbackListener: FeedbackListener? = null
    private var activityRef: WeakReference<FragmentActivity>? = null
    private var themeConfig: FeedbackThemeConfig = FeedbackThemeConfig.Default
    private var isShakeEnabled = true
    private var isScreenshotEnabled = true
    private var isInitialized = false
    private var useComposeUI = true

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
     * @param themeConfig Optional theme configuration for the feedback form (defaults to Material 3 theme)
     * @param useComposeUI Whether to use Compose UI (true) or legacy XML UI (false). Defaults to true.
     */
    fun initialize(
        activity: FragmentActivity,
        listener: FeedbackListener? = null,
        themeConfig: FeedbackThemeConfig = FeedbackThemeConfig.Default,
        useComposeUI: Boolean = true
    ) {
        if (isInitialized) {
            Log.w(TAG, "SDK already initialized")
            return
        }

        this.activityRef = WeakReference(activity)
        this.feedbackListener = listener
        this.themeConfig = themeConfig
        this.useComposeUI = useComposeUI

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

        isInitialized = true
        Log.d(TAG, "SDK initialized successfully")
    }

    /**
     * Start monitoring for shake and screenshot events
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
    }

    /**
     * Stop monitoring for shake and screenshot events
     */
    fun stop() {
        shakeDetector?.stop()
        screenshotDetector?.stop()
        Log.d(TAG, "Detection stopped")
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
     * Manually show the feedback form
     */
    fun showFeedbackForm(triggerSource: String = "manual") {
        activityRef?.get()?.let { activity ->
            if (!activity.isFinishing && !activity.isDestroyed) {
                if (useComposeUI) {
                    val dialog = FeedbackFormComposeDialog.newInstance(triggerSource, themeConfig)
                    feedbackListener?.let { listener ->
                        dialog.setFeedbackListener(listener)
                    }
                    dialog.show(activity.supportFragmentManager, "FeedbackComposeDialog")
                } else {
                    val dialog = FeedbackFormDialog.newInstance(triggerSource)
                    feedbackListener?.let { listener ->
                        dialog.setFeedbackListener(listener)
                    }
                    dialog.show(activity.supportFragmentManager, "FeedbackDialog")
                }
            }
        } ?: run {
            Log.e(TAG, "Activity reference is null or destroyed")
        }
    }

    /**
     * Update the theme configuration
     * This will apply to new dialogs shown after this call
     */
    fun setThemeConfig(config: FeedbackThemeConfig) {
        this.themeConfig = config
        Log.d(TAG, "Theme configuration updated")
    }

    /**
     * Get the current theme configuration
     */
    fun getThemeConfig(): FeedbackThemeConfig {
        return themeConfig
    }

    /**
     * Update the activity reference (useful for activity lifecycle changes)
     */
    fun updateActivity(activity: FragmentActivity) {
        this.activityRef = WeakReference(activity)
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
        feedbackListener = null
        activityRef = null
        isInitialized = false
        Log.d(TAG, "SDK destroyed")
    }
}
