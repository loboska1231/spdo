package org.spdo.backend.dtos.onResponse;

import org.spdo.backend.models.enums.StageType;

public record StageResponseDto(
        Integer id,
        String name,
        StageType type,
        Integer durationHours,
        Integer orderNumber,
        Integer requiredEmployees
) {
}
