package com.ashish.contest_platform.service;

import com.ashish.contest_platform.model.*;
import com.ashish.contest_platform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContestService {

    private final ContestRepository contestRepository;
    private final SubmissionRepository submissionRepository;

    public Contest getContestDetails(Long contestId) {
        return contestRepository.findById(contestId).orElseThrow();
    }

    public List<Map<String, Object>> getLeaderboard(Long contestId) {
        Contest contest = contestRepository.findById(contestId).orElseThrow();

        List<Submission> submissions = contest.getProblems().stream()
                .flatMap(p -> submissionRepository.findByProblem(p).stream())
                .collect(Collectors.toList());

        // Group by user
        Map<User, Long> userAcceptedCount = submissions.stream()
                .filter(s -> s.getStatus() == com.ashish.contest_platform.model.enums.SubmissionStatus.ACCEPTED)
                .collect(Collectors.groupingBy(Submission::getUser, Collectors.counting()));

        // Sort descending
       return userAcceptedCount.entrySet().stream()
        .sorted(Map.Entry.<User, Long>comparingByValue().reversed())
        .map(entry -> {
            Map<String, Object> map = new HashMap<>();
            map.put("username", entry.getKey().getUsername());
            map.put("solved", entry.getValue());
            return map;
        })
        .toList();

    }
}
