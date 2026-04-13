package com.decisiontracker.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.DecisionType;
import com.decisiontracker.entity.MoodType;
import com.decisiontracker.entity.Outcome;
import com.decisiontracker.service.analytics.AnalyticsCalculator;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnalyticsCalculatorTest {

    private final AnalyticsCalculator analyticsCalculator = new AnalyticsCalculator();

    @Test
    void shouldCalculateSummaryMetrics() {
        Decision first = decision(80, 90, DecisionType.CAREER, MoodType.CONFIDENT);
        Decision second = decision(40, 50, DecisionType.HEALTH, MoodType.STRESSED);
        Decision third = decision(60, null, DecisionType.CAREER, MoodType.NEUTRAL);

        assertThat(analyticsCalculator.averageSatisfaction(List.of(first, second, third))).isEqualTo(70.0);
        assertThat(analyticsCalculator.successRate(List.of(first, second, third))).isEqualTo(50.0);
        assertThat(analyticsCalculator.confidenceSatisfactionCorrelation(List.of(first, second))).isEqualTo(1.0);
        assertThat(analyticsCalculator.decisionTypeBreakdown(List.of(first, second, third))).hasSize(2);
        assertThat(analyticsCalculator.moodPatterns(List.of(first, second, third))).hasSize(3);
    }

    @Test
    void shouldReturnNullCorrelationWhenNotEnoughCompletedDecisions() {
        Decision only = decision(70, 75, DecisionType.CAREER, MoodType.HAPPY);
        assertThat(analyticsCalculator.confidenceSatisfactionCorrelation(List.of(only))).isNull();
    }

    private Decision decision(Integer confidence, Integer satisfaction, DecisionType type, MoodType mood) {
        Decision decision = new Decision();
        decision.setConfidenceScore(confidence);
        decision.setDecisionType(type);
        decision.setMood(mood);
        if (satisfaction != null) {
            Outcome outcome = new Outcome();
            outcome.setDecision(decision);
            outcome.setSatisfactionScore(satisfaction);
            outcome.setActualOutcome("Outcome");
            decision.setOutcome(outcome);
        }
        return decision;
    }
}
