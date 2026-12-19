package org.spdo.backend.dtos.response;

public record ResourceResponse(
        Integer lifecycleId,
        Integer availableEmployees,
        Integer busyEmployees,
        Integer freeEmployees,
        boolean valid
) {}
