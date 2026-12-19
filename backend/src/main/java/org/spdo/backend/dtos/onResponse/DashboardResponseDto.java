package org.spdo.backend.dtos.onResponse;

public record DashboardResponseDto(
        Integer totalMachines,
        Integer workingCount,
        Integer maintenanceCount,
        Integer reserveCount,
        Integer inactiveCount
) {
}
