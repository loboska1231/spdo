package org.spdo.backend.scheduler;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.services.PlanningService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LifecycleScheduler {
    private final PlanningService planningService;

    @Scheduled(fixedDelayString = "${planner.transition-check-ms:60000}")
    public void processTransitions() {
        planningService.advanceDueStages();
    }
}
