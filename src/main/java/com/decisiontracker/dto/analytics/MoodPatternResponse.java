package com.decisiontracker.dto.analytics;

import com.decisiontracker.entity.MoodType;

public record MoodPatternResponse(
        MoodType mood,
        long totalDecisions,
        double averageConfidence,
        double averageSatisfaction
) {
}
