package org.spdo.backend.dtos.onResponse;

import org.spdo.backend.models.enums.MachineStatus;

import java.time.Instant;

public record MachineStatusResponseDto(
        Integer machineId,
        String machineName,
        MachineStatus status,
        StageResponseDto currentStage,
        Instant stageStartedAt,
        Instant stageExpectedFinishAt
) {
}
