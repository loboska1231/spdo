package org.spdo.backend.support;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.models.Machine;
import org.spdo.backend.models.Stage;
import org.spdo.backend.models.StageHistory;
import org.spdo.backend.models.enums.MachineStatus;
import org.spdo.backend.models.enums.StageType;
import org.spdo.backend.repository.MachinesRepository;
import org.spdo.backend.repository.StageHistoriesRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class StageHistoryManager {
    private final StageHistoriesRepository historyRepository;
    private final MachinesRepository machineRepository;

    @Transactional
    public void start(Machine machine, Stage stage, Instant startedAt) {
        if (historyRepository.existsByMachine_IdAndFinishedAtIsNull(machine.getId())) {
            throw new ConflictException("Для машини вже існує незавершений запис історії етапу.");
        }
        machine.setCurrentStage(stage);
        machine.setStageStartedAt(startedAt);
        machine.setStatus(stage.getType() == StageType.WORK
                ? MachineStatus.WORKING : MachineStatus.MAINTENANCE);
        machineRepository.save(machine);

        StageHistory history = new StageHistory();
        history.setMachine(machine);
        history.setStage(stage);
        history.setStartedAt(startedAt);
        history.setDurationHoursSnapshot(stage.getDurationHours());
        history.setRequiredEmployeesSnapshot(stage.getRequiredEmployees());
        history.setStageNameSnapshot(stage.getName());
        historyRepository.save(history);
    }

    @Transactional
    public void finish(Machine machine, Instant finishedAt) {
        StageHistory active = historyRepository
                .findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(machine.getId())
                .orElse(null);
        if (active == null) return;

        if (finishedAt.isBefore(active.getStartedAt())) {
            throw new ConflictException("Час завершення етапу не може бути раніше часу початку.");
        }
        active.setFinishedAt(finishedAt);
        historyRepository.save(active);
    }
}
