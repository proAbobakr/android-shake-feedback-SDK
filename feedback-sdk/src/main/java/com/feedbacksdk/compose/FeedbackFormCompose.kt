package com.feedbacksdk.compose

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.feedbacksdk.FeedbackData
import com.feedbacksdk.FeedbackListener
import com.feedbacksdk.theme.FeedbackTheme
import com.feedbacksdk.theme.FeedbackThemeConfig

/**
 * Material 3 Compose-based Feedback Form Dialog
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackFormDialog(
    triggerSource: String = "unknown",
    themeConfig: FeedbackThemeConfig = FeedbackThemeConfig.Default,
    onDismiss: () -> Unit,
    onFeedbackSubmitted: (FeedbackData) -> Unit,
    onFeedbackCancelled: () -> Unit
) {
    var feedbackType by remember { mutableStateOf("Bug Report") }
    var feedbackText by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var feedbackTypeExpanded by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    val feedbackTypes = listOf(
        "Bug Report",
        "Feature Request",
        "General Feedback",
        "Question",
        "Other"
    )

    Dialog(
        onDismissRequest = {
            onFeedbackCancelled()
            onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        FeedbackTheme(config = themeConfig) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title
                    Text(
                        text = "Send Feedback",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Subtitle
                    Text(
                        text = "We'd love to hear from you! Please describe your issue or suggestion.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Feedback Type Dropdown
                    ExposedDropdownMenuBox(
                        expanded = feedbackTypeExpanded,
                        onExpandedChange = { feedbackTypeExpanded = !feedbackTypeExpanded }
                    ) {
                        OutlinedTextField(
                            value = feedbackType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Feedback Type") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = feedbackTypeExpanded)
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = feedbackTypeExpanded,
                            onDismissRequest = { feedbackTypeExpanded = false }
                        ) {
                            feedbackTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        feedbackType = type
                                        feedbackTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Feedback Text
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = {
                            feedbackText = it
                            if (showError && it.isNotBlank()) {
                                showError = false
                            }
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

                    // Email (Optional)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                onFeedbackCancelled()
                                onDismiss()
                            }
                        ) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (feedbackText.isBlank()) {
                                    showError = true
                                    return@Button
                                }

                                val feedback = FeedbackData(
                                    type = feedbackType,
                                    message = feedbackText,
                                    email = email.ifBlank { null },
                                    triggerSource = triggerSource,
                                    timestamp = System.currentTimeMillis()
                                )
                                onFeedbackSubmitted(feedback)
                                onDismiss()
                            }
                        ) {
                            Text("Submit")
                        }
                    }
                }
            }
        }
    }
}
