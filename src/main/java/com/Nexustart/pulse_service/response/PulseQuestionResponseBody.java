package com.Nexustart.pulse_service.response;

import com.Nexustart.pulse_service.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PulseQuestionResponseBody {
    private String id;
    private String text;
    private QuestionType questionType;
    private List<String> options; // Only the keys from the map (e.g., "Yes", "No")
}
