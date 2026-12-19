package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.LifecycleController;
import org.spdo.backend.dtos.request.LifecycleRequest;
import org.spdo.backend.dtos.request.StageRequest;
import org.spdo.backend.dtos.response.LifecycleResponse;
import org.spdo.backend.dtos.response.StageResponse;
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
    public ResponseEntity<LifecycleResponse> create(LifecycleRequest request) {
        return null;
    }

    @Override
    public ResponseEntity<List<LifecycleResponse>> findAll() {
        return null;
    }

    @Override
    public ResponseEntity<Optional<LifecycleResponse>> findById(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<LifecycleResponse>> update(Integer id, LifecycleRequest request) {
        return null;
    }

    @Override
    public ResponseEntity<Void> delete(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<StageResponse> addStage(Integer id, StageRequest request) {
        return null;
    }

    @Override
    public ResponseEntity<StageResponse> updateStage(Integer lifecycleId, Integer stageId, StageRequest request) {
        return null;
    }

    @Override
    public ResponseEntity<Void> deleteStage(Integer lifecycleId, Integer stageId) {
        return null;
    }
}
