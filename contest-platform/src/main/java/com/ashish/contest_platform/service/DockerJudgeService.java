package com.ashish.contest_platform.service;

import com.ashish.contest_platform.model.Submission;
import com.ashish.contest_platform.model.TestCase;
import com.ashish.contest_platform.model.enums.SubmissionStatus;
import com.ashish.contest_platform.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Docker-based Code Judge Service
 * Executes user code inside Docker containers with resource limits
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DockerJudgeService {

    private final SubmissionRepository submissionRepository;
    
    private static final String DOCKER_IMAGE = "contest-judge:latest";
    private static final int TIMEOUT_SECONDS = 5;
    private static final String MEMORY_LIMIT = "256m";
    
    /**
     * Process submission asynchronously by running code in Docker
     */
    @Async
    public void processSubmission(Submission submission, List<TestCase> testCases) {
        try {
            log.info("Processing submission ID: {}", submission.getId());
            
            // Update status to RUNNING
            submission.setStatus(SubmissionStatus.RUNNING);
            submissionRepository.save(submission);
            
            boolean allTestsPassed = true;
            StringBuilder outputBuilder = new StringBuilder();
            
            // Run code against all test cases
            for (TestCase testCase : testCases) {
                ExecutionResult result = executeInDocker(
                    submission.getSourceCode(),
                    submission.getLanguage(),
                    testCase.getInputData()
                );
                
                if (result.status != SubmissionStatus.ACCEPTED) {
                    submission.setStatus(result.status);
                    submission.setOutput(result.output);
                    allTestsPassed = false;
                    break;
                }
                
                // Compare output with expected output
                String actualOutput = result.output.trim();
                String expectedOutput = testCase.getExpectedOutput().trim();
                
                if (!actualOutput.equals(expectedOutput)) {
                    submission.setStatus(SubmissionStatus.WRONG_ANSWER);
                    submission.setOutput("Expected: " + expectedOutput + "\nActual: " + actualOutput);
                    allTestsPassed = false;
                    break;
                }
                
                outputBuilder.append("Test Case ").append(testCase.getId()).append(": PASSED\n");
            }
            
            if (allTestsPassed) {
                submission.setStatus(SubmissionStatus.ACCEPTED);
                submission.setOutput(outputBuilder.toString());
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
     * Execute code in Docker container using ProcessBuilder
     */
    private ExecutionResult executeInDocker(String sourceCode, String language, String input) {
        String uniqueId = UUID.randomUUID().toString();
        Path tempDir = null;
        
        try {
            // Create temporary directory for this execution
            tempDir = Files.createTempDirectory("judge-" + uniqueId);
            
            // Write source code to file
            String fileName;
            String compileCmd = null;
            String executeCmd;
            
            switch (language.toLowerCase()) {
                case "java":
                    fileName = "Solution.java";
                    Path javaFile = tempDir.resolve(fileName);
                    Files.writeString(javaFile, sourceCode);
                    compileCmd = "javac Solution.java";
                    executeCmd = "java Solution";
                    break;
                    
                case "python", "python3":
                    fileName = "solution.py";
                    Path pythonFile = tempDir.resolve(fileName);
                    Files.writeString(pythonFile, sourceCode);
                    executeCmd = "python3 solution.py";
                    break;
                    
                default:
                    return new ExecutionResult(
                        SubmissionStatus.COMPILATION_ERROR,
                        "Unsupported language: " + language,
                        0.0
                    );
            }
            
            // Compile if needed (for Java)
            if (compileCmd != null) {
                ProcessResult compileResult = runDockerCommand(tempDir, compileCmd, "");
                if (compileResult.exitCode != 0) {
                    return new ExecutionResult(
                        SubmissionStatus.COMPILATION_ERROR,
                        compileResult.stderr,
                        0.0
                    );
                }
            }
            
            // Execute the code with input
            long startTime = System.currentTimeMillis();
            ProcessResult execResult = runDockerCommand(tempDir, executeCmd, input);
            long endTime = System.currentTimeMillis();
            double executionTime = (endTime - startTime) / 1000.0;
            
            // Check exit code
            if (execResult.exitCode == 124) {
                return new ExecutionResult(
                    SubmissionStatus.TIME_LIMIT_EXCEEDED,
                    "Time limit exceeded",
                    (double) TIMEOUT_SECONDS
                );
            } else if (execResult.exitCode != 0) {
                return new ExecutionResult(
                    SubmissionStatus.RUNTIME_ERROR,
                    execResult.stderr,
                    executionTime
                );
            }
            
            return new ExecutionResult(
                SubmissionStatus.ACCEPTED,
                execResult.stdout,
                executionTime
            );
            
        } catch (IOException e) {
            log.error("IO error during execution: {}", e.getMessage());
            return new ExecutionResult(
                SubmissionStatus.RUNTIME_ERROR,
                "IO Error: " + e.getMessage(),
                0.0
            );
        } finally {
            // Cleanup temporary directory
            if (tempDir != null) {
                try {
                    deleteDirectory(tempDir);
                } catch (IOException e) {
                    log.warn("Failed to delete temp directory: {}", tempDir);
                }
            }
        }
    }
    
    /**
     * Run command inside Docker container using ProcessBuilder
     */
    private ProcessResult runDockerCommand(Path workDir, String command, String stdin) throws IOException {
        try {
            // Build docker run command with resource limits
            // Pipe stdin through echo to handle input properly
            String fullCommand;
            if (stdin != null && !stdin.isEmpty()) {
                // Escape single quotes in stdin and use echo to pipe input
                String escapedStdin = stdin.replace("'", "'\\''" );
                fullCommand = "echo '" + escapedStdin + "' | timeout " + TIMEOUT_SECONDS + "s " + command;
            } else {
                fullCommand = "timeout " + TIMEOUT_SECONDS + "s " + command;
            }
            
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "run",
                "--rm",  // Remove container after execution
                "--network", "none",  // No network access
                "--memory", MEMORY_LIMIT,  // Memory limit
                "--cpus", "0.5",  // CPU limit
                "-v", workDir.toAbsolutePath() + ":/judge/workdir",  // Mount source code
                "-w", "/judge/workdir",
                DOCKER_IMAGE,
                "/bin/bash", "-c", fullCommand
            );
            
            pb.redirectErrorStream(false);
            Process process = pb.start();
            
            // Capture stdout and stderr
            String stdout = readStream(process.getInputStream());
            String stderr = readStream(process.getErrorStream());
            
            // Wait for process to complete (with timeout)
            boolean finished = process.waitFor(TIMEOUT_SECONDS + 2, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new ProcessResult(124, "", "Process timeout");
            }
            
            int exitCode = process.exitValue();
            return new ProcessResult(exitCode, stdout, stderr);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Execution interrupted", e);
        }
    }
    
    /**
     * Read all content from an InputStream
     */
    private String readStream(InputStream is) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }
    
    /**
     * Delete directory recursively
     */
    private void deleteDirectory(Path dir) throws IOException {
        Files.walk(dir)
            .sorted((a, b) -> b.compareTo(a))  // Delete children first
            .forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    log.warn("Failed to delete: {}", path);
                }
            });
    }
    
    // Helper classes
    private static class ExecutionResult {
        SubmissionStatus status;
        String output;
        Double executionTime;
        
        ExecutionResult(SubmissionStatus status, String output, Double executionTime) {
            this.status = status;
            this.output = output;
            this.executionTime = executionTime;
        }
    }
    
    private static class ProcessResult {
        int exitCode;
        String stdout;
        String stderr;
        
        ProcessResult(int exitCode, String stdout, String stderr) {
            this.exitCode = exitCode;
            this.stdout = stdout;
            this.stderr = stderr;
        }
    }
}
