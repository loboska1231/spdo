package org.spdo.backend.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MachineRequest(
        @NotBlank String name,
        @NotNull Integer lifecycleId
) {}
