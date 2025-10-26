package com.ashish.contest_platform.service;

import com.ashish.contest_platform.dto.judge0.Judge0Request;
import com.ashish.contest_platform.dto.judge0.Judge0Response;
import com.ashish.contest_platform.model.Submission;
import com.ashish.contest_platform.model.TestCase;
import com.ashish.contest_platform.model.enums.SubmissionStatus;
import com.ashish.contest_platform.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class Judge0Service {

    private final SubmissionRepository submissionRepository;
    private final WebClient webClient;

    @Value("${judge0.api.url}")
    private String judge0ApiUrl;

    @Value("${judge0.api.key:}")
    private String judge0ApiKey; // optional if using RapidAPI
    
    // Language ID mapping
    private static final Map<String, String> LANGUAGE_IDS = new HashMap<>() {{
        put("python", "71");      // Python 3
        put("python3", "71");
        put("java", "62");        // Java
        put("javascript", "63");  // JavaScript (Node.js)
        put("js", "63");
        put("cpp", "54");         // C++
        put("c++", "54");
        put("c", "50");           // C
        put("go", "60");          // Go
    }};

    /**
     * Processes a submission asynchronously with all test cases
     */
    @Async
    public void processSubmission(Submission submission, List<TestCase> testCases) {
        try {
            log.info("Processing submission ID: {} with Judge0", submission.getId());
            
            // Update status to RUNNING
            submission.setStatus(SubmissionStatus.RUNNING);
            submissionRepository.save(submission);
            
            // Get language ID
            String languageId = LANGUAGE_IDS.get(submission.getLanguage().toLowerCase());
            if (languageId == null) {
                submission.setStatus(SubmissionStatus.COMPILATION_ERROR);
                submission.setOutput("Unsupported language: " + submission.getLanguage());
                submissionRepository.save(submission);
                return;
            }
            
            boolean allTestsPassed = true;
            StringBuilder outputBuilder = new StringBuilder();
            int passedCount = 0;
            
            // Run code against all test cases
            for (TestCase testCase : testCases) {
                Judge0Response result = executeTestCase(
                    submission.getSourceCode(),
                    testCase.getInputData(),
                    testCase.getExpectedOutput(),
                    languageId
                );
                
                if (result == null) {
                    submission.setStatus(SubmissionStatus.RUNTIME_ERROR);
                    submission.setOutput("Failed to get response from Judge0");
                    allTestsPassed = false;
                    break;
                }
                
                // Check status
                String statusDesc = result.getStatus() != null ? result.getStatus().getDescription() : "Unknown";
                
                if (!"Accepted".equalsIgnoreCase(statusDesc)) {
                    // Map Judge0 status to our status
                    if ("Wrong Answer".equalsIgnoreCase(statusDesc)) {
                        submission.setStatus(SubmissionStatus.WRONG_ANSWER);
                    } else if ("Time Limit Exceeded".equalsIgnoreCase(statusDesc)) {
                        submission.setStatus(SubmissionStatus.TIME_LIMIT_EXCEEDED);
                    } else if ("Compilation Error".equalsIgnoreCase(statusDesc)) {
                        submission.setStatus(SubmissionStatus.COMPILATION_ERROR);
                    } else {
                        submission.setStatus(SubmissionStatus.RUNTIME_ERROR);
                    }
                    
                    String output = result.getStdout() != null ? result.getStdout() : "";
                    String stderr = result.getStderr() != null ? result.getStderr() : "";
                    submission.setOutput("Expected: " + testCase.getExpectedOutput() + "\nActual: " + output + "\nError: " + stderr);
                    allTestsPassed = false;
                    break;
                }
                
                passedCount++;
                outputBuilder.append("Test Case ").append(testCase.getId()).append(": PASSED\n");
            }
            
            if (allTestsPassed) {
                submission.setStatus(SubmissionStatus.ACCEPTED);
                submission.setOutput(outputBuilder.toString() + "\nAll " + passedCount + " test cases passed!");
            }
            
            submissionRepository.save(submission);
            log.info("Submission {} finished with status: {}", submission.getId(), submission.getStatus());
            
        } catch (Exception e) {
            log.error("Error processing submission {}: {}", submission.getId(), e.getMessage(), e);
            submission.setStatus(SubmissionStatus.RUNTIME_ERROR);
            submission.setOutput("Internal error: " + e.getMessage());
            submissionRepository.save(submission);
        }
    }
    
    /**
     * Execute a single test case with Judge0
     */
    private Judge0Response executeTestCase(String sourceCode, String input, String expectedOutput, String languageId) {
        try {
            // Build Judge0 request DTO
            Judge0Request requestBody = new Judge0Request(
                    sourceCode,
                    input,
                    expectedOutput,
                    languageId
            );

            // Submit code to Judge0
            Judge0Response response = webClient.post()
                    .uri(judge0ApiUrl + "/submissions?base64_encoded=false&wait=false")
                    .header("X-RapidAPI-Key", judge0ApiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Judge0Response.class)
                    .block();

            if (response == null || response.getToken() == null) {
                log.error("Failed to create Judge0 submission");
                return null;
            }

            String token = response.getToken();

            // Poll Judge0 for result
            Judge0Response result = null;
            for (int i = 0; i < 10; i++) { // max 10 attempts (20 seconds)
                Thread.sleep(2000); // 2 sec between polls
                result = webClient.get()
                        .uri(judge0ApiUrl + "/submissions/" + token + "?base64_encoded=false")
                        .header("X-RapidAPI-Key", judge0ApiKey)
                        .retrieve()
                        .bodyToMono(Judge0Response.class)
                        .block();

                if (result != null && result.getStatus() != null
                        && !"In Queue".equalsIgnoreCase(result.getStatus().getDescription())
                        && !"Processing".equalsIgnoreCase(result.getStatus().getDescription())) {
                    break; // got final result
                }
            }

            return result;

        } catch (Exception e) {
            log.error("Error executing test case with Judge0: {}", e.getMessage(), e);
            return null;
        }
    }
}
