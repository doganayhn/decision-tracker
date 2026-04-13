package com.decisiontracker.service.impl;

import com.decisiontracker.dto.decision.DecisionCreateRequest;
import com.decisiontracker.dto.decision.DecisionResponse;
import com.decisiontracker.dto.decision.DecisionUpdateRequest;
import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.User;
import com.decisiontracker.exception.ResourceNotFoundException;
import com.decisiontracker.mapper.DecisionMapper;
import com.decisiontracker.repository.DecisionRepository;
import com.decisiontracker.repository.UserRepository;
import com.decisiontracker.service.DecisionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DecisionServiceImpl implements DecisionService {

    private final DecisionRepository decisionRepository;
    private final UserRepository userRepository;
    private final DecisionMapper decisionMapper;

    @Override
    @Transactional
    public DecisionResponse createDecision(Long userId, DecisionCreateRequest request) {
        User user = findUser(userId);
        Decision decision = new Decision();
        updateFields(decision, request.title(), request.description(), request.decisionType(),
                request.expectedOutcome(), request.confidenceScore(), request.mood());
        decision.setUser(user);
        return decisionMapper.toResponse(decisionRepository.save(decision));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DecisionResponse> getDecisions(Long userId) {
        User user = findUser(userId);
        return decisionRepository.findAllByUserOrderByCreatedAtDesc(user).stream()
                .map(decisionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DecisionResponse getDecision(Long userId, Long decisionId) {
        return decisionMapper.toResponse(findDecision(userId, decisionId));
    }

    @Override
    @Transactional
    public DecisionResponse updateDecision(Long userId, Long decisionId, DecisionUpdateRequest request) {
        Decision decision = findDecision(userId, decisionId);
        updateFields(decision, request.title(), request.description(), request.decisionType(),
                request.expectedOutcome(), request.confidenceScore(), request.mood());
        return decisionMapper.toResponse(decisionRepository.save(decision));
    }

    @Override
    @Transactional
    public void deleteDecision(Long userId, Long decisionId) {
        decisionRepository.delete(findDecision(userId, decisionId));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Decision findDecision(Long userId, Long decisionId) {
        User user = findUser(userId);
        return decisionRepository.findByIdAndUser(decisionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Decision not found"));
    }

    private void updateFields(Decision decision, String title, String description,
                              com.decisiontracker.entity.DecisionType decisionType,
                              String expectedOutcome, Integer confidenceScore,
                              com.decisiontracker.entity.MoodType mood) {
        decision.setTitle(title);
        decision.setDescription(description);
        decision.setDecisionType(decisionType);
        decision.setExpectedOutcome(expectedOutcome);
        decision.setConfidenceScore(confidenceScore);
        decision.setMood(mood);
    }
}
