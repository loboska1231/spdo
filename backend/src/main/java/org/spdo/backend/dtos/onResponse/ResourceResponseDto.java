package org.spdo.backend.dtos.onResponse;

public record ResourceResponseDto(
        Integer availableEmployees,
        Integer requiredEmployees,
        Integer busyEmployees
) {
}
