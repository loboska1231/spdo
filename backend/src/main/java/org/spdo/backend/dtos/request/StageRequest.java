package org.spdo.backend.dtos.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.spdo.backend.models.enums.StageType;

public record StageRequest(
        @NotBlank String name,
        @NotNull StageType type,
        @NotNull @Min(4) Integer durationHours,
        @NotNull @Min(1) Integer orderNumber,
        @NotNull @Min(0) Integer requiredEmployees,
        Integer baseHours,
        Integer extraEmployees
) {}
