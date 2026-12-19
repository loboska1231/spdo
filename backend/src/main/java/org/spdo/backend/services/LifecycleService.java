package org.spdo.backend.services;

import org.spdo.backend.dtos.onRequest.LifecycleRequestDto;
import org.spdo.backend.dtos.onRequest.StageRequestDto;
import org.spdo.backend.dtos.onResponse.LifecycleResponseDto;
import org.spdo.backend.dtos.onResponse.StageResponseDto;

import java.util.List;

public interface LifecycleService {

    LifecycleResponseDto create(LifecycleRequestDto request);

    List<LifecycleResponseDto> getAll();

    LifecycleResponseDto getById(Integer id);

    LifecycleResponseDto update(
            Integer id,
            LifecycleRequestDto request
    );

    void delete(Integer id);

    StageResponseDto addStage(
            Integer lifecycleId,
            StageRequestDto request
    );

    StageResponseDto updateStage(
            Integer lifecycleId,
            Integer stageId,
            StageRequestDto request
    );

    void deleteStage(
            Integer lifecycleId,
            Integer stageId
    );
}
