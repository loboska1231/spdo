package org.spdo.backend.dtos.response;

public record PlanningCalculationResponse(
        long workingHours,
        long maintenanceHours,
        Integer minWorkingCount,
        Integer recommendedMachineCount,
        Integer availableEmployees,
        Integer minimumEmployeesPerMaintenanceStage,
        boolean resourcesSufficient,
        String message
) {}
