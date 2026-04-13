package com.decisiontracker.dto.analytics;

import java.util.List;

public record AnalyticsSummaryResponse(
        double averageSatisfactionScore,
        double successRate,
        Double confidenceSatisfactionCorrelation,
        List<DecisionTypeAnalytics> decisionTypeBreakdown
) {
}
