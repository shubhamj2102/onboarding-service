package com.Nexustart.onboarding_service.services;

import com.Nexustart.onboarding_service.entities.PulseQuestion;
import com.Nexustart.onboarding_service.entities.PulseResponse;
import com.Nexustart.onboarding_service.enums.QuestionType;
import com.Nexustart.onboarding_service.enums.UserStatus;
import com.Nexustart.onboarding_service.request.AddQuestionRequest;
import com.Nexustart.onboarding_service.request.SubmitPulseRequest;
import org.apache.coyote.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface PulseService {
    void savePulseResponse(String userId, SubmitPulseRequest submitPulseRequest) throws IOException;

    List<PulseResponse> getUserPulseHistory(String userId);

    void notifyUsersForNewPulse();

    void addQuestion(AddQuestionRequest addQuestionRequest);

    List<PulseQuestion> getQuestionsForUser(String userId);

    List<PulseQuestion> getAllQuestions(QuestionType questionType, UserStatus targetStatus, Boolean isQuestionActive);

    void updateQuestion(String id, AddQuestionRequest updateRequest);

    void activateQuestion(String questionId);

    void deactivateQuestion(String questionId);
}
