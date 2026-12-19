package org.spdo.backend.dtos.onResponse;

import java.time.Instant;

public record StageHistoryResponseDto(
        Integer id,
        String stageName,
        Instant startedAt,
        Instant finishedAt
) {
}
