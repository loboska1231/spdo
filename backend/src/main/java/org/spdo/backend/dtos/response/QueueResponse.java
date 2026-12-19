package org.spdo.backend.dtos.response;

import java.time.Instant;

public record QueueResponse(
        Integer machineId,
        String machineName,
        Integer lifecycleId,
        Integer position,
        Instant createdAt
) {}
