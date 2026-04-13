package com.decisiontracker.repository;

import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionRepository extends JpaRepository<Decision, Long> {

    @EntityGraph(attributePaths = "outcome")
    List<Decision> findAllByUserOrderByCreatedAtDesc(User user);

    @EntityGraph(attributePaths = "outcome")
    Optional<Decision> findByIdAndUser(Long id, User user);
}
