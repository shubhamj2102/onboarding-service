package com.Nexustart.onboarding_service.controllers;



import com.Nexustart.onboarding_service.entities.PulseQuestion;
import com.Nexustart.onboarding_service.enums.QuestionType;
import com.Nexustart.onboarding_service.enums.UserStatus;
import com.Nexustart.onboarding_service.repository.PulseQuestionRepository;
import com.Nexustart.onboarding_service.request.AddQuestionRequest;
import com.Nexustart.onboarding_service.services.PulseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/pulses/questions")
public class AdminPulseController {

    @Autowired
    private PulseQuestionRepository questionRepository;

    @Autowired
    private PulseService pulseService;

    /**
     * Create a new question for the pulse bank
     */
    @PostMapping("/add")
    public ResponseEntity<String> addQuestion(@RequestBody AddQuestionRequest addQuestionRequest) {
        // Default to active if not specified
        pulseService.addQuestion(addQuestionRequest);
        return ResponseEntity.ok("Question is added successfully");
    }

    /**
     * Get all questions to show in the Admin Dashboard
     */
    @GetMapping
    public ResponseEntity<List<PulseQuestion>> getAllQuestions(
            @RequestParam(required = false) QuestionType questionType,
            @RequestParam(required = false) UserStatus targetStatus,
            @RequestParam(required = false) Boolean isQuestionActive) {

        List<PulseQuestion> pulseQuestions = pulseService.getAllQuestions(questionType, targetStatus, isQuestionActive);
        return ResponseEntity.ok(pulseQuestions);
    }

    /**
     * Deactivate a question (instead of deleting, so history is preserved)
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateQuestion(@PathVariable String questionId) {
        pulseService.deactivateQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Update an existing question
     * Uses PUT for a full update of the question details
     */
    @PutMapping("/{id}/update")
    public ResponseEntity<Void> updateQuestion(
            @PathVariable String id,
            @RequestBody AddQuestionRequest updateRequest) {

        pulseService.updateQuestion(id, updateRequest);
        return ResponseEntity.ok().build();
    }

    /**
     * Activate a question
     */
    @PatchMapping("/{questionId}/activate")
    public ResponseEntity<Void> activateQuestion(@PathVariable String questionId) {

        pulseService.activateQuestion(questionId);

        return ResponseEntity.ok().build();
    }

}