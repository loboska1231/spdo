package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.onRequest.PlanningRequestDto;
import org.spdo.backend.dtos.onResponse.PlanningCalculationResponseDto;
import org.spdo.backend.dtos.onResponse.PlanningResponseDto;
import org.spdo.backend.dtos.onResponse.QueueResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/api/v1/planning")
public interface PlanningController {

    @PostMapping("/calculate")
    ResponseEntity<PlanningCalculationResponseDto> calculate(
            @Valid @RequestBody PlanningRequestDto request
    );

    @PostMapping("/{lifecycleId}/generate")
    ResponseEntity<PlanningResponseDto> generate(
            @PathVariable Integer lifecycleId
    );

    @GetMapping("/{lifecycleId}")
    ResponseEntity<Optional<PlanningResponseDto>> getPlan(
            @PathVariable Integer lifecycleId
    );

    @PostMapping("/{lifecycleId}/rebuild")
    ResponseEntity<PlanningResponseDto> rebuild(
            @PathVariable Integer lifecycleId
    );

    @GetMapping("/{lifecycleId}/queue")
    ResponseEntity<Optional<List<QueueResponseDto>>> getQueue(
            @PathVariable Integer lifecycleId
    );
}
