package com.feedbackapi.service;

import com.feedbackapi.model.Feedback;
import com.feedbackapi.model.FeedbackRequest;
import com.feedbackapi.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service layer for feedback operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    /**
     * Save new feedback from Android SDK
     */
    @Transactional
    public Feedback saveFeedback(FeedbackRequest request) {
        log.info("Saving feedback: type={}, triggerSource={}", request.getType(), request.getTriggerSource());

        Feedback feedback = new Feedback();
        feedback.setType(request.getType());
        feedback.setMessage(request.getMessage());
        feedback.setEmail(request.getEmail());
        feedback.setTriggerSource(request.getTriggerSource());
        feedback.setTimestamp(request.getTimestamp());
        feedback.setDeviceInfo(request.getDeviceInfo());
        feedback.setAppVersion(request.getAppVersion());

        Feedback saved = feedbackRepository.save(feedback);
        log.info("Feedback saved successfully with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Get all feedback
     */
    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Get feedback by ID
     */
    public Optional<Feedback> getFeedbackById(Long id) {
        return feedbackRepository.findById(id);
    }

    /**
     * Get feedback by type
     */
    public List<Feedback> getFeedbackByType(String type) {
        return feedbackRepository.findByTypeOrderByCreatedAtDesc(type);
    }

    /**
     * Get feedback by trigger source
     */
    public List<Feedback> getFeedbackByTriggerSource(String triggerSource) {
        return feedbackRepository.findByTriggerSourceOrderByCreatedAtDesc(triggerSource);
    }

    /**
     * Get recent feedback (last 7 days)
     */
    public List<Feedback> getRecentFeedback() {
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        return feedbackRepository.findByCreatedAtAfterOrderByCreatedAtDesc(weekAgo);
    }

    /**
     * Get feedback statistics
     */
    public Map<String, Object> getFeedbackStats() {
        Map<String, Object> stats = new HashMap<>();

        // Total count
        long totalCount = feedbackRepository.count();
        stats.put("total", totalCount);

        // Count by type
        Map<String, Long> byType = new HashMap<>();
        List<Object[]> typeStats = feedbackRepository.countByType();
        for (Object[] stat : typeStats) {
            byType.put((String) stat[0], (Long) stat[1]);
        }
        stats.put("byType", byType);

        // Count by trigger source
        Map<String, Long> byTriggerSource = new HashMap<>();
        List<Object[]> triggerStats = feedbackRepository.countByTriggerSource();
        for (Object[] stat : triggerStats) {
            byTriggerSource.put((String) stat[0], (Long) stat[1]);
        }
        stats.put("byTriggerSource", byTriggerSource);

        return stats;
    }

    /**
     * Delete feedback by ID
     */
    @Transactional
    public boolean deleteFeedback(Long id) {
        if (feedbackRepository.existsById(id)) {
            feedbackRepository.deleteById(id);
            log.info("Feedback deleted: ID={}", id);
            return true;
        }
        return false;
    }
}
