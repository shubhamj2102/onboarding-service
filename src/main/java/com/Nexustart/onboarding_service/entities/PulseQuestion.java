package com.Nexustart.onboarding_service.entities;

import com.Nexustart.onboarding_service.enums.Emotion;
import com.Nexustart.onboarding_service.enums.QuestionType;
import com.Nexustart.onboarding_service.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "pulse_questions")
@Getter
@Setter
public class PulseQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType questionType; // RATING, MCQ, or OPEN_TEXT

    @Enumerated(EnumType.STRING)
    private UserStatus targetStatus;

    private Integer sequenceOrder;

    private boolean isActive;

    // Used only if questionType is MCQ
    // @ElementCollection stores this as a separate table automatically
    @ElementCollection
    @CollectionTable(name = "question_option_emotions",
            joinColumns = @JoinColumn(name = "question_id"))
    @MapKeyColumn(name = "option_text") // The MCQ option (e.g., "I'm stuck")
    @Column(name = "emotion_value")    // Must be "POSITIVE", "NEUTRAL", or "NEGATIVE"
    @Enumerated(EnumType.STRING)
    private Map<String, Emotion> optionEmotionMap = new HashMap<>();
}