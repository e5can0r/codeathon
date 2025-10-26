package com.ashish.contest_platform.repository;

import com.ashish.contest_platform.model.Submission;
import com.ashish.contest_platform.model.Problem;
import com.ashish.contest_platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByUser(User user);

    List<Submission> findByProblem(Problem problem);

    List<Submission> findByUserAndProblem(User user, Problem problem);

    List<Submission> findTop10ByProblemOrderByExecutionTimeAsc(Problem problem);

    List<Submission> findByProblemContestId(Long contestId);

}
