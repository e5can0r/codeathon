package com.ashish.contest_platform.dto.judge0;

import lombok.Data;

@Data
public class Judge0Response {
    private int id;
    private String token;        // NEW: token for polling
    private String stdout;
    private String stderr;
    private double time;
    private Status status;
    private String compile_output; // optional
    private String message;        // optional

    @Data
    public static class Status {
        private int id;
        private String description; // e.g., "Accepted", "Wrong Answer"
    }
}
