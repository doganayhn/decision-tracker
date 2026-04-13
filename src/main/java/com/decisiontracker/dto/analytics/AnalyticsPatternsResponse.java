package com.decisiontracker.dto.analytics;

import java.util.List;

public record AnalyticsPatternsResponse(
        List<DecisionTypeAnalytics> decisionTypePatterns,
        List<MoodPatternResponse> moodPatterns,
        String aiReadyMessage
) {
}
