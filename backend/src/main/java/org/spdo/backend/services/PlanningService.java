package org.spdo.backend.services;

import org.spdo.backend.dtos.onRequest.PlanningRequestDto;
import org.spdo.backend.dtos.onResponse.PlanningCalculationResponseDto;
import org.spdo.backend.dtos.onResponse.PlanningResponseDto;
import org.spdo.backend.dtos.onResponse.QueueResponseDto;

import java.util.List;

public interface PlanningService {

    PlanningCalculationResponseDto calculate(
            PlanningRequestDto request
    );

    PlanningResponseDto generate(Integer lifecycleId);

    PlanningResponseDto getPlan(Integer lifecycleId);

    PlanningResponseDto rebuild(Integer lifecycleId);

    List<QueueResponseDto> getQueue(Integer lifecycleId);
}
