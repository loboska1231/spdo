package org.spdo.backend.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.spdo.backend.dtos.request.MachineRequest;
import org.spdo.backend.dtos.response.MachineResponse;
import org.spdo.backend.dtos.response.MachineStatusResponse;
import org.spdo.backend.models.Machine;
import org.spdo.backend.models.StageHistory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Mapper(componentModel = "spring")
public interface MachineMapper {
    @Mapping(target = "currentStage", source = "machine.currentStage.name")
    @Mapping(target = "lifecycleId", source = "machine.lifecycle.id")
    @Mapping(target = "expectedFinishAt", expression = "java(expectedFinishAt(activeHistory))")
    @Mapping(target = "id",source = "machine.id")
    MachineResponse toResponse(Machine machine, StageHistory activeHistory);

    @Mapping(target = "machineId", source = "machine.id")
    @Mapping(target = "machineName", source = "machine.name")
    @Mapping(target = "currentStage", source = "machine.currentStage.name")
    @Mapping(target = "expectedFinishAt", expression = "java(expectedFinishAt(activeHistory))")
    MachineStatusResponse toStatusResponse(Machine machine, StageHistory activeHistory);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentStage", ignore = true)
    @Mapping(target = "stageStartedAt", ignore = true)
    @Mapping(target = "lifecycle", ignore = true)
    Machine toEntity(MachineRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentStage", ignore = true)
    @Mapping(target = "stageStartedAt", ignore = true)
    @Mapping(target = "lifecycle", ignore = true)
    void updateEntity(MachineRequest request, @MappingTarget Machine machine);

    default Instant expectedFinishAt(StageHistory activeHistory) {
        if (activeHistory == null || activeHistory.getStartedAt() == null
                || activeHistory.getDurationHoursSnapshot() == null) {
            return null;
        }
        return activeHistory.getStartedAt().plus(
                activeHistory.getDurationHoursSnapshot(), ChronoUnit.HOURS
        );
    }
}
