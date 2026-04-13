package com.decisiontracker.dto.outcome;

import java.time.Instant;

public record OutcomeResponse(
        Long id,
        Long decisionId,
        String actualOutcome,
        Integer satisfactionScore,
        String notes,
        Instant createdAt
) {
}
