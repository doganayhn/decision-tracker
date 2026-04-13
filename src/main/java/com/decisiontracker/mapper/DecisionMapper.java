package com.decisiontracker.mapper;

import com.decisiontracker.dto.decision.DecisionResponse;
import com.decisiontracker.dto.outcome.OutcomeResponse;
import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.Outcome;
import org.springframework.stereotype.Component;

@Component
public class DecisionMapper {

    public DecisionResponse toResponse(Decision decision) {
        return new DecisionResponse(
                decision.getId(),
                decision.getTitle(),
                decision.getDescription(),
                decision.getDecisionType(),
                decision.getExpectedOutcome(),
                decision.getConfidenceScore(),
                decision.getMood(),
                decision.getCreatedAt(),
                toOutcomeResponse(decision.getOutcome())
        );
    }

    public OutcomeResponse toOutcomeResponse(Outcome outcome) {
        if (outcome == null) {
            return null;
        }
        return new OutcomeResponse(
                outcome.getId(),
                outcome.getDecision().getId(),
                outcome.getActualOutcome(),
                outcome.getSatisfactionScore(),
                outcome.getNotes(),
                outcome.getCreatedAt()
        );
    }
}
