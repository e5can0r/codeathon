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
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Simple Code Judge Service (No Docker Required)
 * Executes user code directly on the system
 * WARNING: Use only for testing/development
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SimpleJudgeService {

    private final SubmissionRepository submissionRepository;
    
    private static final int TIMEOUT_SECONDS = 5;
    
    /**
     * Process submission asynchronously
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
            int passedCount = 0;
            
            // Run code against all test cases
            for (TestCase testCase : testCases) {
                ExecutionResult result = executeCode(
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
     * Execute code locally
     */
    private ExecutionResult executeCode(String sourceCode, String language, String input) {
        String uniqueId = UUID.randomUUID().toString();
        Path tempDir = null;
        
        try {
            // Create temporary directory for this execution
            tempDir = Files.createTempDirectory("judge-" + uniqueId);
            
            // Write source code to file
            String fileName;
            String[] executeCmd;
            
            switch (language.toLowerCase()) {
                case "java":
                    fileName = "Solution.java";
                    Path javaFile = tempDir.resolve(fileName);
                    Files.writeString(javaFile, sourceCode);
                    
                    // Compile Java
                    ProcessResult compileResult = runProcess(
                        new String[]{"javac", javaFile.toString()},
                        tempDir,
                        ""
                    );
                    
                    if (compileResult.exitCode != 0) {
                        return new ExecutionResult(
                            SubmissionStatus.COMPILATION_ERROR,
                            compileResult.stderr,
                            0.0
                        );
                    }
                    
                    executeCmd = new String[]{"java", "-cp", tempDir.toString(), "Solution"};
                    break;
                    
                case "python":
                case "python3":
                    fileName = "solution.py";
                    Path pythonFile = tempDir.resolve(fileName);
                    Files.writeString(pythonFile, sourceCode);
                    executeCmd = new String[]{"python", pythonFile.toString()};
                    break;
                    
                case "javascript":
                case "js":
                    fileName = "solution.js";
                    Path jsFile = tempDir.resolve(fileName);
                    Files.writeString(jsFile, sourceCode);
                    executeCmd = new String[]{"node", jsFile.toString()};
                    break;
                    
                case "cpp":
                case "c++":
                    fileName = "solution.cpp";
                    Path cppFile = tempDir.resolve(fileName);
                    Files.writeString(cppFile, sourceCode);
                    Path cppExe = tempDir.resolve("solution.exe");
                    
                    // Compile C++
                    ProcessResult cppCompileResult = runProcess(
                        new String[]{"g++", cppFile.toString(), "-o", cppExe.toString()},
                        tempDir,
                        ""
                    );
                    
                    if (cppCompileResult.exitCode != 0) {
                        return new ExecutionResult(
                            SubmissionStatus.COMPILATION_ERROR,
                            cppCompileResult.stderr,
                            0.0
                        );
                    }
                    
                    executeCmd = new String[]{cppExe.toString()};
                    break;
                    
                default:
                    return new ExecutionResult(
                        SubmissionStatus.COMPILATION_ERROR,
                        "Unsupported language: " + language,
                        0.0
                    );
            }
            
            // Execute the code with input
            log.info("Executing {} with input: {}", language, input);
            long startTime = System.currentTimeMillis();
            ProcessResult execResult = runProcess(executeCmd, tempDir, input);
            long endTime = System.currentTimeMillis();
            double executionTime = (endTime - startTime) / 1000.0;
            log.info("Execution completed. Exit code: {}, stdout: {}, stderr: {}", 
                execResult.exitCode, execResult.stdout, execResult.stderr);
            
            // Check for timeout
            if (executionTime > TIMEOUT_SECONDS) {
                return new ExecutionResult(
                    SubmissionStatus.TIME_LIMIT_EXCEEDED,
                    "Time limit exceeded",
                    (double) TIMEOUT_SECONDS
                );
            }
            
            // Check exit code
            if (execResult.exitCode != 0) {
                String errorMsg = execResult.stderr.isEmpty() ? 
                    "Runtime error (exit code: " + execResult.exitCode + ")" : 
                    execResult.stderr;
                log.error("Execution failed: {}", errorMsg);
                return new ExecutionResult(
                    SubmissionStatus.RUNTIME_ERROR,
                    errorMsg,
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
     * Run a process with input
     */
    private ProcessResult runProcess(String[] command, Path workDir, String stdin) throws IOException {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(workDir.toFile());
            pb.redirectErrorStream(false);
            
            Process process = pb.start();
            
            // Write stdin
            if (stdin != null && !stdin.isEmpty()) {
                try (OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream())) {
                    writer.write(stdin);
                    if (!stdin.endsWith("\n")) {
                        writer.write("\n");
                    }
                    writer.flush();
                } catch (IOException e) {
                    log.error("Failed to write stdin: {}", e.getMessage());
                }
            }
            
            // Close stdin to signal EOF
            process.getOutputStream().close();
            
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
