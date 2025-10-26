package com.ashish.contest_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemSummaryDTO {
    private Long id;
    private String title;
    private String description;
    private String difficulty;
    private Integer totalTestCases;
}
