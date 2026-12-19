package org.spdo.backend.dtos.response;

public record ResourceValidationResponse(
        boolean valid,
        String message,
        Integer requiredEmployees,
        Integer availableEmployees
) {}
