package com.ashish.contest_platform.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "test_case")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000)
    private String inputData;

    @Column(length = 1000)
    private String expectedOutput;

    private boolean isPublic; // true if visible in problem statement

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id")
    private Problem problem;
}
