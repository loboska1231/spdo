package org.spdo.backend.dtos.response;

public record DashboardResponse(
        int totalMachines,
        int workingCount,
        int maintenanceCount,
        int reserveCount,
        int waitingResourceCount,
        int inactiveCount
) {}
