package org.spdo.backend.dtos.onResponse;

import org.spdo.backend.models.enums.MachineStatus;

import java.time.Instant;

public record MachineResponseDto(
        Integer id,
        String name,
        MachineStatus status,
        StageResponseDto currentStage,
        Instant stageStartedAt,
        Instant expectedFinishAt,
        Integer lifecycleId
) {
}
