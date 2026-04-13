package com.decisiontracker.service;

import com.decisiontracker.dto.decision.DecisionCreateRequest;
import com.decisiontracker.dto.decision.DecisionResponse;
import com.decisiontracker.dto.decision.DecisionUpdateRequest;
import java.util.List;

public interface DecisionService {

    DecisionResponse createDecision(Long userId, DecisionCreateRequest request);

    List<DecisionResponse> getDecisions(Long userId);

    DecisionResponse getDecision(Long userId, Long decisionId);

    DecisionResponse updateDecision(Long userId, Long decisionId, DecisionUpdateRequest request);

    void deleteDecision(Long userId, Long decisionId);
}
