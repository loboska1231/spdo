package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.PlanningController;
import org.spdo.backend.dtos.onRequest.PlanningRequestDto;
import org.spdo.backend.dtos.onResponse.PlanningCalculationResponseDto;
import org.spdo.backend.dtos.onResponse.PlanningResponseDto;
import org.spdo.backend.dtos.onResponse.QueueResponseDto;
import org.spdo.backend.services.PlanningService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class PlanningControllerImpl implements PlanningController {
    private final PlanningService planningService;

    @Override
    public ResponseEntity<PlanningCalculationResponseDto> calculate(PlanningRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<PlanningResponseDto> generate(Integer lifecycleId) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<PlanningResponseDto>> getPlan(Integer lifecycleId) {
        return null;
    }

    @Override
    public ResponseEntity<PlanningResponseDto> rebuild(Integer lifecycleId) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<List<QueueResponseDto>>> getQueue(Integer lifecycleId) {
        return null;
    }
}
