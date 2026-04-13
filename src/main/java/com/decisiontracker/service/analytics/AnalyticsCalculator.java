package com.decisiontracker.service.analytics;

import com.decisiontracker.dto.analytics.DecisionTypeAnalytics;
import com.decisiontracker.dto.analytics.MoodPatternResponse;
import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.DecisionType;
import com.decisiontracker.entity.MoodType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsCalculator {

    public double averageSatisfaction(List<Decision> decisions) {
        return round(decisions.stream()
                .map(Decision::getOutcome)
                .filter(Objects::nonNull)
                .mapToInt(outcome -> outcome.getSatisfactionScore())
                .average()
                .orElse(0.0));
    }

    public double successRate(List<Decision> decisions) {
        long withOutcome = decisions.stream().filter(decision -> decision.getOutcome() != null).count();
        if (withOutcome == 0) {
            return 0.0;
        }
        long successes = decisions.stream()
                .map(Decision::getOutcome)
                .filter(Objects::nonNull)
                .filter(outcome -> outcome.getSatisfactionScore() > 60)
                .count();
        return round((successes * 100.0) / withOutcome);
    }

    public Double confidenceSatisfactionCorrelation(List<Decision> decisions) {
        List<Decision> completed = decisions.stream()
                .filter(decision -> decision.getOutcome() != null)
                .toList();
        if (completed.size() < 2) {
            return null;
        }

        double avgConfidence = completed.stream().mapToInt(Decision::getConfidenceScore).average().orElse(0.0);
        double avgSatisfaction = completed.stream().mapToInt(d -> d.getOutcome().getSatisfactionScore()).average().orElse(0.0);

        double numerator = completed.stream()
                .mapToDouble(d -> (d.getConfidenceScore() - avgConfidence) * (d.getOutcome().getSatisfactionScore() - avgSatisfaction))
                .sum();
        double confidenceVariance = completed.stream()
                .mapToDouble(d -> Math.pow(d.getConfidenceScore() - avgConfidence, 2))
                .sum();
        double satisfactionVariance = completed.stream()
                .mapToDouble(d -> Math.pow(d.getOutcome().getSatisfactionScore() - avgSatisfaction, 2))
                .sum();

        double denominator = Math.sqrt(confidenceVariance * satisfactionVariance);
        if (denominator == 0.0) {
            return null;
        }
        return round(numerator / denominator);
    }

    public List<DecisionTypeAnalytics> decisionTypeBreakdown(List<Decision> decisions) {
        Map<DecisionType, List<Decision>> grouped = decisions.stream()
                .collect(Collectors.groupingBy(Decision::getDecisionType));
        return Arrays.stream(DecisionType.values())
                .filter(grouped::containsKey)
                .map(type -> new DecisionTypeAnalytics(
                        type,
                        grouped.get(type).size(),
                        averageSatisfaction(grouped.get(type)),
                        successRate(grouped.get(type))
                ))
                .toList();
    }

    public List<MoodPatternResponse> moodPatterns(List<Decision> decisions) {
        Map<MoodType, List<Decision>> grouped = decisions.stream()
                .collect(Collectors.groupingBy(Decision::getMood));
        return Arrays.stream(MoodType.values())
                .filter(grouped::containsKey)
                .map(mood -> {
                    List<Decision> moodDecisions = grouped.get(mood);
                    return new MoodPatternResponse(
                            mood,
                            moodDecisions.size(),
                            round(moodDecisions.stream().mapToInt(Decision::getConfidenceScore).average().orElse(0.0)),
                            averageSatisfaction(moodDecisions)
                    );
                })
                .toList();
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
