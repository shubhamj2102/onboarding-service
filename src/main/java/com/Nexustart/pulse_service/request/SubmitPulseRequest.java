package com.Nexustart.pulse_service.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitPulseRequest {
    private String questionId;
    private String answer;
}
