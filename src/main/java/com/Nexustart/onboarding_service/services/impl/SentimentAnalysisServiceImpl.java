package com.Nexustart.onboarding_service.services.impl;

import com.Nexustart.onboarding_service.enums.Emotion;
import com.Nexustart.onboarding_service.services.SentimentAnalysisService;
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;
import edu.stanford.nlp.util.CoreMap;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.Properties;

@Service
public class SentimentAnalysisServiceImpl implements SentimentAnalysisService {

    private StanfordCoreNLP pipeline;

    @PostConstruct
    public void init() {
        // Setup properties for the pipeline
        Properties props = new Properties();
        // We only need tokenize, ssplit (sentence split), parse, and sentiment
        props.setProperty("annotators", "tokenize, ssplit, parse, sentiment");
        this.pipeline = new StanfordCoreNLP(props);
    }

    @Override
    public Emotion analyzeEmotion(String text) {
        if (text == null || text.isBlank()) return Emotion.NEUTRAL;

        Annotation annotation = pipeline.process(text);

        // CoreNLP analyzes sentence by sentence. We'll take the sentiment
        // of the longest sentence (usually the most descriptive).
        String mainSentiment = "NEUTRAL";
        int longestCharacterCount = 0;

        for (CoreMap sentence : annotation.get(CoreAnnotations.SentencesAnnotation.class)) {
            String sentiment = sentence.get(SentimentCoreAnnotations.SentimentClass.class);
            String sentenceText = sentence.toString();

            if (sentenceText.length() > longestCharacterCount) {
                mainSentiment = sentiment;
                longestCharacterCount = sentenceText.length();
            }
        }

        // CoreNLP returns: Very Positive, Positive, Neutral, Negative, Very Negative
        // We normalize them to your 3 categories:
        return normalizeSentiment(mainSentiment);
    }

    private Emotion normalizeSentiment(String stanfordSentiment) {
        // We convert Stanford's labels to a clean UPPER_SNAKE_CASE format
        return switch (stanfordSentiment) {
            case "Very positive" -> Emotion.VERY_POSITIVE;
            case "Positive" -> Emotion.POSITIVE;
            case "Negative" -> Emotion.NEGATIVE;
            case "Very negative" -> Emotion.VERY_NEGATIVE;
            default -> Emotion.NEUTRAL;
        };
    }
}