package org.spdo.backend.dtos.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LifecycleRequest(
        @NotBlank String name,
        @NotNull @Min(1) Integer minWorkingCount
) {}
