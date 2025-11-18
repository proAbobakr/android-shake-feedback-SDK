package com.feedbackapi.repository;

import com.feedbackapi.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Feedback entity
 */
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    /**
     * Find all feedback ordered by creation date (newest first)
     */
    List<Feedback> findAllByOrderByCreatedAtDesc();

    /**
     * Find feedback by type
     */
    List<Feedback> findByTypeOrderByCreatedAtDesc(String type);

    /**
     * Find feedback by trigger source
     */
    List<Feedback> findByTriggerSourceOrderByCreatedAtDesc(String triggerSource);

    /**
     * Find feedback created after a certain date
     */
    List<Feedback> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime date);

    /**
     * Get count of feedback by type
     */
    @Query("SELECT f.type, COUNT(f) FROM Feedback f GROUP BY f.type")
    List<Object[]> countByType();

    /**
     * Get count of feedback by trigger source
     */
    @Query("SELECT f.triggerSource, COUNT(f) FROM Feedback f GROUP BY f.triggerSource")
    List<Object[]> countByTriggerSource();
}
