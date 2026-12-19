package org.spdo.backend.dtos.onResponse;

public record PlanningCalculationResponseDto(
        Integer workingTime,
        Integer maintenanceTime,
        Integer minWorkingCount,
        Integer recommendedMachineCount
) {
}
