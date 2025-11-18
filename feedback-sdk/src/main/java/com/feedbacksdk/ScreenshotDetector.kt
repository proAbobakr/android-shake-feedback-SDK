package com.feedbacksdk

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log

/**
 * Detects when a screenshot is taken by monitoring the media store
 */
class ScreenshotDetector(private val context: Context) {

    private var contentObserver: ContentObserver? = null
    private var screenshotListener: ((Uri) -> Unit)? = null
    private var lastScreenshotTime: Long = 0

    companion object {
        private const val TAG = "ScreenshotDetector"
        private const val SCREENSHOT_TIME_THRESHOLD = 2000L // 2 seconds
    }

    /**
     * Start monitoring for screenshots
     */
    fun start() {
        if (contentObserver != null) {
            return
        }

        val handler = Handler(Looper.getMainLooper())
        contentObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                super.onChange(selfChange, uri)
                uri?.let {
                    checkForScreenshot(it)
                }
            }
        }

        // Register observer for external content (screenshots are usually saved here)
        context.contentResolver.registerContentObserver(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            true,
            contentObserver!!
        )
    }

    /**
     * Stop monitoring for screenshots
     */
    fun stop() {
        contentObserver?.let {
            context.contentResolver.unregisterContentObserver(it)
            contentObserver = null
        }
    }

    /**
     * Set listener to be notified when screenshot is detected
     * The listener receives the Uri of the detected screenshot
     */
    fun setOnScreenshotListener(listener: (Uri) -> Unit) {
        this.screenshotListener = listener
    }

    private fun checkForScreenshot(uri: Uri) {
        try {
            val currentTime = System.currentTimeMillis()

            // Prevent duplicate triggers
            if (currentTime - lastScreenshotTime < SCREENSHOT_TIME_THRESHOLD) {
                return
            }

            // Query the media store to check if this is a screenshot
            val projection = arrayOf(
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATA,
                MediaStore.Images.Media.DATE_ADDED
            )

            context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val displayNameIndex = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                    val dataIndex = cursor.getColumnIndex(MediaStore.Images.Media.DATA)
                    val dateAddedIndex = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)

                    if (displayNameIndex >= 0 && dataIndex >= 0) {
                        val displayName = cursor.getString(displayNameIndex)?.toLowerCase() ?: ""
                        val data = cursor.getString(dataIndex)?.toLowerCase() ?: ""
                        val dateAdded = if (dateAddedIndex >= 0) cursor.getLong(dateAddedIndex) * 1000 else 0L

                        // Check if this is a screenshot based on path or filename
                        val isScreenshot = displayName.contains("screenshot") ||
                                data.contains("/screenshots/") ||
                                data.contains("/screencapture/")

                        // Check if the image was added recently (within last 5 seconds)
                        val isRecent = dateAdded > 0 && (currentTime - dateAdded) < 5000

                        if (isScreenshot && isRecent) {
                            lastScreenshotTime = currentTime
                            screenshotListener?.invoke(uri)
                            Log.d(TAG, "Screenshot detected: $displayName (Uri: $uri)")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking for screenshot", e)
        }
    }
}
