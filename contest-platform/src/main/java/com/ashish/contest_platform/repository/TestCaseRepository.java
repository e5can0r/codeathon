package com.ashish.contest_platform.repository;

import com.ashish.contest_platform.model.TestCase;
import com.ashish.contest_platform.model.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestCaseRepository extends JpaRepository<TestCase, Long> {

    List<TestCase> findByProblem(Problem problem);
}
