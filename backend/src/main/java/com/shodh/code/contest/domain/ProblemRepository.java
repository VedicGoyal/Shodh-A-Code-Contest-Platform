package com.shodh.code.contest.domain;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<Problem, String> {

    @EntityGraph(attributePaths = {"testCases"})
    Optional<Problem> findByIdAndContestId(String id, String contestId);
}

