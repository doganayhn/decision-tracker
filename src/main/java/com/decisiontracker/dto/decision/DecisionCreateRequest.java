package com.decisiontracker.dto.decision;

import com.decisiontracker.entity.DecisionType;
import com.decisiontracker.entity.MoodType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionCreateRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull DecisionType decisionType,
        @NotBlank @Size(max = 1000) String expectedOutcome,
        @NotNull @Min(0) @Max(100) Integer confidenceScore,
        @NotNull MoodType mood
) {
}
