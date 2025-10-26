package com.ashish.contest_platform.controller;

import com.ashish.contest_platform.dto.ContestResponseDTO;
import com.ashish.contest_platform.dto.LeaderboardEntryDTO;
import com.ashish.contest_platform.dto.ProblemSummaryDTO;
import com.ashish.contest_platform.model.Contest;
import com.ashish.contest_platform.model.Problem;
import com.ashish.contest_platform.model.Submission;
import com.ashish.contest_platform.model.User;
import com.ashish.contest_platform.repository.ContestRepository;
import com.ashish.contest_platform.repository.SubmissionRepository;
import com.ashish.contest_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contests")
@RequiredArgsConstructor
public class ContestController {

    private final ContestRepository contestRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    // ------------------- Get all contests -------------------
    @GetMapping
    public ResponseEntity<List<ContestResponseDTO>> getAllContests() {
        List<Contest> contests = contestRepository.findAll();
        List<ContestResponseDTO> response = contests.stream()
            .map(this::mapToContestResponseDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // ------------------- Get contest details -------------------
    @GetMapping("/{contestId}")
    public ResponseEntity<ContestResponseDTO> getContest(@PathVariable Long contestId) {
        Optional<Contest> contestOpt = contestRepository.findById(contestId);
        
        if (contestOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Contest contest = contestOpt.get();
        ContestResponseDTO response = mapToContestResponseDTO(contest);
        return ResponseEntity.ok(response);
    }

    // ------------------- Join contest -------------------
    @PostMapping("/{contestId}/join")
    public ResponseEntity<Map<String, Object>> joinContest(
            @PathVariable Long contestId,
            @RequestBody Map<String, String> request) {
        
        String username = request.get("username");
        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
        }
        
        // Check if contest exists
        Optional<Contest> contestOpt = contestRepository.findById(contestId);
        if (contestOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Contest not found"));
        }
        
        Contest contest = contestOpt.get();
        
        // Find or create user
        User user = userRepository.findByUsername(username)
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setUsername(username);
                return userRepository.save(newUser);
            });
        
        // Add user to contest participants if not already added
        if (contest.getParticipants() == null) {
            contest.setParticipants(new ArrayList<>());
        }
        
        if (!contest.getParticipants().contains(user)) {
            contest.getParticipants().add(user);
            contestRepository.save(contest);
        }
        
        return ResponseEntity.ok(Map.of(
            "user_id", user.getId(),
            "username", user.getUsername(),
            "contest_id", contestId
        ));
    }

    // ------------------- Get live leaderboard -------------------
    @GetMapping("/{contestId}/leaderboard")
    public ResponseEntity<List<LeaderboardEntryDTO>> getLeaderboard(@PathVariable Long contestId) {

        // Fetch all submissions for this contest
        List<Submission> submissions = submissionRepository.findByProblemContestId(contestId);

        // Count unique ACCEPTED problems per user
        Map<User, Long> userSolvedCount = submissions.stream()
                .filter(sub -> sub.getStatus() != null && sub.getStatus().name().equalsIgnoreCase("ACCEPTED"))
                .collect(Collectors.groupingBy(
                    Submission::getUser,
                    Collectors.mapping(Submission::getProblem, Collectors.toSet())
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> (long) entry.getValue().size()
                ));

        // Sort by solved count descending and map to DTO
        List<LeaderboardEntryDTO> leaderboard = userSolvedCount.entrySet().stream()
            .sorted(Map.Entry.<User, Long>comparingByValue().reversed())
            .map(entry -> LeaderboardEntryDTO.builder()
                .username(entry.getKey().getUsername())
                .solvedProblems(entry.getValue())
                .build())
            .collect(Collectors.toList());

        return ResponseEntity.ok(leaderboard);
    }
    
    // ------------------- Helper Methods -------------------
    
    /**
     * Convert Contest entity to ContestResponseDTO (avoids infinite recursion)
     */
    private ContestResponseDTO mapToContestResponseDTO(Contest contest) {
        List<ProblemSummaryDTO> problemDTOs = null;
        
        if (contest.getProblems() != null) {
            problemDTOs = contest.getProblems().stream()
                .map(this::mapToProblemSummaryDTO)
                .collect(Collectors.toList());
        }
        
        return ContestResponseDTO.builder()
            .id(contest.getId())
            .title(contest.getTitle())
            .description(contest.getDescription())
            .startTime(contest.getStartTime())
            .endTime(contest.getEndTime())
            .problems(problemDTOs)
            .build();
    }
    
    /**
     * Convert Problem entity to ProblemSummaryDTO (no contest reference)
     */
    private ProblemSummaryDTO mapToProblemSummaryDTO(Problem problem) {
        return ProblemSummaryDTO.builder()
            .id(problem.getId())
            .title(problem.getTitle())
            .description(problem.getDescription())
            .difficulty(problem.getDifficulty())
            .totalTestCases(problem.getTestCases() != null ? problem.getTestCases().size() : 0)
            .build();
    }
}
