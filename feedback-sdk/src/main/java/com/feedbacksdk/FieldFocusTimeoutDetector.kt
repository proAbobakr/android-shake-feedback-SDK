package com.feedbacksdk

import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.EditText
import java.lang.ref.WeakReference

/**
 * Detects when a user focuses on a single input field for longer than a specified timeout period.
 * This can indicate the user is stuck or confused about what to enter.
 *
 * Default timeout: 30 seconds (30,000 ms)
 */
class FieldFocusTimeoutDetector {

    private val handler = Handler(Looper.getMainLooper())
    private var timeoutRunnable: Runnable? = null
    private var listener: OnFieldFocusTimeoutListener? = null
    private var currentFocusedView: WeakReference<View>? = null
    private var focusStartTime: Long = 0
    private var isMonitoring = false
    private var hasTriggered = false

    // Default timeout: 30 seconds
    var timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS

    companion object {
        private const val TAG = "FieldFocusTimeoutDetector"
        const val DEFAULT_TIMEOUT_MILLIS = 30_000L // 30 seconds
    }

    /**
     * Listener interface for field focus timeout events
     */
    interface OnFieldFocusTimeoutListener {
        /**
         * Called when the user has focused on the same field for longer than the timeout period
         * @param view The view that has been focused for too long
         * @param durationMillis The actual duration the field has been focused
         */
        fun onFieldFocusTimeout(view: View, durationMillis: Long)
    }

    /**
     * Set the listener for field focus timeout events
     */
    fun setOnFieldFocusTimeoutListener(listener: OnFieldFocusTimeoutListener?) {
        this.listener = listener
    }

    /**
     * Monitor an EditText field for focus timeout
     * Call this for each EditText you want to monitor
     */
    fun monitorField(editText: EditText) {
        editText.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                onFieldFocused(view)
            } else {
                onFieldUnfocused(view)
            }
        }
    }

    /**
     * Called when a field receives focus
     */
    private fun onFieldFocused(view: View) {
        // Cancel any existing timeout
        cancelTimeout()

        // Store the focused view and start time
        currentFocusedView = WeakReference(view)
        focusStartTime = System.currentTimeMillis()
        hasTriggered = false
        isMonitoring = true

        // Schedule the timeout callback
        timeoutRunnable = Runnable {
            if (hasTriggered) return@Runnable

            hasTriggered = true
            val duration = System.currentTimeMillis() - focusStartTime
            android.util.Log.d(TAG, "Field focus timeout triggered after $duration ms")

            currentFocusedView?.get()?.let { focusedView ->
                listener?.onFieldFocusTimeout(focusedView, duration)
            }
        }

        handler.postDelayed(timeoutRunnable!!, timeoutMillis)
        android.util.Log.d(TAG, "Started monitoring field focus (timeout: ${timeoutMillis}ms)")
    }

    /**
     * Called when a field loses focus
     */
    private fun onFieldUnfocused(view: View) {
        if (currentFocusedView?.get() == view) {
            val duration = System.currentTimeMillis() - focusStartTime
            android.util.Log.d(TAG, "Field unfocused after $duration ms")
            cancelTimeout()
        }
    }

    /**
     * Reset the timeout timer for the currently focused field
     * Call this when the user types or makes meaningful changes
     */
    fun resetTimeout() {
        if (!isMonitoring || hasTriggered) {
            return
        }

        timeoutRunnable?.let {
            handler.removeCallbacks(it)
            focusStartTime = System.currentTimeMillis()
            handler.postDelayed(it, timeoutMillis)
            android.util.Log.d(TAG, "Field focus timeout reset")
        }
    }

    /**
     * Cancel the current timeout monitoring
     */
    private fun cancelTimeout() {
        isMonitoring = false
        hasTriggered = false
        timeoutRunnable?.let {
            handler.removeCallbacks(it)
        }
        currentFocusedView?.clear()
        currentFocusedView = null
    }

    /**
     * Stop monitoring all fields
     */
    fun stop() {
        cancelTimeout()
        android.util.Log.d(TAG, "Field focus timeout monitoring stopped")
    }

    /**
     * Clean up resources
     */
    fun destroy() {
        stop()
        listener = null
    }
}
