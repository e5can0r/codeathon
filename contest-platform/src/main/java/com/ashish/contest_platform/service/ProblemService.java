package com.ashish.contest_platform.service;

import com.ashish.contest_platform.model.*;
import com.ashish.contest_platform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final ContestRepository contestRepository;

    public List<Problem> getProblemsByContest(Long contestId) {
        Contest contest = contestRepository.findById(contestId).orElseThrow();
        return problemRepository.findByContest(contest);
    }

    public Problem getProblemById(Long id) {
        return problemRepository.findById(id).orElseThrow();
    }
}
