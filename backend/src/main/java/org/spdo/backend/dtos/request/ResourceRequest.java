package org.spdo.backend.dtos.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ResourceRequest(
        @NotNull @Min(0) Integer availableEmployees
) {}
