package org.spdo.backend.dtos.response;

import org.spdo.backend.models.enums.MachineStatus;

import java.time.Instant;

public record MachineResponse(
        Integer id,
        String name,
        MachineStatus status,
        String currentStage,
        Instant stageStartedAt,
        Instant expectedFinishAt,
        Integer lifecycleId, boolean archived, Instant registeredAt
) {}
