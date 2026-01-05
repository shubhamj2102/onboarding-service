package com.Nexustart.onboarding_service.request;

import com.Nexustart.onboarding_service.enums.QuestionType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitPulseRequest {
    private String questionId;
    private String answer;
}
