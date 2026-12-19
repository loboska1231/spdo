package org.spdo.backend.dtos.onRequest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ResourceRequestDto(
        @NotNull @Min(0) Integer availableEmployees
) {
}
