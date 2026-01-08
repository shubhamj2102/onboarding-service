package com.Nexustart.pulse_service.request;

import com.Nexustart.pulse_service.enums.Emotion;
import com.Nexustart.pulse_service.enums.QuestionType;
import com.Nexustart.pulse_service.enums.UserStatus;
import lombok.Data;

import java.util.Map;

@Data
public class AddQuestionRequest {
    private String text;
    private QuestionType questionType;
    private UserStatus targetStatus;
    private Integer sequenceOrder;

    // The Admin sends: {"Excellent": "POSITIVE", "Bad": "NEGATIVE"}
    private Map<String, Emotion> optionEmotionMap;
}
