package com.Nexustart.onboarding_service.controllers;

import com.Nexustart.onboarding_service.entities.PulseResponse;
import com.Nexustart.onboarding_service.request.SubmitPulseRequest;
import com.Nexustart.onboarding_service.services.PulseService;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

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
    public ResponseEntity<List<PulseResponse>> getMyHistory(
            @RequestHeader("x-user-id") String userId
    ) {
        return ResponseEntity.ok(pulseService.getUserPulseHistory(userId));
    }

}