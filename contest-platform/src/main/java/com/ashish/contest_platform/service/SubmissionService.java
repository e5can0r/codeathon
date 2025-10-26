package com.ashish.contest_platform.service;

import com.ashish.contest_platform.model.*;
import com.ashish.contest_platform.model.enums.SubmissionStatus;
import com.ashish.contest_platform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.ashish.contest_platform.dto.judge0.Judge0Request;
import com.ashish.contest_platform.dto.judge0.Judge0Response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final TestCaseRepository testCaseRepository;

    // Judge0 API base URL (you can self-host Judge0 CE and change this)
    @Value("${judge0.api.url}")
    private String JUDGE0_API_URL;

    private final WebClient webClient = WebClient.create();

    /**
     * Step 1: Create new submission and mark it as PENDING.
     */
    public Submission createSubmission(Long userId, Long problemId, String language, String sourceCode) {
        User user = userRepository.findById(userId).orElseThrow();
        Problem problem = problemRepository.findById(problemId).orElseThrow();

        Submission submission = Submission.builder()
                .user(user)
                .problem(problem)
                .language(language)
                .sourceCode(sourceCode)
                .status(SubmissionStatus.PENDING)
                .submittedAt(LocalDateTime.now())
                .build();

        Submission saved = submissionRepository.save(submission);

        // Process asynchronously (non-blocking)
        processSubmissionAsync(saved.getId());

        return saved;
    }

    /**
     * Step 2: Asynchronously send submission to Judge0 and update result.
     */
    @Async
    public CompletableFuture<Void> processSubmissionAsync(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId).orElseThrow();
        submission.setStatus(SubmissionStatus.RUNNING);
        submissionRepository.save(submission);

        Problem problem = submission.getProblem();
        List<TestCase> testCases = testCaseRepository.findByProblem(problem);

        boolean allPassed = true;

        try {
            for (TestCase tc : testCases) {
                boolean result = runJudge0AndCompare(submission, tc);
                if (!result) {
                    allPassed = false;
                    break;
                }
            }

            submission.setStatus(allPassed ? SubmissionStatus.ACCEPTED : SubmissionStatus.WRONG_ANSWER);
        } catch (Exception e) {
            submission.setStatus(SubmissionStatus.RUNTIME_ERROR);
        }

        submissionRepository.save(submission);
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Step 3: Call Judge0 API for a single test case.
     */
    private boolean runJudge0AndCompare(Submission submission, TestCase tc) {
        String languageId = getJudge0LanguageId(submission.getLanguage()); // map cpp → 54, java → 62, etc.

        // Build request body
        var requestBody = new Judge0Request(
                submission.getSourceCode(),
                tc.getInputData(),
                tc.getExpectedOutput(),
                languageId
        );

        // Call Judge0
        Judge0Response response = webClient.post()
                .uri(JUDGE0_API_URL + "/submissions?base64_encoded=false&wait=true")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Judge0Response.class)
                .block();

        // Compare output
        return response != null && "Accepted".equalsIgnoreCase(response.getStatus().getDescription());
    }

    /**
     * Step 4: Map human language to Judge0 languageId.
     * (You can extend this later.)
     */
    private String getJudge0LanguageId(String language) {
        return switch (language.toLowerCase()) {
            case "cpp" -> "54";
            case "java" -> "62";
            case "python" -> "71";
            default -> "62"; // default Java
        };
    }

    /**
     * Step 5: Fetch submission by ID (used for polling in frontend)
     */
    public Submission getSubmission(Long id) {
        return submissionRepository.findById(id).orElseThrow();
    }
}
