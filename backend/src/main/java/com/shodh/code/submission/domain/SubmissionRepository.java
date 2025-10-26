package com.shodh.code.submission.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, String> {

    @EntityGraph(attributePaths = {"contest", "problem", "problem.testCases"})
    Optional<Submission> findDetailedById(String id);

    @EntityGraph(attributePaths = {"contest", "problem"})
    List<Submission> findByContestIdOrderByCreatedAtAsc(String contestId);
}
