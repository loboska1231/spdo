package org.spdo.backend.dtos.response;

import java.time.Instant;

public record StageHistoryResponse(
        Integer id,
        String stageName,
        Instant startedAt,
        Instant finishedAt,
        Integer durationHoursSnapshot,
        Integer requiredEmployeesSnapshot, boolean reserve, Integer stageId
) {}
