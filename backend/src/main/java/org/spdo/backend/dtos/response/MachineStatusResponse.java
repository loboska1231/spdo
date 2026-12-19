package org.spdo.backend.dtos.response;

import org.spdo.backend.models.enums.MachineStatus;

import java.time.Instant;

public record MachineStatusResponse(
        Integer machineId,
        String machineName,
        MachineStatus status,
        String currentStage,
        Instant stageStartedAt,
        Instant expectedFinishAt
) {}
