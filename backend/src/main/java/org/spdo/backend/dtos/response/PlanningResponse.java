package org.spdo.backend.dtos.response;

import java.util.List;

public record PlanningResponse(
        Integer lifecycleId,
        Integer lifecycleVersion,
        Integer recommendedMachineCount,
        int machineShortage,
        String warning,
        int workingCount,
        int maintenanceCount,
        int reserveCount,
        int waitingResourceCount,
        int inactiveCount,
        List<MachineResponse> machines
) {}
