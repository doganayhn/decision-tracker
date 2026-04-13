package com.decisiontracker.service;

import com.decisiontracker.dto.outcome.OutcomeCreateRequest;
import com.decisiontracker.dto.outcome.OutcomeResponse;

public interface OutcomeService {

    OutcomeResponse createOutcome(Long userId, OutcomeCreateRequest request);

    OutcomeResponse getOutcome(Long userId, Long decisionId);
}
