package com.decisiontracker.service.impl;

import com.decisiontracker.service.InsightService;
import org.springframework.stereotype.Service;

@Service
public class InsightServiceImpl implements InsightService {

    @Override
    public String generateInsights(Long userId) {
        return "AI insight generation is not enabled yet. Prepared to analyze decision history for user " + userId + ".";
    }
}
