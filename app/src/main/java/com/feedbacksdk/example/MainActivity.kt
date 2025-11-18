package com.feedbacksdk.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.feedbacksdk.FeedbackData
import com.feedbacksdk.FeedbackListener
import com.feedbacksdk.FeedbackSDK

class MainActivity : ComponentActivity(), FeedbackListener {

    private lateinit var feedbackSDK: FeedbackSDK

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request necessary permissions
        requestPermissions()

        // Initialize Feedback SDK
        initializeFeedbackSDK()

        setContent {
            MaterialTheme {
                FeedbackSDKDemoScreen(
                    onShowFeedback = {
                        feedbackSDK.showFeedbackForm("manual")
                    }
                )
            }
        }
    }

    private fun initializeFeedbackSDK() {
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(this, this)
        feedbackSDK.start()

        Toast.makeText(
            this,
            "Feedback SDK initialized. Try shaking or taking a screenshot!",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun requestPermissions() {
        val permissions = mutableListOf<String>()

        // For Android 13+ (API 33+), we need READ_MEDIA_IMAGES
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            // For older versions, use READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissions.toTypedArray(),
                PERMISSION_REQUEST_CODE
            )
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
                Toast.makeText(
                    this,
                    "Permissions granted! Screenshot detection enabled.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Permission denied. Screenshot detection may not work.",
                    Toast.LENGTH_LONG
                ).show()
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
        val attachmentInfo = if (feedback.attachments.isNotEmpty()) {
            "\nAttachments: ${feedback.attachments.size} file(s)"
        } else {
            "\nAttachments: None"
        }

        val message = """
            Feedback Submitted!
            Type: ${feedback.type}
            Source: ${feedback.triggerSource}
            Message: ${feedback.message}
            Email: ${feedback.email ?: "Not provided"}$attachmentInfo
        """.trimIndent()

        Toast.makeText(this, "Feedback submitted successfully!", Toast.LENGTH_SHORT).show()

        // Here you would typically send the feedback to your backend server
        println(message)

        // Log attachment URIs
        feedback.attachments.forEachIndexed { index, uri ->
            println("Attachment ${index + 1}: $uri")
        }
    }

    override fun onFeedbackCancelled() {
        Toast.makeText(this, "Feedback cancelled", Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackSDKDemoScreen(onShowFeedback: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feedback SDK Demo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Icon(
                imageVector = Icons.Default.Feedback,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Android Feedback SDK",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "with Jetpack Compose & File Attachments",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Features",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    FeatureItem(
                        icon = Icons.Default.Vibration,
                        title = "Shake Detection",
                        description = "Shake your device to trigger feedback"
                    )

                    FeatureItem(
                        icon = Icons.Default.Screenshot,
                        title = "Screenshot Detection",
                        description = "Take a screenshot to trigger feedback with auto-suggestion"
                    )

                    FeatureItem(
                        icon = Icons.Default.Image,
                        title = "Image Attachments",
                        description = "Attach multiple images to your feedback"
                    )

                    FeatureItem(
                        icon = Icons.Default.AttachFile,
                        title = "File Attachments",
                        description = "Attach any type of file to your feedback"
                    )

                    FeatureItem(
                        icon = Icons.Default.AutoAwesome,
                        title = "Auto Screenshot Inclusion",
                        description = "Automatically suggest including detected screenshots"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onShowFeedback,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RateReview,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Show Feedback Form", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "How to Test",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }

                    Text(
                        text = "• Tap the button above to manually show the feedback form\n" +
                                "• Shake your device to trigger shake detection\n" +
                                "• Take a screenshot to trigger screenshot detection\n" +
                                "• When a screenshot is detected, you'll see a suggestion to include it\n" +
                                "• Use the attachment buttons to add images or files",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun FeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
