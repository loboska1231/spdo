package org.spdo.backend.dtos.onResponse;

import java.time.Instant;

public record QueueResponseDto(
        Integer machineId,
        String machineName,
        Integer position,
        Instant createdAt
) {
}
