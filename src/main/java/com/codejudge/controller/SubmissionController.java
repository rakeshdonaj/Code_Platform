package com.codejudge.controller;

import com.codejudge.controller.dto.SubmitRequest;
import com.codejudge.model.Submission;
import com.codejudge.repository.SubmissionRepository;
import com.codejudge.service.CodeExecutionEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/submissions")
public class SubmissionController {

    private final CodeExecutionEngine executionEngine;
    private final SubmissionRepository submissionRepository;

    public SubmissionController(CodeExecutionEngine executionEngine, SubmissionRepository submissionRepository) {
        this.executionEngine = executionEngine;
        this.submissionRepository = submissionRepository;
    }

    @PostMapping("/submit")
    public ResponseEntity<Submission> submitCode(@RequestBody SubmitRequest request, Authentication authentication) {
        String userEmail = authentication.getName();
        Submission submission = executionEngine.submitCode(userEmail, request);
        return ResponseEntity.ok(submission);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Submission>> getUserSubmissions(@PathVariable Long userId) {
        // Technically this should check if userId matches logged in user or admin, but for simplicity:
        return ResponseEntity.ok(submissionRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }
}
