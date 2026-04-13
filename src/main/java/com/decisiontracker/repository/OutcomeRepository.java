package com.decisiontracker.repository;

import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.Outcome;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutcomeRepository extends JpaRepository<Outcome, Long> {

    Optional<Outcome> findByDecision(Decision decision);

    boolean existsByDecision(Decision decision);
}
