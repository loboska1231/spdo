package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.LifecycleController;
import org.spdo.backend.dtos.onRequest.LifecycleRequestDto;
import org.spdo.backend.dtos.onRequest.StageRequestDto;
import org.spdo.backend.dtos.onResponse.LifecycleResponseDto;
import org.spdo.backend.dtos.onResponse.StageResponseDto;
import org.spdo.backend.services.LifecycleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class LifecycleControllerImpl implements LifecycleController {
    private final LifecycleService lifecycleService;
    @Override
    public ResponseEntity<LifecycleResponseDto> create(LifecycleRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<List<LifecycleResponseDto>> findAll() {
        return null;
    }

    @Override
    public ResponseEntity<Optional<LifecycleResponseDto>> findById(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<LifecycleResponseDto>> update(Integer id, LifecycleRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<Void> delete(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<StageResponseDto> addStage(Integer id, StageRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<StageResponseDto> updateStage(Integer lifecycleId, Integer stageId, StageRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<Void> deleteStage(Integer lifecycleId, Integer stageId) {
        return null;
    }
}
