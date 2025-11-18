package com.feedbacksdk

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.fragment.app.DialogFragment
import coil.compose.AsyncImage

/**
 * Dialog fragment that displays the feedback form using Jetpack Compose
 */
class FeedbackFormDialog : DialogFragment() {

    private var feedbackListener: FeedbackListener? = null
    private var triggerSource: String = "unknown"
    private var capturedScreenshotUri: Uri? = null

    companion object {
        private const val ARG_TRIGGER_SOURCE = "trigger_source"
        private const val ARG_SCREENSHOT_URI = "screenshot_uri"

        fun newInstance(
            triggerSource: String,
            screenshotUri: Uri? = null
        ): FeedbackFormDialog {
            return FeedbackFormDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_TRIGGER_SOURCE, triggerSource)
                    screenshotUri?.let { putParcelable(ARG_SCREENSHOT_URI, it) }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        triggerSource = arguments?.getString(ARG_TRIGGER_SOURCE) ?: "unknown"
        capturedScreenshotUri = arguments?.getParcelable(ARG_SCREENSHOT_URI)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_Dialog_NoActionBar_MinWidth)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme {
                    FeedbackFormContent(
                        triggerSource = triggerSource,
                        capturedScreenshot = capturedScreenshotUri,
                        onSubmit = { feedback ->
                            feedbackListener?.onFeedbackSubmitted(feedback)
                            dismiss()
                        },
                        onCancel = {
                            feedbackListener?.onFeedbackCancelled()
                            dismiss()
                        }
                    )
                }
            }
        }
    }

    fun setFeedbackListener(listener: FeedbackListener) {
        this.feedbackListener = listener
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackFormContent(
    triggerSource: String,
    capturedScreenshot: Uri?,
    onSubmit: (FeedbackData) -> Unit,
    onCancel: () -> Unit
) {
    var feedbackType by remember { mutableStateOf("Bug Report") }
    var feedbackMessage by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    val attachments = remember { mutableStateListOf<Uri>() }
    var showScreenshotSuggestion by remember { mutableStateOf(capturedScreenshot != null) }

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        attachments.addAll(uris)
    }

    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        attachments.addAll(uris)
    }

    val feedbackTypes = listOf("Bug Report", "Feature Request", "General Feedback", "Question")

    Dialog(onDismissRequest = onCancel) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Title
                Text(
                    text = "Send Feedback",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle
                Text(
                    text = "We'd love to hear from you! Please describe your issue or suggestion.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Screenshot suggestion banner
                if (showScreenshotSuggestion && capturedScreenshot != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Screenshot detected!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Include it with your feedback?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Row {
                                TextButton(
                                    onClick = { showScreenshotSuggestion = false }
                                ) {
                                    Text("No")
                                }
                                Button(
                                    onClick = {
                                        if (!attachments.contains(capturedScreenshot)) {
                                            attachments.add(0, capturedScreenshot)
                                        }
                                        showScreenshotSuggestion = false
                                    }
                                ) {
                                    Text("Yes")
                                }
                            }
                        }
                    }
                }

                // Feedback Type Dropdown
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = feedbackType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Feedback Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        feedbackTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    feedbackType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Feedback Message
                OutlinedTextField(
                    value = feedbackMessage,
                    onValueChange = {
                        feedbackMessage = it
                        showError = false
                    },
                    label = { Text("Describe your feedback") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    minLines = 4,
                    maxLines = 8,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Please enter your feedback") }
                    } else null
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Attachments Section
                Text(
                    text = "Attachments",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Attachment buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Images")
                    }

                    OutlinedButton(
                        onClick = {
                            filePickerLauncher.launch(arrayOf("*/*"))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Files")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Display attachments
                if (attachments.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(attachments.toList()) { uri ->
                            AttachmentItem(
                                uri = uri,
                                onRemove = { attachments.remove(uri) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onCancel) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (feedbackMessage.isBlank()) {
                                showError = true
                            } else {
                                val feedback = FeedbackData(
                                    type = feedbackType,
                                    message = feedbackMessage,
                                    email = email.ifBlank { null },
                                    triggerSource = triggerSource,
                                    timestamp = System.currentTimeMillis(),
                                    attachments = attachments.toList()
                                )
                                onSubmit(feedback)
                            }
                        }
                    ) {
                        Text("Submit")
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentItem(
    uri: Uri,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        AsyncImage(
            model = uri,
            contentDescription = "Attachment",
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop
        )

        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(24.dp)
                .background(
                    MaterialTheme.colorScheme.error,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = MaterialTheme.colorScheme.onError,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Data class representing submitted feedback
 */
data class FeedbackData(
    val type: String,
    val message: String,
    val email: String?,
    val triggerSource: String,
    val timestamp: Long,
    val attachments: List<Uri> = emptyList()
)

/**
 * Interface for handling feedback submission events
 */
interface FeedbackListener {
    fun onFeedbackSubmitted(feedback: FeedbackData)
    fun onFeedbackCancelled()
}
