package org.spdo.backend.services.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.dtos.request.PlanningRequest;
import org.spdo.backend.dtos.response.MachineResponse;
import org.spdo.backend.dtos.response.PlanningCalculationResponse;
import org.spdo.backend.dtos.response.PlanningResponse;
import org.spdo.backend.dtos.response.QueueResponse;
import org.spdo.backend.mappers.MachineMapper;
import org.spdo.backend.mappers.QueueMapper;
import org.spdo.backend.models.Lifecycle;
import org.spdo.backend.models.Machine;
import org.spdo.backend.models.Stage;
import org.spdo.backend.models.StageHistory;
import org.spdo.backend.models.QueueObj;
import org.spdo.backend.models.enums.MachineStatus;
import org.spdo.backend.models.enums.StageType;
import org.spdo.backend.repository.*;
import org.spdo.backend.services.PlanningService;
import org.spdo.backend.support.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanningServiceImpl implements PlanningService {
    private final LifecyclesRepository lifecycleRepository;
    private final MachinesRepository machineRepository;
    private final StagesRepository stageRepository;
    private final QueuesRepository queueRepository;
    private final StageHistoriesRepository historyRepository;
    private final MachineMapper machineMapper;
    private final QueueMapper queueMapper;
    private final QueueManager queueManager;
    private final StageHistoryManager historyManager;

    @Override
    @Transactional(readOnly = true)
    public PlanningCalculationResponse calculate(PlanningRequest request) {
        Lifecycle lifecycle = findLifecycle(request.lifecycleId());
        List<Stage> stages = stagesFor(lifecycle.getId());
        LifecycleRules.validateCycle(stages);

        long workHours = LifecycleRules.totalHours(stages, StageType.WORK);
        long maintenanceHours = LifecycleRules.totalHours(stages, StageType.MAINTENANCE);
        long reserveFactor = (maintenanceHours + workHours - 1) / workHours;
        long recommended = Math.multiplyExact(lifecycle.getMinWorkingCount(), 1L + reserveFactor);
        int employees = Optional.ofNullable(request.availableEmployees())
                .orElse(lifecycle.getAvailableEmployees());
        int maxEmployeesPerStage = stages.stream()
                .filter(stage -> stage.getType() == StageType.MAINTENANCE)
                .mapToInt(Stage::getRequiredEmployees)
                .max().orElse(0);
        boolean sufficient = maxEmployeesPerStage <= employees;
        String message = sufficient
                ? "Оцінка кількості машин розрахована. Окремо перевірте пікову одночасну потребу в працівниках."
                : "Недостатньо працівників навіть для одного етапу ТО з найбільшою потребою.";

        return new PlanningCalculationResponse(
                workHours, maintenanceHours, lifecycle.getMinWorkingCount(),
                Math.toIntExact(recommended), employees, maxEmployeesPerStage,
                sufficient, message
        );
    }

    @Override
    public PlanningResponse generate(Integer lifecycleId) {
        Lifecycle lifecycle = findLifecycle(lifecycleId);
        List<Stage> stages = stagesFor(lifecycleId);
        LifecycleRules.validateCycle(stages);
        validateSingleStageResourceNeeds(lifecycle, stages);

        List<Machine> machines = machineRepository.findAllForUpdateByLifecycleId(lifecycleId);
        List<Machine> candidates = machines.stream()
                .filter(machine -> machine.getStatus() != MachineStatus.INACTIVE)
                .sorted(Comparator.comparing(Machine::getId))
                .toList();

        long alreadyStarted = candidates.stream()
                .filter(machine -> machine.getCurrentStage() != null)
                .count();
        if (alreadyStarted > 0 || !historyRepository.findAllByMachine_Lifecycle_IdAndFinishedAtIsNull(lifecycleId).isEmpty()) {
            throw new ConflictException("План уже запущений. Для зміни конфігурації використовуйте rebuild.");
        }

        int requiredWorking = lifecycle.getMinWorkingCount();
        if (candidates.size() < requiredWorking) {
            throw new ConflictException("Недостатньо машин для початкового плану: потрібно щонайменше "
                    + requiredWorking + ", доступно " + candidates.size() + ".");
        }

        Stage firstWorkStage = stages.stream()
                .filter(stage -> stage.getType() == StageType.WORK)
                .findFirst().orElseThrow();


        queueRepository.flush();
        var zone = java.time.ZoneId.of("Europe/Kyiv");
        Instant now = java.time.LocalDate.now(zone).atStartOfDay(zone).toInstant();
        if (historyRepository.existsByMachine_Lifecycle_Id(lifecycleId)) {
            throw new ConflictException("План має історію. Використайте перебудову.");
        }
        for (QueueObj entry : queueManager.getEntries(lifecycleId)) {
            queueManager.recordReserve(entry, now);
        }
        queueRepository.deleteAllByLifecycle_Id(lifecycleId);
        queueRepository.flush();
        for (int i = 0; i < candidates.size(); i++) {
            Machine machine = candidates.get(i);
            if (i < requiredWorking) {
                historyManager.start(machine, firstWorkStage, now);
            } else {
                machine.setStatus(MachineStatus.RESERVE);
                machine.setCurrentStage(null);
                machine.setStageStartedAt(null);
                machineRepository.save(machine);
                queueManager.enqueue(machine, now);
            }
        }
        machineRepository.flush();
        advanceDueStagesFor(lifecycle, Instant.now());
        return buildPlan(lifecycle, machineRepository.findAllByLifecycle_IdOrderByIdAsc(lifecycleId));
    }

    @Override
    @Transactional(readOnly = true)
    public PlanningResponse getPlan(Integer lifecycleId) {
        Lifecycle lifecycle = findLifecycle(lifecycleId);
        return buildPlan(lifecycle, machineRepository.findAllByLifecycle_IdOrderByIdAsc(lifecycleId));
    }

    @Override
    public PlanningResponse rebuild(Integer lifecycleId) {
        Lifecycle lifecycle = findLifecycle(lifecycleId);
        List<Stage> stages = stagesFor(lifecycleId);
        LifecycleRules.validateCycle(stages);
        validateSingleStageResourceNeeds(lifecycle, stages);

        List<Machine> machines = machineRepository.findAllForUpdateByLifecycleId(lifecycleId);
        Map<Integer, Stage> validStages = stages.stream()
                .collect(Collectors.toMap(Stage::getId, Function.identity()));

        for (Machine machine : machines) {
            validateMachineState(machine, validStages);
        }

        // Do not reset currentStage, stageStartedAt or StageHistory.
        // The duration snapshot in the open history keeps already-started stages unchanged.
        queueManager.rebuild(lifecycleId, machines);
        return buildPlan(lifecycle, machines);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QueueResponse> getQueue(Integer lifecycleId) {
        findLifecycle(lifecycleId);
        return queueManager.getEntries(lifecycleId)
                .stream()
                .map(queueMapper::toResponse)
                .toList();
    }

    @Override
    public void rebalance(Integer lifecycleId) {
        Lifecycle lifecycle = findLifecycle(lifecycleId);
        List<Stage> stages = stagesFor(lifecycleId);
        if (stages.isEmpty()) return; // A lifecycle may be configured before its plan is generated.

        List<Machine> machines = machineRepository.findAllForUpdateByLifecycleId(lifecycleId);
        boolean planStarted = machines.stream().anyMatch(machine ->
                machine.getStatus() == MachineStatus.WORKING
                        || machine.getStatus() == MachineStatus.MAINTENANCE
                        || machine.getStatus() == MachineStatus.WAITING_RESOURCE)
                || historyRepository.existsByMachine_Lifecycle_Id(lifecycleId);
        if (!planStarted) return;

        LifecycleRules.validateCycle(stages);
        rebalanceInternal(lifecycle, stages, machines);
    }

    @Override
    public void advanceDueStages() {
        Instant now = Instant.now();
        for (Lifecycle lifecycle : lifecycleRepository.findAll()) {
            advanceDueStagesFor(lifecycle, now);
        }
    }

    private void advanceDueStagesFor(Lifecycle lifecycle, Instant now) {
            List<Stage> stages = stagesFor(lifecycle.getId());
            if (stages.isEmpty()) return;

            List<Machine> machines = machineRepository.findAllForUpdateByLifecycleId(lifecycle.getId());
            boolean planStarted = machines.stream().anyMatch(machine ->
                    machine.getStatus() == MachineStatus.WORKING
                            || machine.getStatus() == MachineStatus.MAINTENANCE
                            || machine.getStatus() == MachineStatus.WAITING_RESOURCE)
                    || historyRepository.existsByMachine_Lifecycle_Id(lifecycle.getId());
            if (!planStarted) return;

            LifecycleRules.validateCycle(stages);
            Map<Integer, Integer> stageIndex = new HashMap<>();
            for (int i = 0; i < stages.size(); i++) stageIndex.put(stages.get(i).getId(), i);

            List<Machine> active = machines.stream()
                    .filter(machine -> machine.getStatus() == MachineStatus.WORKING
                            || machine.getStatus() == MachineStatus.MAINTENANCE)
                    .sorted(Comparator
                            .comparing((Machine machine) -> historyRepository
                                    .findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(machine.getId())
                                    .map(history -> history.getStartedAt().plusSeconds(
                                            history.getDurationHoursSnapshot() * 3600L))
                                    .orElse(Instant.MAX))
                            .thenComparing(Machine::getId))
                    .toList();

            for (Machine machine : active) {
                processDueStages(machine, lifecycle, stages, stageIndex, now);
            }
            startWaitingMaintenance(lifecycle, machines, now);
            rebalanceInternal(lifecycle, stages, machines);
            queueManager.rebuild(lifecycle.getId(), machines);
    }

    private void processDueStages(Machine machine, Lifecycle lifecycle, List<Stage> stages,
                                  Map<Integer, Integer> stageIndex, Instant now) {
        int iterations = 0;
        while (machine.getStatus() == MachineStatus.WORKING
                || machine.getStatus() == MachineStatus.MAINTENANCE) {
            if (++iterations > 1000) {
                throw new ConflictException("Забагато переходів за один запуск планувальника.");
            }
            StageHistory active = historyRepository
                    .findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(machine.getId())
                    .orElse(null);
            if (active == null || active.getDurationHoursSnapshot() == null) {
                throw new ConflictException("Для активної машини не знайдено відкритий запис історії.");
            }
            Instant finishAt = active.getStartedAt().plusSeconds(active.getDurationHoursSnapshot() * 3600L);
            if (now.isBefore(finishAt)) return;

            Stage currentStage = machine.getCurrentStage();
            if (currentStage == null) {
                throw new ConflictException("Для активної машини не визначено поточний етап.");
            }
            Integer currentIndex = stageIndex.get(currentStage.getId());
            if (currentIndex == null) throw new ConflictException("Поточний етап відсутній у конфігурації.");
            Stage nextStage = stages.get((currentIndex + 1) % stages.size());
            MachineStatus previousStatus = machine.getStatus();
            historyManager.finish(machine, finishAt);

            if (nextStage.getType() == StageType.MAINTENANCE) {
                if (canStartMaintenance(lifecycle, nextStage)) {
                    historyManager.start(machine, nextStage, finishAt);
                    if (previousStatus == MachineStatus.WORKING) {
                        rebalanceInternal(lifecycle, stages,
                                machineRepository.findAllForUpdateByLifecycleId(lifecycle.getId()), finishAt);
                    }
                } else {
                    machine.setStatus(MachineStatus.WAITING_RESOURCE);
                    machine.setCurrentStage(nextStage);
                    machine.setStageStartedAt(null);
                    machineRepository.save(machine);
                    if (previousStatus == MachineStatus.WORKING) {
                        rebalanceInternal(lifecycle, stages,
                                machineRepository.findAllForUpdateByLifecycleId(lifecycle.getId()), finishAt);
                    }
                    return;
                }
            } else if (previousStatus == MachineStatus.MAINTENANCE) {
                long workingCount = machineRepository.countByLifecycle_IdAndStatus(
                        lifecycle.getId(), MachineStatus.WORKING);
                if (workingCount >= lifecycle.getMinWorkingCount()) {
                    machine.setStatus(MachineStatus.RESERVE);
                    machine.setCurrentStage(null);
                    machine.setStageStartedAt(null);
                    machineRepository.save(machine);
                    queueManager.enqueue(machine, finishAt);
                    return;
                }
                historyManager.start(machine, nextStage, finishAt);
            } else {
                historyManager.start(machine, nextStage, finishAt);
            }
        }
    }

    private void startWaitingMaintenance(Lifecycle lifecycle, List<Machine> machines, Instant now) {
        machines.stream()
                .filter(machine -> machine.getStatus() == MachineStatus.WAITING_RESOURCE
                        && machine.getCurrentStage() != null)
                .sorted(Comparator.comparing(Machine::getId))
                .forEach(machine -> {
                    if (canStartMaintenance(lifecycle, machine.getCurrentStage())) {
                        historyManager.start(machine, machine.getCurrentStage(), now);
                    }
                });
    }

    private boolean canStartMaintenance(Lifecycle lifecycle, Stage stage) {
        int busy = historyRepository.findAllByMachine_Lifecycle_IdAndFinishedAtIsNull(lifecycle.getId())
                .stream()
                .filter(history -> history.getStage().getType() == StageType.MAINTENANCE)
                .mapToInt(StageHistory::getRequiredEmployeesSnapshot)
                .sum();
        return busy + stage.getRequiredEmployees() <= lifecycle.getAvailableEmployees();
    }

    private void rebalanceInternal(Lifecycle lifecycle, List<Stage> stages, List<Machine> machines) {
        rebalanceInternal(lifecycle, stages, machines, Instant.now());
    }

    private void rebalanceInternal(Lifecycle lifecycle, List<Stage> stages,
                                   List<Machine> machines, Instant startAt) {
        long working = machines.stream().filter(machine -> machine.getStatus() == MachineStatus.WORKING).count();
        if (working >= lifecycle.getMinWorkingCount()) return;
        Stage firstWorkStage = stages.stream()
                .filter(stage -> stage.getType() == StageType.WORK)
                .findFirst().orElseThrow();

        while (working < lifecycle.getMinWorkingCount()) {
            List<QueueObj> queue =
                    queueRepository.findAllByLifecycle_IdOrderByPositionAsc(lifecycle.getId());
            if (queue.isEmpty()) break;

            QueueObj first = queue.getFirst();
            Machine reserve = first.getMachine();
            queueManager.recordReserve(first, startAt);
            queueRepository.delete(first);
            queueRepository.flush();
            queueManager.normalize(lifecycle.getId());

            if (reserve.getStatus() != MachineStatus.RESERVE) continue;
            historyManager.start(reserve, firstWorkStage, startAt);
            working++;
        }
    }

    private void validateMachineState(Machine machine, Map<Integer, Stage> validStages) {
        Stage current = machine.getCurrentStage() == null
                ? null : validStages.get(machine.getCurrentStage().getId());
        if (machine.getCurrentStage() != null && current == null) {
            throw new ConflictException("Поточний етап машини " + machine.getName()
                    + " не належить її життєвому циклу.");
        }
        StageHistory activeHistory = historyRepository
                .findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(machine.getId())
                .orElse(null);

        switch (machine.getStatus()) {
            case WORKING -> {
                if (current == null || current.getType() != StageType.WORK
                        || machine.getStageStartedAt() == null || activeHistory == null
                        || !activeHistory.getStage().getId().equals(current.getId())) {
                    throw new ConflictException("Некоректний стан WORKING для машини " + machine.getName() + ".");
                }
            }
            case MAINTENANCE -> {
                if (current == null || current.getType() != StageType.MAINTENANCE
                        || machine.getStageStartedAt() == null || activeHistory == null
                        || !activeHistory.getStage().getId().equals(current.getId())) {
                    throw new ConflictException("Некоректний стан MAINTENANCE для машини " + machine.getName() + ".");
                }
            }
            case WAITING_RESOURCE -> {
                if (current == null || current.getType() != StageType.MAINTENANCE
                        || machine.getStageStartedAt() != null || activeHistory != null) {
                    throw new ConflictException("Некоректний стан WAITING_RESOURCE для машини " + machine.getName() + ".");
                }
            }
            case RESERVE, INACTIVE -> {
                if (current != null || machine.getStageStartedAt() != null || activeHistory != null) {
                    throw new ConflictException("Машина " + machine.getName()
                            + " у стані RESERVE/INACTIVE не повинна мати активного етапу.");
                }
            }
        }
    }

    private void validateSingleStageResourceNeeds(Lifecycle lifecycle, List<Stage> stages) {
        int maxRequired = stages.stream()
                .filter(stage -> stage.getType() == StageType.MAINTENANCE)
                .mapToInt(Stage::getRequiredEmployees)
                .max().orElse(0);
        if (maxRequired > lifecycle.getAvailableEmployees()) {
            throw new ConflictException("Для одного з етапів ТО потрібно " + maxRequired
                    + " працівників, але доступно лише " + lifecycle.getAvailableEmployees() + ".");
        }
    }

    private PlanningResponse buildPlan(Lifecycle lifecycle, List<Machine> machines) {
        List<MachineResponse> machineResponses = machines.stream()
                .map(machine -> {
                    StageHistory active = historyRepository
                            .findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(machine.getId())
                            .orElse(null);
                    return machineMapper.toResponse(machine, active);
                })
                .toList();

        Map<MachineStatus, Long> counts = machines.stream()
                .collect(Collectors.groupingBy(Machine::getStatus, Collectors.counting()));
        int activeFleet = Math.toIntExact(machines.stream()
                .filter(machine -> machine.getStatus() != MachineStatus.INACTIVE).count());
        Integer recommended = recommendedMachineCount(lifecycle, lifecycle.getId());
        int shortage = recommended == null ? 0 : Math.max(0, recommended - activeFleet);
        String warning = recommended == null
                ? "Не вдалося розрахувати рекомендацію: перевір конфігурацію етапів життєвого циклу."
                : shortage > 0
                    ? "Парк машин менший за розрахункову рекомендацію на " + shortage + " машин(и). Мінімум K може не підтримуватися під час ТО."
                    : "Розрахункова кількість машин наявна; формула є оцінкою, а не гарантією здійсненності графіка.";

        return new PlanningResponse(
                lifecycle.getId(), lifecycle.getVersion(), recommended, shortage, warning,
                count(counts, MachineStatus.WORKING),
                count(counts, MachineStatus.MAINTENANCE),
                count(counts, MachineStatus.RESERVE),
                count(counts, MachineStatus.WAITING_RESOURCE),
                count(counts, MachineStatus.INACTIVE),
                machineResponses
        );
    }

    private Integer recommendedMachineCount(Lifecycle lifecycle, Integer lifecycleId) {
        List<Stage> stages = stagesFor(lifecycleId);
        if (stages.isEmpty()) return null;
        try {
            LifecycleRules.validateCycle(stages);
            long work = LifecycleRules.totalHours(stages, StageType.WORK);
            long maintenance = LifecycleRules.totalHours(stages, StageType.MAINTENANCE);
            long count = (long) lifecycle.getMinWorkingCount()
                    * (1L + (maintenance + work - 1) / work);
            return Math.toIntExact(count);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private int count(Map<MachineStatus, Long> counts, MachineStatus status) {
        return Math.toIntExact(counts.getOrDefault(status, 0L));
    }

    private Lifecycle findLifecycle(Integer id) {
        return lifecycleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Життєвий цикл з id=" + id + " не знайдено."));
    }

    private List<Stage> stagesFor(Integer lifecycleId) {
        return stageRepository.findAllByLifecycle_IdOrderByOrderNumberAsc(lifecycleId);
    }
}
