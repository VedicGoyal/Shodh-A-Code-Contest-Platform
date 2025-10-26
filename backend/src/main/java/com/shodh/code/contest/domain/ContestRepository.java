package com.shodh.code.contest.domain;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContestRepository extends JpaRepository<Contest, String> {

    @EntityGraph(attributePaths = "problems")
    Optional<Contest> findWithProblemsById(String id);
}
