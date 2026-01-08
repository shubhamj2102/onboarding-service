package com.Nexustart.pulse_service.services;

import com.Nexustart.pulse_service.enums.Emotion;

import java.io.IOException;

public interface SentimentAnalysisService {
    Emotion analyzeEmotion(String text) throws IOException;
}
