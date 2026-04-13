package com.decisiontracker.controller;

import com.decisiontracker.dto.outcome.OutcomeCreateRequest;
import com.decisiontracker.dto.outcome.OutcomeResponse;
import com.decisiontracker.security.UserPrincipal;
import com.decisiontracker.service.OutcomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/outcomes")
@RequiredArgsConstructor
public class OutcomeController {

    private final OutcomeService outcomeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OutcomeResponse createOutcome(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                         @Valid @RequestBody OutcomeCreateRequest request) {
        return outcomeService.createOutcome(userPrincipal.getId(), request);
    }

    @GetMapping("/{decisionId}")
    public OutcomeResponse getOutcome(@AuthenticationPrincipal UserPrincipal userPrincipal, @PathVariable Long decisionId) {
        return outcomeService.getOutcome(userPrincipal.getId(), decisionId);
    }
}
