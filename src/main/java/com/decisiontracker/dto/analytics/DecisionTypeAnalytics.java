package com.decisiontracker.dto.analytics;

import com.decisiontracker.entity.DecisionType;

public record DecisionTypeAnalytics(
        DecisionType decisionType,
        long totalCount,
        double averageSatisfaction,
        double successRate
) {
}
