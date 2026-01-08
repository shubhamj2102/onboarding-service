package com.Nexustart.pulse_service.services;

import com.Nexustart.pulse_service.enums.QuestionType;
import com.Nexustart.pulse_service.enums.UserStatus;
import com.Nexustart.pulse_service.request.AddQuestionRequest;
import com.Nexustart.pulse_service.request.SubmitPulseRequest;
import com.Nexustart.pulse_service.response.PulseHistoryBody;
import com.Nexustart.pulse_service.response.PulseQuestionResponseBody;

import java.io.IOException;
import java.util.List;

public interface PulseService {
    void savePulseResponse(String userId, SubmitPulseRequest submitPulseRequest) throws IOException;

    List<PulseHistoryBody> getUserPulseHistory(String userId);

    void notifyUsersForNewPulse();

    void addQuestion(AddQuestionRequest addQuestionRequest);

    List<PulseQuestionResponseBody> getQuestionsForUser(String userId);

    List<PulseQuestionResponseBody> getAllQuestions(QuestionType questionType, UserStatus targetStatus, Boolean isQuestionActive);

    void updateQuestion(String id, AddQuestionRequest updateRequest);

    void activateQuestion(String questionId);

    void deactivateQuestion(String questionId);
}
