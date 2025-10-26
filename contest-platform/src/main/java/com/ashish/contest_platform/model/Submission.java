package com.ashish.contest_platform.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

import com.ashish.contest_platform.model.enums.SubmissionStatus;

@Entity
@Table(name = "submission")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id")
    private Problem problem;

    @Enumerated(EnumType.STRING)
    private SubmissionStatus status; // PENDING, RUNNING, ACCEPTED, WRONG_ANSWER, etc.

    private String language; // "cpp", "java", "python3", etc.

    @Column(length = 5000)
    private String sourceCode;

    @Column(length = 1000)
    private String output; // captured output from Judge0 or your Docker judge

    private Double executionTime; // in seconds

    private LocalDateTime submittedAt;
}
