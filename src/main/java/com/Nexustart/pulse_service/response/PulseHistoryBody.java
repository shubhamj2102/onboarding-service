package com.Nexustart.pulse_service.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PulseHistoryBody {
    private String id;
    private String questionText;
    private String answerText;
    private LocalDateTime submittedAt;
    // Optional: Only include this if you want to show
    // the user how the system categorized their response
    private String moodLabel;
}