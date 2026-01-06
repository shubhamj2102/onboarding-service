package com.Nexustart.onboarding_service.services.impl;

import com.Nexustart.onboarding_service.entities.PulseQuestion;
import com.Nexustart.onboarding_service.entities.PulseResponse;
import com.Nexustart.onboarding_service.entities.User;
import com.Nexustart.onboarding_service.enums.Emotion;
import com.Nexustart.onboarding_service.enums.QuestionType;
import com.Nexustart.onboarding_service.enums.UserStatus;
import com.Nexustart.onboarding_service.repository.PulseQuestionRepository;
import com.Nexustart.onboarding_service.repository.PulseRepository;
import com.Nexustart.onboarding_service.repository.UserRepository;
import com.Nexustart.onboarding_service.request.AddQuestionRequest;
import com.Nexustart.onboarding_service.request.SubmitPulseRequest;
import com.Nexustart.onboarding_service.services.PulseService;
import com.Nexustart.onboarding_service.services.SentimentAnalysisService;
import org.apache.commons.lang3.StringUtils;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PulseServiceImpl implements PulseService {


    @Autowired
    private SentimentAnalysisService sentimentService;

    @Autowired
    private PulseRepository pulseRepository;

    @Autowired
    private PulseQuestionRepository pulseQuestionRepository;

    @Autowired
    private UserRepository userRepository;

    private static PulseResponse mapRequestToEntity(User user, String answer, Emotion emotion, PulseQuestion question) {
        // 2. Create the response object
        PulseResponse response = new PulseResponse();
        response.setUser(user);
        response.setAnswerText(answer);
        response.setDetectedEmotion(emotion.getLabel()); // "POSITIVE", "NEGATIVE" or "NEUTRAL"
        response.setPulseQuestion(question);
        response.setConfidenceScore(emotion.getSentimentPercentage());
        return response;
    }

    @Override
    public void savePulseResponse(String userId, SubmitPulseRequest submitPulseRequest) throws IOException {

        String answer = submitPulseRequest.getAnswer();
        if (answer == null || answer.trim().isEmpty()) {
            throw new BadRequestException("Answer can be empty");
        }
        PulseQuestion question = pulseQuestionRepository.findById(submitPulseRequest.getQuestionId())
                .orElseThrow(() -> new BadRequestException("Question context not found"));
        var questionType=question.getQuestionType();

        Emotion emotion = determineEmotion(answer, questionType, question);

        User user = userRepository.findById(userId).orElseThrow(() -> new BadRequestException("User not found"));

        PulseResponse response = mapRequestToEntity(user, answer, emotion, question);

        // 3. Save to Postgres
        pulseRepository.save(response);

        // 4. If it's negative, maybe send an alert?
//        if ("NEGATIVE".equals(emotion)) {
//            triggerManagerAlert(userId, answerText);
//        }
    }

    private Emotion determineEmotion(String answer, QuestionType type, PulseQuestion question) throws IOException {
        if (type == QuestionType.OPEN_TEXT) {
            return sentimentService.analyzeEmotion(answer);
        }

        if (type == QuestionType.RATING) {
            validateRating(answer);
            return mapRatingToEmotion(Integer.parseInt(answer));
        }

        if (type == QuestionType.MCQ) {
            return question.getOptionEmotionMap().getOrDefault(answer, Emotion.NEUTRAL);
        }

        return Emotion.NEUTRAL;
    }

    private Emotion mapRatingToEmotion(int rating) {
        if (rating >= 9) {
            return Emotion.VERY_POSITIVE;
        } else if (rating >= 7) {
            return Emotion.POSITIVE;
        } else if (rating >= 5) {
            return Emotion.NEUTRAL;
        } else if (rating >= 3) {
            return Emotion.NEGATIVE;
        } else {
            return Emotion.VERY_NEGATIVE;
        }
    }

    private void validateRating(String value) throws BadRequestException {
        if (!StringUtils.isNumeric(value)) {
            throw new BadRequestException("The rating is invalid");
        }
        int num = Integer.parseInt(value);
        if (num < 1 || num > 10) {
            throw new BadRequestException("Rating must be between 1 and 10");
        }
    }

    /**
     * Retrieve the history of pulses for a specific user
     */
    @Override
    public List<PulseResponse> getUserPulseHistory(String userId) {
        // Uses the custom method we defined in PulseRepository
        return pulseRepository.findByUserIdOrderBySubmittedAtDesc(userId);
    }

    @Override
    public void notifyUsersForNewPulse() {
        // notify
        System.out.println("[Notification]: Hey user ! How are you today");
    }

    @Override
    public void addQuestion(AddQuestionRequest addQuestionRequest) {

        // Business Logic Validation: MCQ must have options
        if (QuestionType.MCQ.equals(addQuestionRequest.getQuestionType()) &&
                (addQuestionRequest.getOptionEmotionMap() == null || addQuestionRequest.getOptionEmotionMap().isEmpty())) {
            throw new IllegalArgumentException("MCQ questions must have at least one option mapping.");
        }
        var pulseQuestion = createPulseQuestionEntity(addQuestionRequest);
        pulseQuestionRepository.save(pulseQuestion);
    }

    private PulseQuestion createPulseQuestionEntity(AddQuestionRequest addQuestionRequest) {
        var pulseQuestion = new PulseQuestion();
        pulseQuestion.setQuestionType(addQuestionRequest.getQuestionType());
        pulseQuestion.setActive(true);
        pulseQuestion.setText(addQuestionRequest.getText());
        pulseQuestion.setTargetStatus(addQuestionRequest.getTargetStatus());
        pulseQuestion.setSequenceOrder(addQuestionRequest.getSequenceOrder());
        // Safety Check: Ensure we don't set a null Map
        if (QuestionType.MCQ.name().equals(addQuestionRequest.getQuestionType().name()) && addQuestionRequest.getOptionEmotionMap() != null) {
            pulseQuestion.setOptionEmotionMap(addQuestionRequest.getOptionEmotionMap());
        }
        return pulseQuestion;
    }

    @Override
    public List<PulseQuestion> getQuestionsForUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 1. Define the 7-day window
        // If answered within the last 7 days, it won't appear.
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        // 2. Get all questions matching the user's current status (JOINED, etc.)
        List<PulseQuestion> statusQuestions = pulseQuestionRepository
                .findByTargetStatusAndIsActiveTrueOrderBySequenceOrderAsc(user.getStatus());

        // 3. Get IDs of questions the user answered in the last 7 days
        Set<String> answeredRecentlyIds = pulseRepository.findByUserIdAndSubmittedAtAfter(userId, sevenDaysAgo)
                .stream()
                .map(r -> r.getPulseQuestion().getId())
                .collect(Collectors.toSet());

        // 4. Return all questions that haven't been answered in the last 7 days
        return statusQuestions.stream()
                .filter(q -> !answeredRecentlyIds.contains(q.getId()))
                .toList();
    }

    @Override
    public List<PulseQuestion> getAllQuestions(QuestionType questionType, UserStatus targetStatus, Boolean isQuestionActive) {
        // If all filters are null, return everything
        if (questionType == null && targetStatus == null && isQuestionActive == null) {
            return pulseQuestionRepository.findAll();
        }

        // Otherwise, use a custom repository method or a Specification
        return pulseQuestionRepository.findWithFilters(questionType, targetStatus, isQuestionActive);
    }

    @Override
    public void updateQuestion(String questionId, AddQuestionRequest updateRequest) {
        PulseQuestion existingQuestion = pulseQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        // 1. Update basic fields
        existingQuestion.setText(updateRequest.getText());
        existingQuestion.setQuestionType(updateRequest.getQuestionType());
        existingQuestion.setTargetStatus(updateRequest.getTargetStatus());
        existingQuestion.setSequenceOrder(updateRequest.getSequenceOrder());

        // 2. Handle the MCQ Options Map based on the NEW type
        if (QuestionType.MCQ.equals(updateRequest.getQuestionType())) {
            // If it's MCQ, update the map with new options
            if (updateRequest.getOptionEmotionMap() != null) {
                existingQuestion.getOptionEmotionMap().clear();
                existingQuestion.getOptionEmotionMap().putAll(updateRequest.getOptionEmotionMap());
            }
        } else {
            // IMPORTANT: If changing from MCQ to RATING/OPEN_TEXT,
            // clear the map so no old options remain in the DB.
            existingQuestion.getOptionEmotionMap().clear();
        }

         pulseQuestionRepository.save(existingQuestion);
    }

    @Override
    public void activateQuestion(String questionId) {
        setQuestionStatus(questionId,true);
    }

    @Override
    public void deactivateQuestion(String questionId) {
        setQuestionStatus(questionId,false);
    }

    private void setQuestionStatus(String id, boolean status) {
        PulseQuestion q = pulseQuestionRepository.findById(id).orElseThrow();
        q.setActive(status);
        pulseQuestionRepository.save(q);
    }
}
