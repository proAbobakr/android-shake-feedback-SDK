package com.feedbacksdk.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.feedbacksdk.FeedbackData
import com.feedbacksdk.FeedbackListener
import com.feedbacksdk.FeedbackSDK
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity(), FeedbackListener {

    private lateinit var feedbackSDK: FeedbackSDK

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Request necessary permissions
        requestPermissions()

        // Initialize Feedback SDK
        initializeFeedbackSDK()

        // Setup manual feedback button
        findViewById<MaterialButton>(R.id.btnManualFeedback).setOnClickListener {
            feedbackSDK.showFeedbackForm("manual")
        }
    }

    private fun initializeFeedbackSDK() {
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(this, this)

        // Optional: Customize timeout durations
        // feedbackSDK.setScreenTimeoutDuration(120_000) // 2 minutes (default)
        // feedbackSDK.setFieldFocusTimeoutDuration(30_000) // 30 seconds (default)

        // Optional: Enable/disable specific detection methods
        // feedbackSDK.setShakeEnabled(true)
        // feedbackSDK.setScreenshotEnabled(true)
        // feedbackSDK.setScreenTimeoutEnabled(true)
        // feedbackSDK.setFieldFocusTimeoutEnabled(true)

        feedbackSDK.start()

        Toast.makeText(
            this,
            "Feedback SDK initialized!\n" +
            "• Shake device\n" +
            "• Take screenshot\n" +
            "• Stay on screen 2+ min\n" +
            "• Focus on field 30+ sec",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun requestPermissions() {
        val permissions = mutableListOf<String>()

        // For Android 13+ (API 33+), we need READ_MEDIA_IMAGES
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            // For older versions, use READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), PERMISSION_REQUEST_CODE)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permissions granted! Screenshot detection enabled.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission denied. Screenshot detection may not work.", Toast.LENGTH_LONG).show()
            }
        }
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

    // FeedbackListener implementation
    override fun onFeedbackSubmitted(feedback: FeedbackData) {
        // Handle feedback submission
        val message = """
            Feedback Submitted!
            Type: ${feedback.type}
            Source: ${feedback.triggerSource}
            Message: ${feedback.message}
            Email: ${feedback.email ?: "Not provided"}
        """.trimIndent()

        Toast.makeText(this, "Feedback submitted successfully!", Toast.LENGTH_SHORT).show()

        // Here you would typically send the feedback to your backend server
        println(message)
    }

    override fun onFeedbackCancelled() {
        Toast.makeText(this, "Feedback cancelled", Toast.LENGTH_SHORT).show()
    }
}
