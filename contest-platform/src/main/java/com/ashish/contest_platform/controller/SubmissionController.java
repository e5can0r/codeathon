package com.ashish.contest_platform.controller;

import com.ashish.contest_platform.dto.SubmissionRequest;
import com.ashish.contest_platform.dto.SubmissionResponse;
import com.ashish.contest_platform.model.*;
import com.ashish.contest_platform.model.enums.SubmissionStatus;
import com.ashish.contest_platform.repository.ProblemRepository;
import com.ashish.contest_platform.repository.SubmissionRepository;
import com.ashish.contest_platform.repository.UserRepository;
import com.ashish.contest_platform.service.Judge0Service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final Judge0Service judge0Service;

    // ------------------- Create a new submission -------------------
@PostMapping
public ResponseEntity<SubmissionResponse> submitCode(@Valid @RequestBody SubmissionRequest request) {

    User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new RuntimeException("User not found"));

    Problem problem = problemRepository.findById(request.getProblemId())
            .orElseThrow(() -> new RuntimeException("Problem not found"));

    if (problem.getTestCases() == null || problem.getTestCases().isEmpty()) {
        return ResponseEntity.badRequest().body(null);
    }

    // Create new Submission
    Submission submission = Submission.builder()
            .user(user)
            .problem(problem)
            .sourceCode(request.getSourceCode())
            .language(request.getLanguageId())
            .status(SubmissionStatus.PENDING)
            .submittedAt(LocalDateTime.now())
            .build();

    submissionRepository.save(submission);

    // Start async processing with Judge0 (tests ALL test cases)
    judge0Service.processSubmission(submission, problem.getTestCases());

    // Return initial response
    SubmissionResponse response = new SubmissionResponse();
    response.setSubmissionId(submission.getId());
    response.setStatus(submission.getStatus().name());
    response.setMessage("Submission created and queued");

    return ResponseEntity.ok(response);
}


    // ------------------- Get submission status -------------------
    @GetMapping("/{id}")
    public ResponseEntity<SubmissionResponse> getSubmission(@PathVariable Long id) {

        Optional<Submission> submissionOpt = submissionRepository.findById(id);
        if (submissionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Submission submission = submissionOpt.get();

        SubmissionResponse response = new SubmissionResponse();
        response.setSubmissionId(submission.getId());
        response.setStatus(submission.getStatus().name());
        response.setStdout(submission.getOutput());
        response.setTime(submission.getExecutionTime());

        return ResponseEntity.ok(response);
    }
}
