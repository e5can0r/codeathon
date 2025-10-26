package com.ashish.contest_platform.dto.judge0;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Judge0Request {
    private String source_code;
    private String stdin;
    private String expected_output;
    private String language_id;
}
