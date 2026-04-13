package com.decisiontracker.service.impl;

import com.decisiontracker.dto.outcome.OutcomeCreateRequest;
import com.decisiontracker.dto.outcome.OutcomeResponse;
import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.Outcome;
import com.decisiontracker.exception.BadRequestException;
import com.decisiontracker.exception.ResourceNotFoundException;
import com.decisiontracker.mapper.DecisionMapper;
import com.decisiontracker.repository.DecisionRepository;
import com.decisiontracker.repository.OutcomeRepository;
import com.decisiontracker.repository.UserRepository;
import com.decisiontracker.service.OutcomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OutcomeServiceImpl implements OutcomeService {

    private final OutcomeRepository outcomeRepository;
    private final DecisionRepository decisionRepository;
    private final UserRepository userRepository;
    private final DecisionMapper decisionMapper;

    @Override
    @Transactional
    public OutcomeResponse createOutcome(Long userId, OutcomeCreateRequest request) {
        Decision decision = findDecision(userId, request.decisionId());
        if (outcomeRepository.existsByDecision(decision)) {
            throw new BadRequestException("Outcome already exists for this decision");
        }

        Outcome outcome = new Outcome();
        outcome.setDecision(decision);
        outcome.setActualOutcome(request.actualOutcome());
        outcome.setSatisfactionScore(request.satisfactionScore());
        outcome.setNotes(request.notes());
        Outcome savedOutcome = outcomeRepository.save(outcome);
        decision.setOutcome(savedOutcome);
        return decisionMapper.toOutcomeResponse(savedOutcome);
    }

    @Override
    @Transactional(readOnly = true)
    public OutcomeResponse getOutcome(Long userId, Long decisionId) {
        Decision decision = findDecision(userId, decisionId);
        Outcome outcome = outcomeRepository.findByDecision(decision)
                .orElseThrow(() -> new ResourceNotFoundException("Outcome not found"));
        return decisionMapper.toOutcomeResponse(outcome);
    }

    private Decision findDecision(Long userId, Long decisionId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return decisionRepository.findByIdAndUser(decisionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Decision not found"));
    }
}
