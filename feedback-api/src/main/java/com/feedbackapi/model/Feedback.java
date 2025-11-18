package com.feedbackapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Entity class representing feedback submitted from Android SDK
 */
@Entity
@Table(name = "feedback")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false, length = 5000)
    private String message;

    @Column
    private String email;

    @Column(nullable = false)
    private String triggerSource;

    @Column(nullable = false)
    private Long timestamp;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private String deviceInfo;

    @Column
    private String appVersion;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        // Convert timestamp to LocalDateTime if provided
        if (timestamp != null && timestamp > 0) {
            createdAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()
            );
        }
    }
}
