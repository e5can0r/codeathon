package com.ashish.contest_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionResponse {

    private Long submissionId;    // Database ID of the submission
    private String status;        // Current status: RUNNING, ACCEPTED, etc.
    private String stdout;        // Output from execution (optional)
    private String stderr;        // Error output (optional)
    private String compileOutput; // Compilation output (optional)
    private Double time;          // Execution time in seconds
    private String message;       // Optional error or feedback message
}
