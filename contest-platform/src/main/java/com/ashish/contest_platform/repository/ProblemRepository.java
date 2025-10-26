package com.ashish.contest_platform.repository;

import com.ashish.contest_platform.model.Problem;
import com.ashish.contest_platform.model.Contest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long> {

    List<Problem> findByContest(Contest contest);
}
