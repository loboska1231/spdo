package org.spdo.backend.dtos.response;

import java.util.List;

public record LifecycleResponse(
        Integer id,
        String name,
        Integer minWorkingCount,
        Integer version,
        Integer availableEmployees,
        List<StageResponse> stages
) {}
