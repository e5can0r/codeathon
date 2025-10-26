package com.ashish.contest_platform.service;

import com.ashish.contest_platform.model.Submission;
import com.ashish.contest_platform.model.User;
import com.ashish.contest_platform.model.enums.SubmissionStatus;
import com.ashish.contest_platform.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final SubmissionRepository submissionRepository;

    public List<Map<String, Object>> getLeaderboard(Long contestId) {
        // Fetch all submissions for this contest
        List<Submission> submissions = submissionRepository.findByProblemContestId(contestId);

        // Count accepted submissions per user
       Map<User, Long> userAcceptedCount = submissions.stream()
        .filter(sub -> sub.getStatus() == SubmissionStatus.ACCEPTED)
        .collect(Collectors.groupingBy(Submission::getUser, Collectors.counting()));


        // Sort and map to a simple List<Map<String,Object>> for frontend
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
