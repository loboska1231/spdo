package org.spdo.backend.dtos.onRequest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PlanningRequestDto(
        @NotNull Integer lifecycleId,
        @NotNull @Min(0) Integer availableEmployees
) {
}
