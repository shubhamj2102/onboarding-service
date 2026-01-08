package com.Nexustart.pulse_service.controllers;

import com.Nexustart.pulse_service.request.SubmitPulseRequest;
import com.Nexustart.pulse_service.response.PulseHistoryBody;
import com.Nexustart.pulse_service.response.PulseQuestionResponseBody;
import com.Nexustart.pulse_service.services.PulseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pulses")
public class PulseController {

    @Autowired
    private PulseService pulseService;

    /**
     * Submit a pulse response.
     * The Chatbot or Frontend sends: { "answer": "I am loving the project!" }
     */
    @PostMapping("/submit")
    public ResponseEntity<String> submitPulse(
            @RequestHeader("x-user-id") String userId,
            @RequestBody SubmitPulseRequest submitPulseRequest
            ) throws IOException {


        // The service will handle AI analysis and DB saving
        pulseService.savePulseResponse(userId, submitPulseRequest);

        return ResponseEntity.ok("Pulse submitted and analyzed successfully");
    }

    /**
     * Get all pulse history for the logged-in user.
     */
    @GetMapping("/my-history")
    public ResponseEntity<List<PulseHistoryBody>> getMyHistory(
            @RequestHeader("x-user-id") String userId
    ) {
        return ResponseEntity.ok(pulseService.getUserPulseHistory(userId));
    }

    @GetMapping("/questions")
    public ResponseEntity<List<PulseQuestionResponseBody>> getQuestionsForUser(@RequestHeader("x-user-id") String userId){
        var questionsForUser=pulseService.getQuestionsForUser(userId);
        return ResponseEntity.ok(questionsForUser);
    }

}