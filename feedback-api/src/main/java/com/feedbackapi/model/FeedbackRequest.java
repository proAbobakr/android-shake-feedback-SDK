package com.feedbackapi.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for receiving feedback from Android SDK
 * Matches the FeedbackData structure from the Android SDK
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackRequest {

    @NotBlank(message = "Feedback type is required")
    private String type;

    @NotBlank(message = "Feedback message is required")
    private String message;

    private String email;

    @NotBlank(message = "Trigger source is required")
    private String triggerSource;

    @NotNull(message = "Timestamp is required")
    private Long timestamp;

    // Optional fields for additional context
    private String deviceInfo;
    private String appVersion;
}
