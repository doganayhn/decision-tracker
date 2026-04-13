package com.decisiontracker.dto.decision;

import com.decisiontracker.dto.outcome.OutcomeResponse;
import com.decisiontracker.entity.DecisionType;
import com.decisiontracker.entity.MoodType;
import java.time.Instant;

public record DecisionResponse(
        Long id,
        String title,
        String description,
        DecisionType decisionType,
        String expectedOutcome,
        Integer confidenceScore,
        MoodType mood,
        Instant createdAt,
        OutcomeResponse outcome
) {
}
