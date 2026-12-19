package org.spdo.backend.services;


import org.spdo.backend.dtos.request.PlanningRequest;
import org.spdo.backend.dtos.response.PlanningCalculationResponse;
import org.spdo.backend.dtos.response.PlanningResponse;
import org.spdo.backend.dtos.response.QueueResponse;

import java.util.List;

public interface PlanningService {
    PlanningCalculationResponse calculate(PlanningRequest request);
    PlanningResponse generate(Integer lifecycleId);
    PlanningResponse getPlan(Integer lifecycleId);
    PlanningResponse rebuild(Integer lifecycleId);
    List<QueueResponse> getQueue(Integer lifecycleId);

    // Called after deactivation/reactivation and by the scheduled transition worker.
    void rebalance(Integer lifecycleId);
    void advanceDueStages();
}
