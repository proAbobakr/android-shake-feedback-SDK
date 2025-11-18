package com.feedbackapi.controller;

import com.feedbackapi.model.Feedback;
import com.feedbackapi.model.FeedbackRequest;
import com.feedbackapi.model.FeedbackResponse;
import com.feedbackapi.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API Controller for receiving feedback from Android SDK
 */
@RestController
@RequestMapping("/api/v1/feedback")
@RequiredArgsConstructor
@Slf4j
public class FeedbackApiController {

    private final FeedbackService feedbackService;

    /**
     * Submit feedback from Android SDK
     * POST /api/v1/feedback
     */
    @PostMapping
    public ResponseEntity<FeedbackResponse> submitFeedback(@Valid @RequestBody FeedbackRequest request) {
        try {
            log.info("Received feedback submission: {}", request);
            Feedback saved = feedbackService.saveFeedback(request);

            FeedbackResponse response = new FeedbackResponse(
                true,
                "Feedback received successfully",
                saved.getId()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error saving feedback", e);
            FeedbackResponse errorResponse = new FeedbackResponse(
                false,
                "Error saving feedback: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get all feedback (for testing/debugging)
     * GET /api/v1/feedback
     */
    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String triggerSource
    ) {
        List<Feedback> feedbacks;

        if (type != null && !type.isEmpty()) {
            feedbacks = feedbackService.getFeedbackByType(type);
        } else if (triggerSource != null && !triggerSource.isEmpty()) {
            feedbacks = feedbackService.getFeedbackByTriggerSource(triggerSource);
        } else {
            feedbacks = feedbackService.getAllFeedback();
        }

        return ResponseEntity.ok(feedbacks);
    }

    /**
     * Get feedback by ID
     * GET /api/v1/feedback/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Feedback> getFeedbackById(@PathVariable Long id) {
        return feedbackService.getFeedbackById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get feedback statistics
     * GET /api/v1/feedback/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(feedbackService.getFeedbackStats());
    }

    /**
     * Health check endpoint
     * GET /api/v1/feedback/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Feedback API",
            "version", "1.0.0"
        ));
    }
}
