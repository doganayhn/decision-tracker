package com.decisiontracker.service.impl;

import com.decisiontracker.dto.analytics.AnalyticsPatternsResponse;
import com.decisiontracker.dto.analytics.AnalyticsSummaryResponse;
import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.User;
import com.decisiontracker.exception.ResourceNotFoundException;
import com.decisiontracker.repository.DecisionRepository;
import com.decisiontracker.repository.UserRepository;
import com.decisiontracker.service.AnalyticsService;
import com.decisiontracker.service.analytics.AnalyticsCalculator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final DecisionRepository decisionRepository;
    private final UserRepository userRepository;
    private final AnalyticsCalculator analyticsCalculator;

    @Override
    @Transactional(readOnly = true)
    public AnalyticsSummaryResponse getSummary(Long userId) {
        List<Decision> decisions = getUserDecisions(userId);
        return new AnalyticsSummaryResponse(
                analyticsCalculator.averageSatisfaction(decisions),
                analyticsCalculator.successRate(decisions),
                analyticsCalculator.confidenceSatisfactionCorrelation(decisions),
                analyticsCalculator.decisionTypeBreakdown(decisions)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsPatternsResponse getPatterns(Long userId) {
        List<Decision> decisions = getUserDecisions(userId);
        return new AnalyticsPatternsResponse(
                analyticsCalculator.decisionTypeBreakdown(decisions),
                analyticsCalculator.moodPatterns(decisions),
                "Insight service is ready for future AI-generated behavioral analysis."
        );
    }

    private List<Decision> getUserDecisions(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return decisionRepository.findAllByUserOrderByCreatedAtDesc(user);
    }
}
