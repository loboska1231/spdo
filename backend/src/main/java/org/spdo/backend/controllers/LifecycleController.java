package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.request.LifecycleRequest;
import org.spdo.backend.dtos.request.StageRequest;
import org.spdo.backend.dtos.response.LifecycleResponse;
import org.spdo.backend.dtos.response.StageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/api/v1/lifecycles")
public interface LifecycleController {
    @PostMapping
    ResponseEntity<LifecycleResponse> create(
            @Valid @RequestBody LifecycleRequest request
    );

    @GetMapping
    ResponseEntity<List<LifecycleResponse>> findAll();

    @GetMapping("/{id}")
    ResponseEntity<Optional<LifecycleResponse>> findById(
            @PathVariable Integer id
    );
    @PutMapping("/{id}")
    ResponseEntity<Optional<LifecycleResponse>> update(
            @PathVariable Integer id,
            @Valid @RequestBody LifecycleRequest request
    );
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(
            @PathVariable Integer id
    );

    @PostMapping("/{id}/stages")
    ResponseEntity<StageResponse> addStage(
            @PathVariable Integer id,
            @Valid @RequestBody StageRequest request
    );

    @PutMapping("/{lifecycleId}/stages/{stageId}")
    ResponseEntity<StageResponse> updateStage(
            @PathVariable Integer lifecycleId,
            @PathVariable Integer stageId,
            @Valid @RequestBody StageRequest request
    );

    @DeleteMapping("/{lifecycleId}/stages/{stageId}")
    ResponseEntity<Void> deleteStage(
            @PathVariable Integer lifecycleId,
            @PathVariable Integer stageId
    );
}

