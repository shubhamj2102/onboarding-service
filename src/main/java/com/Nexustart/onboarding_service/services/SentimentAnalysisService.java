package com.Nexustart.onboarding_service.services;

import com.Nexustart.onboarding_service.enums.Emotion;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface SentimentAnalysisService {
    Emotion analyzeEmotion(String text) throws IOException;
}
