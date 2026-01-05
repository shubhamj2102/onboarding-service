package com.Nexustart.onboarding_service.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "pulse_responses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PulseResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // The actual text provided by the candidate
    @Column(columnDefinition = "TEXT", nullable = false)
    private String answerText;

    // Link to the specific question being answered
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "question_id", nullable = false)
    private PulseQuestion pulseQuestion;

    // The result from your Apache OpenNLP analysis ("POSITIVE", "NEGATIVE", "NEUTRAL")
    private String detectedEmotion;

    // The probability/confidence score from the AI (optional, but good for analytics)
    private Double confidenceScore;

    // Linking to the User who gave the feedback
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    // FIX: Prevents "Lazy Loading" errors and hides sensitive user data from the JSON output
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "pulseResponses"})
    private User user;

    // Automatically records when the pulse was submitted
    @CreationTimestamp
    private LocalDateTime submittedAt;

    // Helper field to store which project the user was in at the time of the pulse
    private String projectId;
}