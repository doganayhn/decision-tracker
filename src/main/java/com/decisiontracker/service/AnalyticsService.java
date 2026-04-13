package com.decisiontracker.service;

import com.decisiontracker.dto.analytics.AnalyticsPatternsResponse;
import com.decisiontracker.dto.analytics.AnalyticsSummaryResponse;

public interface AnalyticsService {

    AnalyticsSummaryResponse getSummary(Long userId);

    AnalyticsPatternsResponse getPatterns(Long userId);
}
