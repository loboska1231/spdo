package org.spdo.backend.support;


import org.spdo.backend.models.Stage;
import org.spdo.backend.models.enums.StageType;

import java.util.List;

/** Centralizes rules shared by lifecycle editing and planning. */
public final class LifecycleRules {
    private LifecycleRules() {}

    public static void validateCycle(List<Stage> stages) {
        if (stages == null || stages.isEmpty()) {
            throw new ConflictException("Життєвий цикл не містить етапів.");
        }
        if (stages.get(0).getType() != StageType.WORK) {
            throw new ConflictException("Перший етап життєвого циклу повинен мати тип WORK.");
        }
        if (stages.stream().noneMatch(s -> s.getType() == StageType.MAINTENANCE)) {
            throw new ConflictException("Життєвий цикл повинен містити хоча б один етап MAINTENANCE.");
        }

        boolean maintenanceStarted = false;
        for (Stage stage : stages) {
            if (stage.getType() == StageType.MAINTENANCE) {
                maintenanceStarted = true;
            } else if (maintenanceStarted) {
                throw new ConflictException(
                        "У поточній моделі всі етапи WORK мають іти перед етапами MAINTENANCE."
                );
            }
            if (stage.getDurationHours() == null || stage.getDurationHours() < 4) {
                throw new ConflictException("Тривалість кожного етапу повинна бути не меншою за 4 години.");
            }
        }
    }

    public static long totalHours(List<Stage> stages, StageType type) {
        return stages.stream()
                .filter(stage -> stage.getType() == type)
                .mapToLong(Stage::getDurationHours)
                .sum();
    }
}
