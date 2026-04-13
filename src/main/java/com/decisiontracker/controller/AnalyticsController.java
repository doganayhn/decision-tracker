package com.decisiontracker.controller;

import com.decisiontracker.dto.analytics.AnalyticsPatternsResponse;
import com.decisiontracker.dto.analytics.AnalyticsSummaryResponse;
import com.decisiontracker.security.UserPrincipal;
import com.decisiontracker.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public AnalyticsSummaryResponse getSummary(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return analyticsService.getSummary(userPrincipal.getId());
    }

    @GetMapping("/patterns")
    public AnalyticsPatternsResponse getPatterns(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return analyticsService.getPatterns(userPrincipal.getId());
    }
}
