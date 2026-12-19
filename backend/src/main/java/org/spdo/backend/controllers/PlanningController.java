package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.request.PlanningRequest;
import org.spdo.backend.dtos.response.PlanningCalculationResponse;
import org.spdo.backend.dtos.response.PlanningResponse;
import org.spdo.backend.dtos.response.QueueResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/api/v1/planning")
public interface PlanningController {

    @PostMapping("/calculate")
    ResponseEntity<PlanningCalculationResponse> calculate(
            @Valid @RequestBody PlanningRequest request
    );

    @PostMapping("/{lifecycleId}/generate")
    ResponseEntity<PlanningResponse> generate(
            @PathVariable Integer lifecycleId
    );

    @GetMapping("/{lifecycleId}")
    ResponseEntity<Optional<PlanningResponse>> getPlan(
            @PathVariable Integer lifecycleId
    );

    @PostMapping("/{lifecycleId}/rebuild")
    ResponseEntity<PlanningResponse> rebuild(
            @PathVariable Integer lifecycleId
    );

    @GetMapping("/{lifecycleId}/queue")
    ResponseEntity<Optional<List<QueueResponse>>> getQueue(
            @PathVariable Integer lifecycleId
    );
}
