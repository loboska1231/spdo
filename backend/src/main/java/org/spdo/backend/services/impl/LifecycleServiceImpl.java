package org.spdo.backend.services.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.dtos.request.LifecycleRequest;
import org.spdo.backend.dtos.request.StageRequest;
import org.spdo.backend.dtos.response.LifecycleResponse;
import org.spdo.backend.dtos.response.StageResponse;
import org.spdo.backend.mappers.LifecycleMapper;
import org.spdo.backend.mappers.StageMapper;
import org.spdo.backend.models.Lifecycle;
import org.spdo.backend.models.Stage;
import org.spdo.backend.repository.*;
import org.spdo.backend.services.LifecycleService;
import org.spdo.backend.support.ConflictException;
import org.spdo.backend.support.LifecycleRules;
import org.spdo.backend.support.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LifecycleServiceImpl implements LifecycleService {
    private final LifecyclesRepository lifecycleRepository;
    private final StagesRepository stageRepository;
    private final MachinesRepository machineRepository;
    private final StageHistoriesRepository historyRepository;
    private final QueuesRepository queueRepository;
    private final LifecycleMapper lifecycleMapper;
    private final StageMapper stageMapper;

    // durationHours and requiredEmployees in responses are effective values.
    private void configureTeam(Stage stage, StageRequest input) {
        int base = input.baseHours() == null ? input.durationHours() : input.baseHours();
        int extra = input.extraEmployees() == null ? 0 : input.extraEmployees();
        if (base < 4 || base % 4 != 0 || input.durationHours() % 4 != 0
                || extra < 0 || extra > base / 2 - 2
                || (extra > 0 && input.type() != org.spdo.backend.models.enums.StageType.MAINTENANCE)
                || input.requiredEmployees() > Integer.MAX_VALUE - extra) {
            throw new ConflictException("Перевірте тривалість і кількість додаткових працівників.");
        }
        stage.setBaseHours(base);
        stage.setExtraEmployees(extra);
        stage.setRequiredEmployees(input.requiredEmployees() + extra);
        stage.setDurationHours(base - (extra / 2) * 4);
    }

    @Override
    public LifecycleResponse create(LifecycleRequest request) {
        if (lifecycleRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("Життєвий цикл з такою назвою вже існує.");
        }
        Lifecycle lifecycle = lifecycleMapper.toEntity(request);
        lifecycle.setVersion(1);
        lifecycle.setAvailableEmployees(0);
        return lifecycleMapper.toResponse(lifecycleRepository.save(lifecycle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LifecycleResponse> getAll() {
        return lifecycleRepository.findAll().stream()
                .map(lifecycleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LifecycleResponse getById(Integer id) {
        return lifecycleMapper.toResponse(findLifecycle(id));
    }

    @Override
    public LifecycleResponse update(Integer id, LifecycleRequest request) {
        Lifecycle lifecycle = findLifecycle(id);
        boolean duplicateName = lifecycleRepository.existsByNameIgnoreCase(request.name())
                && !lifecycle.getName().equalsIgnoreCase(request.name());
        if (duplicateName) throw new ConflictException("Життєвий цикл з такою назвою вже існує.");

        lifecycleMapper.updateEntity(request, lifecycle);
        lifecycle.setVersion(lifecycle.getVersion() + 1);
        return lifecycleMapper.toResponse(lifecycleRepository.save(lifecycle));
    }

    @Override
    public void delete(Integer id) {
        Lifecycle lifecycle = findLifecycle(id);
        if (machineRepository.existsByLifecycle_Id(id)) {
            throw new ConflictException("Не можна видалити життєвий цикл, до якого прив'язані машини.");
        }
        queueCleanup(id);
        stageRepository.deleteAllByLifecycle_Id(id);
        lifecycleRepository.delete(lifecycle);
    }

    @Override
    public StageResponse addStage(Integer lifecycleId, StageRequest request) {
        Lifecycle lifecycle = findLifecycle(lifecycleId);
        if (stageRepository.existsByLifecycle_IdAndOrderNumber(lifecycleId, request.orderNumber())) {
            throw new ConflictException("Етап з таким порядковим номером вже існує.");
        }
        Stage stage = stageMapper.toEntity(request);
        configureTeam(stage, request);
        stage.setLifecycle(lifecycle);
        Stage saved = stageRepository.save(stage);
        validateActivePlanConfiguration(lifecycleId);
        incrementVersion(lifecycle);
        return stageMapper.toResponse(saved);
    }

    @Override
    public StageResponse updateStage(Integer lifecycleId, Integer stageId, StageRequest request) {
        Lifecycle lifecycle = findLifecycle(lifecycleId);
        Stage stage = stageRepository.findByIdAndLifecycle_Id(stageId, lifecycleId)
                .orElseThrow(() -> new NotFoundException("Етап не знайдено в указаному життєвому циклі."));

        if (stageRepository.existsByLifecycle_IdAndOrderNumberAndIdNot(
                lifecycleId, request.orderNumber(), stageId)) {
            throw new ConflictException("Етап з таким порядковим номером вже існує.");
        }

        boolean hasHistory = historyRepository.existsByStage_Id(stageId);
        boolean currentlyReferenced = machineRepository.existsByCurrentStage_Id(stageId);
        if ((hasHistory || currentlyReferenced) && !(stage.getType().equals(request.type())
                || !stage.getOrderNumber().equals(request.orderNumber()))) {
            throw new ConflictException(
                    "Тип і порядок етапу не можна змінювати після появи записів в історії. " +
                    "Тривалість та кількість працівників можна змінювати для наступних запусків етапу."
            );
        }

        stageMapper.updateEntity(request, stage);
        configureTeam(stage, request);
        stageRepository.saveAndFlush(stage);
        validateActivePlanConfiguration(lifecycleId);
        incrementVersion(lifecycle);
        return stageMapper.toResponse(stage);
    }

    @Override
    public void deleteStage(Integer lifecycleId, Integer stageId) {
        Lifecycle lifecycle = findLifecycle(lifecycleId);
        Stage stage = stageRepository.findByIdAndLifecycle_Id(stageId, lifecycleId)
                .orElseThrow(() -> new NotFoundException("Етап не знайдено в указаному життєвому циклі."));

        if (historyRepository.existsByStage_Id(stageId) || machineRepository.existsByCurrentStage_Id(stageId)) {
            throw new ConflictException("Етап не можна видалити, оскільки він використовується машиною або історією.");
        }

        List<Stage> remaining = stageRepository.findAllByLifecycle_IdOrderByOrderNumberAsc(lifecycleId)
                .stream().filter(item -> !item.getId().equals(stageId)).toList();
        boolean planStarted = historyRepository.existsByMachine_Lifecycle_Id(lifecycleId);
        if (planStarted) {
            if (remaining.isEmpty()) {
                throw new ConflictException("Не можна видалити останній етап життєвого циклу, який уже використовувався.");
            }
            LifecycleRules.validateCycle(remaining);
        }

        stageRepository.delete(stage);
        incrementVersion(lifecycle);
    }

    private void validateActivePlanConfiguration(Integer lifecycleId) {
        if (historyRepository.existsByMachine_Lifecycle_Id(lifecycleId)) {
            LifecycleRules.validateCycle(
                    stageRepository.findAllByLifecycle_IdOrderByOrderNumberAsc(lifecycleId)
            );
        }
    }

    private Lifecycle findLifecycle(Integer id) {
        return lifecycleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Життєвий цикл з id=" + id + " не знайдено."));
    }

    private void incrementVersion(Lifecycle lifecycle) {
        lifecycle.setVersion(lifecycle.getVersion() + 1);
        lifecycleRepository.save(lifecycle);
    }

    private void queueCleanup(Integer lifecycleId) {
        queueRepository.deleteAllByLifecycle_Id(lifecycleId);
    }
}
