package org.spdo.backend.dtos.onResponse;

public record LifecycleResponseDto(
        Integer id,
        String name,
        Integer minWorkingCount,
        Integer version,
        List<StageResponseDto> stages
) {
}
