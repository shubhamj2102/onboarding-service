package com.Nexustart.pulse_service.services.impl;

import com.Nexustart.pulse_service.entities.PulseQuestion;
import com.Nexustart.pulse_service.entities.PulseResponse;
import com.Nexustart.pulse_service.entities.User;
import com.Nexustart.pulse_service.enums.Emotion;
import com.Nexustart.pulse_service.enums.QuestionType;
import com.Nexustart.pulse_service.enums.UserStatus;
import com.Nexustart.pulse_service.repository.PulseQuestionRepository;
import com.Nexustart.pulse_service.repository.PulseRepository;
import com.Nexustart.pulse_service.repository.UserRepository;
import com.Nexustart.pulse_service.request.AddQuestionRequest;
import com.Nexustart.pulse_service.request.SubmitPulseRequest;
import com.Nexustart.pulse_service.response.PulseHistoryBody;
import com.Nexustart.pulse_service.response.PulseQuestionResponseBody;
import com.Nexustart.pulse_service.services.PulseService;
import com.Nexustart.pulse_service.services.SentimentAnalysisService;
import org.apache.commons.lang3.StringUtils;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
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

        // 1. Calculate the current Friday Reset Time (Option B logic)
        LocalDateTime resetTime = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.FRIDAY))
                .atStartOfDay();

        Emotion emotion = determineEmotion(answer, questionType, question);

        // 3. Check for an existing answer in the current weekly cycle
        Optional<PulseResponse> existingResponse = pulseRepository
                .findByUserIdAndPulseQuestionIdAndSubmittedAtAfter(userId, question.getId(), resetTime);

        User user = userRepository.findById(userId).orElseThrow(() -> new BadRequestException("User not found"));

        PulseResponse response;
        if (existingResponse.isPresent()) {
            // UPDATE: User is changing their answer for this week
            response = existingResponse.get();
            response.setAnswerText(answer);
            response.setDetectedEmotion(emotion.name());
            // If your determineEmotion logic returns a score, set it here too
             response.setConfidenceScore(emotion.getSentimentPercentage());
            response.setSubmittedAt(LocalDateTime.now()); // Update time to 'now'
        } else {
            // CREATE: First time answering this week
            response = mapRequestToEntity(user, answer, emotion, question);
        }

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
    public List<PulseHistoryBody> getUserPulseHistory(String userId) {
        return pulseRepository.findByUserIdOrderBySubmittedAtDesc(userId)
                .stream()
                .map(response -> PulseHistoryBody.builder()
                        .id(response.getId())
                        .questionText(response.getPulseQuestion().getText())
                        .answerText(response.getAnswerText())
                        .submittedAt(response.getSubmittedAt())
                        .build())
                .toList();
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
    public List<PulseQuestionResponseBody> getQuestionsForUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 1. Calculate the 'Reset Time' (The most recent Friday at 00:00:00)
        // If today is Friday, it returns today's midnight.
        // If today is Monday, it returns last Friday's midnight.
        LocalDateTime resetTime = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.FRIDAY))
                .atStartOfDay();

        // 2. Fetch all active questions matching the user's current onboarding status
        List<PulseQuestion> statusSpecificQuestions = pulseQuestionRepository
                .findByTargetStatusAndIsActiveTrueOrderBySequenceOrderAsc(user.getStatus());

        // 3. Find IDs of questions this user has already answered since the last Friday reset
        Set<String> answeredThisCycleIds = pulseRepository.findByUserIdAndSubmittedAtAfter(userId, resetTime)
                .stream()
                .map(response -> response.getPulseQuestion().getId())
                .collect(Collectors.toSet());

        // 4. Return only the questions that haven't been answered in this current Friday-to-Friday window
        return statusSpecificQuestions.stream()
                .filter(q -> !answeredThisCycleIds.contains(q.getId()))
                .map(this::convertToDTO) // Convert here
                .toList();
    }

    private PulseQuestionResponseBody convertToDTO(PulseQuestion question) {
        PulseQuestionResponseBody dto = new PulseQuestionResponseBody();
        dto.setId(question.getId());
        dto.setText(question.getText());
        dto.setQuestionType(question.getQuestionType());

        // Only extract the text keys for MCQ options, hide the Emotion values
        if (question.getQuestionType() == QuestionType.MCQ && question.getOptionEmotionMap() != null) {
            dto.setOptions(question.getOptionEmotionMap().keySet().stream().toList());
        }

        return dto;
    }

    @Override
    public List<PulseQuestionResponseBody> getAllQuestions(QuestionType questionType, UserStatus targetStatus, Boolean isQuestionActive) {
        // If all filters are null, return everything
        if (questionType == null && targetStatus == null && isQuestionActive == null) {
            return pulseQuestionRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
        }
        // Otherwise, use a custom repository method or a Specification
        var questions=pulseQuestionRepository.findWithFilters(questionType, targetStatus, isQuestionActive);
        return questions.stream().map(this::convertToDTO).collect(Collectors.toList());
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
