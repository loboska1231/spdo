package org.spdo.backend.dtos.onRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MachineRequestDto(
        @NotBlank String name,
        @NotNull Integer lifecycleId
) {
}
