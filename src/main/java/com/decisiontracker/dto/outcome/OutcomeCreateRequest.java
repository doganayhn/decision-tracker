package com.decisiontracker.dto.outcome;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OutcomeCreateRequest(
        @NotNull Long decisionId,
        @NotBlank @Size(max = 2000) String actualOutcome,
        @NotNull @Min(0) @Max(100) Integer satisfactionScore,
        @Size(max = 2000) String notes
) {
}
