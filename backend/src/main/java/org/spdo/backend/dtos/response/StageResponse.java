package org.spdo.backend.dtos.response;


import org.spdo.backend.models.enums.StageType;

public record StageResponse(
        Integer id,
        String name,
        StageType type,
        Integer durationHours,
        Integer orderNumber,
        Integer requiredEmployees,
        Integer baseHours,
        Integer extraEmployees
) {}
