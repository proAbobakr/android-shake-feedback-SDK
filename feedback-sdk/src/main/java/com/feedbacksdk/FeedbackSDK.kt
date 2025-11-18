package com.feedbacksdk

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.fragment.app.FragmentActivity
import java.lang.ref.WeakReference

/**
 * Main SDK class for managing feedback collection through shake and screenshot detection
 */
class FeedbackSDK private constructor() {

    private var shakeDetector: ShakeDetector? = null
    private var screenshotDetector: ScreenshotDetector? = null
    private var feedbackListener: FeedbackListener? = null
    private var activityRef: WeakReference<FragmentActivity>? = null
    private var isShakeEnabled = true
    private var isScreenshotEnabled = true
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
            setOnScreenshotListener { screenshotUri ->
                if (isScreenshotEnabled) {
                    Log.d(TAG, "Screenshot detected: $screenshotUri")
                    showFeedbackForm("screenshot", screenshotUri)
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
    fun showFeedbackForm(triggerSource: String = "manual", screenshotUri: Uri? = null) {
        activityRef?.get()?.let { activity ->
            if (!activity.isFinishing && !activity.isDestroyed) {
                val dialog = FeedbackFormDialog.newInstance(triggerSource, screenshotUri)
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
