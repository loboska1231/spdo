package org.spdo.backend.dtos.onResponse;

public record ResourceValidationResponseDto(
        Boolean valid,
        String message,
        Integer requiredEmployees,
        Integer availableEmployees
) {
}
