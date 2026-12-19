package org.spdo.backend.services.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.dtos.response.*;
import org.spdo.backend.mappers.MachineMapper;
import org.spdo.backend.mappers.QueueMapper;
import org.spdo.backend.mappers.StageMapper;
import org.spdo.backend.models.Machine;
import org.spdo.backend.models.QueueObj;
import org.spdo.backend.models.Stage;
import org.spdo.backend.models.StageHistory;
import org.spdo.backend.models.enums.MachineStatus;
import org.spdo.backend.repository.*;
import org.spdo.backend.services.MonitoringService;
import org.spdo.backend.services.ResourceService;
import org.spdo.backend.support.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MonitoringServiceImpl implements MonitoringService {
    private final MachinesRepository machineRepository;
    private final QueuesRepository queueRepository;
    private final StagesRepository stageRepository;
    private final LifecyclesRepository lifecycleRepository;
    private final StageHistoriesRepository historyRepository;
    private final MachineMapper machineMapper;
    private final QueueMapper queueMapper;
    private final StageMapper stageMapper;
    private final ResourceService resourceService;

    @Override
    public DashboardResponse getDashboard() {
        List<Machine> machines = machineRepository.findAll();
        Map<MachineStatus, Long> counts = machines.stream()
                .collect(Collectors.groupingBy(Machine::getStatus, Collectors.counting()));
        return new DashboardResponse(
                machines.size(), count(counts, MachineStatus.WORKING),
                count(counts, MachineStatus.MAINTENANCE), count(counts, MachineStatus.RESERVE),
                count(counts, MachineStatus.WAITING_RESOURCE), count(counts, MachineStatus.INACTIVE)
        );
    }

    @Override
    public List<MachineStatusResponse> getMachineStatuses() {
        return machineRepository.findAll().stream()
                .map(machine -> machineMapper.toStatusResponse(machine, activeHistory(machine.getId())))
                .toList();
    }

    @Override
    public List<TransitionResponse> getUpcomingTransitions() {
        List<Machine> activeMachines = machineRepository.findAll().stream()
                .filter(machine -> machine.getStatus() == MachineStatus.WORKING
                        || machine.getStatus() == MachineStatus.MAINTENANCE)
                .toList();

        Map<Integer, List<Stage>> stagesByLifecycle = activeMachines.stream()
                .map(machine -> machine.getLifecycle().getId())
                .distinct()
                .collect(Collectors.toMap(Function.identity(),
                        stageRepository::findAllByLifecycle_IdOrderByOrderNumberAsc)
                );

        return activeMachines.stream()
                .map(machine -> {
                    StageHistory active = activeHistory(machine.getId());
                    if (active == null || active.getDurationHoursSnapshot() == null
                            || machine.getCurrentStage() == null) return null;
                    List<Stage> stages = stagesByLifecycle.get(machine.getLifecycle().getId());
                    int index = -1;
                    for (int i = 0; i < stages.size(); i++) {
                        if (stages.get(i).getId().equals(machine.getCurrentStage().getId())) {
                            index = i;
                            break;
                        }
                    }
                    if (index < 0) return null;
                    Stage next = stages.get((index + 1) % stages.size());
                    Instant transitionAt = active.getStartedAt()
                            .plusSeconds(active.getDurationHoursSnapshot() * 3600L);
                    return new TransitionResponse(machine.getId(), machine.getName(),
                            machine.getCurrentStage().getName(), next.getName(),
                            transitionAt
                    );
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(TransitionResponse::transitionAt))
                .toList();
    }

    @Override
    public List<QueueResponse> getQueue() {
        return queueRepository.findAllByOrderByCreatedAtAsc().stream()
                .sorted(Comparator.comparing((QueueObj q) -> q.getLifecycle().getId())
                        .thenComparing(QueueObj::getPosition))
                .map(queueMapper::toResponse)
                .toList();
    }

    @Override
    public ResourceResponse getResourceStatus(Integer lifecycleId) {
        if (!lifecycleRepository.existsById(lifecycleId)) {
            throw new NotFoundException("Життєвий цикл з id=" + lifecycleId + " не знайдено.");
        }
        return resourceService.getResources(lifecycleId);
    }

    private StageHistory activeHistory(Integer machineId) {
        return historyRepository
                .findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(machineId)
                .orElse(null);
    }

    private int count(Map<MachineStatus, Long> counts, MachineStatus status) {
        return Math.toIntExact(counts.getOrDefault(status, 0L));
    }
}
