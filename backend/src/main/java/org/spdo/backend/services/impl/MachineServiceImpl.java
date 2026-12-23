package org.spdo.backend.services.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.dtos.request.MachineRequest;
import org.spdo.backend.dtos.response.MachineResponse;
import org.spdo.backend.dtos.response.StageHistoryResponse;
import org.spdo.backend.mappers.MachineMapper;
import org.spdo.backend.mappers.StageHistoryMapper;
import org.spdo.backend.models.Lifecycle;
import org.spdo.backend.models.Machine;
import org.spdo.backend.models.StageHistory;
import org.spdo.backend.models.enums.MachineStatus;
import org.spdo.backend.repository.LifecyclesRepository;
import org.spdo.backend.repository.MachinesRepository;
import org.spdo.backend.repository.StageHistoriesRepository;
import org.spdo.backend.services.MachineService;
import org.spdo.backend.services.PlanningService;
import org.spdo.backend.support.ConflictException;
import org.spdo.backend.support.NotFoundException;
import org.spdo.backend.support.QueueManager;
import org.spdo.backend.support.StageHistoryManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MachineServiceImpl implements MachineService {
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    private final MachinesRepository machineRepository;
    private final LifecyclesRepository lifecycleRepository;
    private final StageHistoriesRepository historyRepository;
    private final MachineMapper machineMapper;
    private final StageHistoryMapper historyMapper;
    private final QueueManager queueManager;
    private final StageHistoryManager historyManager;
    private final PlanningService planningService;

    @Override
    public MachineResponse create(MachineRequest request) {
        if (machineRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("Машина з такою назвою вже існує.");
        }
        Lifecycle lifecycle = lifecycleRepository.findById(request.lifecycleId())
                .orElseThrow(() -> new NotFoundException("Життєвий цикл не знайдено."));

        Machine machine = machineMapper.toEntity(request);
        machine.setLifecycle(lifecycle);
        machine.setStatus(MachineStatus.RESERVE);
        machine = machineRepository.save(machine);
        queueManager.enqueue(machine);

        // If a plan already has active machines, the new machine joins the reserve
        // and may be promoted if the number of working machines is below K.
        planningService.rebalance(lifecycle.getId());
        return toResponse(machine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MachineResponse> getAll() {
        return machineRepository.listIncludingArchive().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MachineResponse getById(Integer id) {
        return toResponse(findMachine(id));
    }

    @Override
    public MachineResponse update(Integer id, MachineRequest request) {
        Machine machine = findMachine(id);
        if (!machine.getLifecycle().getId().equals(request.lifecycleId())) {
            throw new ConflictException("Змінювати життєвий цикл машини після її реєстрації не дозволено.");
        }
        boolean duplicateName = machineRepository.existsByNameIgnoreCase(request.name())
                && !machine.getName().equalsIgnoreCase(request.name());
        if (duplicateName) throw new ConflictException("Машина з такою назвою вже існує.");

        machineMapper.updateEntity(request, machine);
        return toResponse(machineRepository.save(machine));
    }

    @Override
    public void delete(Integer id) {
        Machine machine = lockMachine(id);
        deactivateLocked(machine);
        machine.setArchived(true);
        machineRepository.save(machine);
    }

    private Machine lockMachine(Integer id) {
        Integer cycle = findMachine(id).getLifecycle().getId();
        return machineRepository.findAllForUpdateByLifecycleId(cycle).stream()
                .filter(m -> m.getId().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Машину не знайдено"));
    }

    @Override
    public MachineResponse deactivate(Integer id) {
        return deactivateLocked(lockMachine(id));
    }

    private MachineResponse deactivateLocked(Machine machine) {
        if (machine.getStatus() == MachineStatus.INACTIVE) return toResponse(machine);
        Integer id = machine.getId();
        Integer lifecycleId = machine.getLifecycle().getId();
        historyManager.finish(machine, Instant.now());
        queueManager.remove(id, lifecycleId);
        machine.setStatus(MachineStatus.INACTIVE);
        machine.setCurrentStage(null);
        machine.setStageStartedAt(null);
        machineRepository.save(machine);

        planningService.rebalance(lifecycleId);
        // If the machine was in maintenance, the scheduled planner will use the freed capacity
        // to start WAITING_RESOURCE machines on its next pass.
        return toResponse(machine);
    }

    @Override
    public MachineResponse activate(Integer id) {
        Machine machine = lockMachine(id);
        if (machine.getStatus() != MachineStatus.INACTIVE) return toResponse(machine);
        machine.setStatus(MachineStatus.RESERVE);
        machine.setCurrentStage(null);
        machine.setStageStartedAt(null);
        machineRepository.save(machine);
        queueManager.enqueue(machine);
        planningService.rebalance(machine.getLifecycle().getId());
        return toResponse(machineRepository.findById(id).orElseThrow());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StageHistoryResponse> getHistory(Integer id) {
        findMachine(id);
        var rows = new java.util.ArrayList<>(historyRepository.findAllByMachine_IdOrderByStartedAtAsc(id)
                .stream().map(historyMapper::toResponse).toList());
        rows.addAll(jdbc.query("select entered_at,left_at from reserve_history where machine_id=?",
                (rs, index) -> new StageHistoryResponse(-index-1, "Резерв",
                        rs.getTimestamp(1).toInstant(), rs.getTimestamp(2).toInstant(), 0, 0, true, null), id));
        rows.sort(java.util.Comparator.comparing(StageHistoryResponse::startedAt));
        return rows;
    }

    private Machine findMachine(Integer id) {
        return machineRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Машину з id=" + id + " не знайдено."));
    }

    private MachineResponse toResponse(Machine machine) {
        StageHistory activeHistory = historyRepository
                .findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(machine.getId())
                .orElse(null);
        return machineMapper.toResponse(machine, activeHistory);
    }
}
