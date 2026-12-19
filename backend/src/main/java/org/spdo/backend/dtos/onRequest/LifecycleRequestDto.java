package org.spdo.backend.dtos.onRequest;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record LifecycleRequestDto(
        @NotBlank
        String name,
        @Min(1)
        Integer minWorkingCount
) {
}
