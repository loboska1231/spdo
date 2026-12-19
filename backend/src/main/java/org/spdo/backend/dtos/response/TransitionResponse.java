package org.spdo.backend.dtos.response;

import java.time.Instant;

public record TransitionResponse(
        Integer machineId,
        String machineName,
        String currentStage,
        String nextStage,
        Instant transitionAt
) {}
