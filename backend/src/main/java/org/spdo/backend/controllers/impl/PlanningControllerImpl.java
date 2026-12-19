package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.PlanningController;
import org.spdo.backend.dtos.request.PlanningRequest;
import org.spdo.backend.dtos.response.PlanningCalculationResponse;
import org.spdo.backend.dtos.response.PlanningResponse;
import org.spdo.backend.dtos.response.QueueResponse;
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
    public ResponseEntity<PlanningCalculationResponse> calculate(PlanningRequest request) {
        return ResponseEntity.ok(planningService.calculate(request));
    }

    @Override
    public ResponseEntity<PlanningResponse> generate(Integer lifecycleId) {
        return ResponseEntity.ok(planningService.generate(lifecycleId));
    }

    @Override
    public ResponseEntity<Optional<PlanningResponse>> getPlan(Integer lifecycleId) {
        return ResponseEntity.ok(Optional.of(planningService.getPlan(lifecycleId)));
    }

    @Override
    public ResponseEntity<PlanningResponse> rebuild(Integer lifecycleId) {
        return ResponseEntity.ok(planningService.rebuild(lifecycleId));
    }

    @Override
    public ResponseEntity<Optional<List<QueueResponse>>> getQueue(Integer lifecycleId) {
        return ResponseEntity.ok(Optional.of(planningService.getQueue(lifecycleId)));
    }
}
