package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.onRequest.LifecycleRequestDto;
import org.spdo.backend.dtos.onRequest.StageRequestDto;
import org.spdo.backend.dtos.onResponse.LifecycleResponseDto;
import org.spdo.backend.dtos.onResponse.StageResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/api/v1/lifecycles")
public interface LifecycleController {
    @PostMapping
    ResponseEntity<LifecycleResponseDto> create(
            @Valid @RequestBody LifecycleRequestDto request
    );

    @GetMapping
    ResponseEntity<List<LifecycleResponseDto>> findAll();

    @GetMapping("/{id}")
    ResponseEntity<Optional<LifecycleResponseDto>> findById(
            @PathVariable Integer id
    );
    @PutMapping("/{id}")
    ResponseEntity<Optional<LifecycleResponseDto>> update(
            @PathVariable Integer id,
            @Valid @RequestBody LifecycleRequestDto request
    );
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(
            @PathVariable Integer id
    );

    @PostMapping("/{id}/stages")
    ResponseEntity<StageResponseDto> addStage(
            @PathVariable Integer id,
            @Valid @RequestBody StageRequestDto request
    );

    @PutMapping("/{lifecycleId}/stages/{stageId}")
    ResponseEntity<StageResponseDto> updateStage(
            @PathVariable Integer lifecycleId,
            @PathVariable Integer stageId,
            @Valid @RequestBody StageRequestDto request
    );

    @DeleteMapping("/{lifecycleId}/stages/{stageId}")
    ResponseEntity<Void> deleteStage(
            @PathVariable Integer lifecycleId,
            @PathVariable Integer stageId
    );
}

