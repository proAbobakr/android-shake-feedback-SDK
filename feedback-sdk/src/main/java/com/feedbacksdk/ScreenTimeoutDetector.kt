package com.feedbacksdk

import android.app.Activity
import android.os.Handler
import android.os.Looper
import java.lang.ref.WeakReference

/**
 * Detects when a user stays on the same screen for longer than a specified timeout period.
 * This can indicate the user is stuck or confused about how to proceed.
 *
 * Default timeout: 2 minutes (120,000 ms)
 */
class ScreenTimeoutDetector(activity: Activity) {

    private var activityRef: WeakReference<Activity> = WeakReference(activity)
    private val handler = Handler(Looper.getMainLooper())
    private var timeoutRunnable: Runnable? = null
    private var listener: OnScreenTimeoutListener? = null
    private var isRunning = false
    private var hasTriggered = false

    // Default timeout: 2 minutes
    var timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS
        set(value) {
            field = value
            if (isRunning) {
                restart()
            }
        }

    companion object {
        private const val TAG = "ScreenTimeoutDetector"
        const val DEFAULT_TIMEOUT_MILLIS = 120_000L // 2 minutes
    }

    /**
     * Listener interface for screen timeout events
     */
    interface OnScreenTimeoutListener {
        /**
         * Called when the user has stayed on the same screen for longer than the timeout period
         * @param durationMillis The actual duration the user has been on the screen
         */
        fun onScreenTimeout(durationMillis: Long)
    }

    /**
     * Set the listener for screen timeout events
     */
    fun setOnScreenTimeoutListener(listener: OnScreenTimeoutListener?) {
        this.listener = listener
    }

    /**
     * Start monitoring screen timeout
     */
    fun start() {
        if (isRunning) {
            return
        }

        isRunning = true
        hasTriggered = false

        // Schedule the timeout callback
        timeoutRunnable = Runnable {
            if (hasTriggered) return@Runnable

            hasTriggered = true
            android.util.Log.d(TAG, "Screen timeout triggered after $timeoutMillis ms")
            listener?.onScreenTimeout(timeoutMillis)
        }

        handler.postDelayed(timeoutRunnable!!, timeoutMillis)
        android.util.Log.d(TAG, "Screen timeout monitoring started (timeout: ${timeoutMillis}ms)")
    }

    /**
     * Stop monitoring screen timeout
     */
    fun stop() {
        if (!isRunning) {
            return
        }

        isRunning = false
        timeoutRunnable?.let {
            handler.removeCallbacks(it)
        }
        android.util.Log.d(TAG, "Screen timeout monitoring stopped")
    }

    /**
     * Reset the timeout timer (call this when user interacts with the screen meaningfully)
     */
    fun reset() {
        if (!isRunning) {
            return
        }

        hasTriggered = false
        timeoutRunnable?.let {
            handler.removeCallbacks(it)
            handler.postDelayed(it, timeoutMillis)
        }
        android.util.Log.d(TAG, "Screen timeout timer reset")
    }

    /**
     * Restart the detector (stops and starts again)
     */
    private fun restart() {
        stop()
        start()
    }

    /**
     * Update the activity reference
     */
    fun updateActivity(activity: Activity) {
        activityRef = WeakReference(activity)
        // Reset the timer when activity changes
        if (isRunning) {
            reset()
        }
    }

    /**
     * Clean up resources
     */
    fun destroy() {
        stop()
        listener = null
        activityRef.clear()
    }
}
