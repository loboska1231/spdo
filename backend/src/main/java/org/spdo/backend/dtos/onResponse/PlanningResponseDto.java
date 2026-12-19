package org.spdo.backend.dtos.onResponse;

import java.util.List;

public record PlanningResponseDto(
        Integer lifecycleId,
        Integer version,
        Integer workingCount,
        Integer maintenanceCount,
        Integer reserveCount,
        List<MachineResponseDto> machines
        ) {
}
