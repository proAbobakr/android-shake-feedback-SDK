package com.feedbackapi.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for API responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {
    private boolean success;
    private String message;
    private Long feedbackId;

    public FeedbackResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
