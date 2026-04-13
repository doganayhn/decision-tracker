package com.decisiontracker.controller;

import com.decisiontracker.dto.decision.DecisionCreateRequest;
import com.decisiontracker.dto.decision.DecisionResponse;
import com.decisiontracker.dto.decision.DecisionUpdateRequest;
import com.decisiontracker.security.UserPrincipal;
import com.decisiontracker.service.DecisionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/decisions")
@RequiredArgsConstructor
public class DecisionController {

    private final DecisionService decisionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DecisionResponse createDecision(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                           @Valid @RequestBody DecisionCreateRequest request) {
        return decisionService.createDecision(userPrincipal.getId(), request);
    }

    @GetMapping
    public List<DecisionResponse> getDecisions(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return decisionService.getDecisions(userPrincipal.getId());
    }

    @GetMapping("/{id}")
    public DecisionResponse getDecision(@AuthenticationPrincipal UserPrincipal userPrincipal, @PathVariable Long id) {
        return decisionService.getDecision(userPrincipal.getId(), id);
    }

    @PutMapping("/{id}")
    public DecisionResponse updateDecision(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                           @PathVariable Long id,
                                           @Valid @RequestBody DecisionUpdateRequest request) {
        return decisionService.updateDecision(userPrincipal.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDecision(@AuthenticationPrincipal UserPrincipal userPrincipal, @PathVariable Long id) {
        decisionService.deleteDecision(userPrincipal.getId(), id);
    }
}
