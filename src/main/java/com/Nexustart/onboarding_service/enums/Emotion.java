package com.Nexustart.onboarding_service.enums;

import lombok.Getter;

@Getter
public enum Emotion {
    VERY_POSITIVE(5, "Very Positive"),
    POSITIVE(4, "Positive"),
    NEUTRAL(3, "Neutral"),
    NEGATIVE(2, "Negative"),
    VERY_NEGATIVE(1, "Very Negative");

    private final int weight;
    private final String label;

    Emotion(int weight, String label) {
        this.weight = weight;
        this.label = label;
    }

    // New helper method for percentage
    public double getSentimentPercentage() {
        return (this.weight / 5.0) * 100;
    }
}