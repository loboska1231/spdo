package org.spdo.backend.dtos.onResponse;

import java.time.Instant;

public record TransitionResponseDto(
        Integer machineId,
        String machineName,
        StageResponseDto currentStage,
        StageResponseDto nextStage,
        Instant transitionAt
) {
}
