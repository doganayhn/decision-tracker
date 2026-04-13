package com.decisiontracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.decisiontracker.dto.decision.DecisionCreateRequest;
import com.decisiontracker.entity.Decision;
import com.decisiontracker.entity.DecisionType;
import com.decisiontracker.entity.MoodType;
import com.decisiontracker.entity.User;
import com.decisiontracker.exception.ResourceNotFoundException;
import com.decisiontracker.mapper.DecisionMapper;
import com.decisiontracker.repository.DecisionRepository;
import com.decisiontracker.repository.UserRepository;
import com.decisiontracker.service.impl.DecisionServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DecisionServiceImplTest {

    @Mock
    private DecisionRepository decisionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DecisionMapper decisionMapper;

    @InjectMocks
    private DecisionServiceImpl decisionService;

    @Test
    void shouldCreateDecisionForAuthenticatedUser() {
        User user = new User();
        user.setId(7L);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(decisionRepository.save(any(Decision.class))).thenAnswer(invocation -> {
            Decision saved = invocation.getArgument(0);
            saved.setId(11L);
            return saved;
        });

        DecisionCreateRequest request = new DecisionCreateRequest(
                "Move cities",
                "Relocate for a new role",
                DecisionType.CAREER,
                "Better growth",
                82,
                MoodType.CONFIDENT
        );

        decisionService.createDecision(7L, request);

        ArgumentCaptor<Decision> captor = ArgumentCaptor.forClass(Decision.class);
        verify(decisionRepository).save(captor.capture());
        Decision savedDecision = captor.getValue();
        assertThat(savedDecision.getUser()).isEqualTo(user);
        assertThat(savedDecision.getDecisionType()).isEqualTo(DecisionType.CAREER);
        assertThat(savedDecision.getConfidenceScore()).isEqualTo(82);
    }

    @Test
    void shouldFailWhenUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        DecisionCreateRequest request = new DecisionCreateRequest(
                "Move cities",
                "Relocate for a new role",
                DecisionType.CAREER,
                "Better growth",
                82,
                MoodType.CONFIDENT
        );

        assertThatThrownBy(() -> decisionService.createDecision(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }
}
