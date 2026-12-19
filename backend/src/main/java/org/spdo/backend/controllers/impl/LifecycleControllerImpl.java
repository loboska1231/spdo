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
        return ResponseEntity.ok(lifecycleService.create(request));
    }

    @Override
    public ResponseEntity<List<LifecycleResponse>> findAll() {
        return ResponseEntity.ok(lifecycleService.getAll());
    }

    @Override
    public ResponseEntity<Optional<LifecycleResponse>> findById(Integer id) {
        return ResponseEntity.ok(Optional.of(lifecycleService.getById(id)));
    }

    @Override
    public ResponseEntity<Optional<LifecycleResponse>> update(Integer id, LifecycleRequest request) {
        return ResponseEntity.ok(Optional.of(lifecycleService.update(id,request)));
    }

    @Override
    public ResponseEntity<Void> delete(Integer id) {
        lifecycleService.delete(id);
        return ResponseEntity.accepted().build();
    }

    @Override
    public ResponseEntity<StageResponse> addStage(Integer id, StageRequest request) {
        return ResponseEntity.ok(lifecycleService.addStage(id,request));
    }

    @Override
    public ResponseEntity<StageResponse> updateStage(Integer lifecycleId, Integer stageId, StageRequest request) {
        return ResponseEntity.ok(lifecycleService.updateStage(lifecycleId,stageId,request));
    }

    @Override
    public ResponseEntity<Void> deleteStage(Integer lifecycleId, Integer stageId) {
        lifecycleService.deleteStage(lifecycleId,stageId);
        return ResponseEntity.accepted().build();
    }
}
