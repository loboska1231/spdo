package org.spdo.backend.services.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.dtos.request.ResourceRequest;
import org.spdo.backend.dtos.response.ResourceResponse;
import org.spdo.backend.dtos.response.ResourceValidationResponse;
import org.spdo.backend.models.Lifecycle;
import org.spdo.backend.models.Stage;
import org.spdo.backend.models.StageHistory;
import org.spdo.backend.models.enums.StageType;
import org.spdo.backend.repository.LifecyclesRepository;
import org.spdo.backend.repository.StageHistoriesRepository;
import org.spdo.backend.repository.StagesRepository;
import org.spdo.backend.services.ResourceService;
import org.spdo.backend.support.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ResourceServiceImpl implements ResourceService {
    private final LifecyclesRepository lifecycleRepository;
    private final StagesRepository stageRepository;
    private final StageHistoriesRepository historyRepository;

    @Override
    public ResourceResponse updateAvailableEmployees(Integer lifecycleId, ResourceRequest request) {
        Lifecycle lifecycle = findLifecycle(lifecycleId).orElseThrow();
        int busy = busyEmployees(lifecycleId);
        if (request.availableEmployees() < busy) {
            throw new ConflictException("Не можна зменшити ресурс нижче вже зайнятої кількості працівників ("
                    + busy + "). Дочекайся завершення частини етапів ТО.");
        }
        lifecycle.setAvailableEmployees(request.availableEmployees());
        lifecycle.setVersion(lifecycle.getVersion() + 1);
        lifecycleRepository.save(lifecycle);
        // An already-running maintenance stage is not interrupted. The next scheduling pass
        // will use the new capacity for all stages that have not started yet.
        return getResources(lifecycleId);
    }

    @Override
    @Transactional(readOnly = true)
    public ResourceResponse getResources(Integer lifecycleId) {
        Lifecycle lifecycle = findLifecycle(lifecycleId).orElseThrow();
        int busy = busyEmployees(lifecycleId);
        int available = lifecycle.getAvailableEmployees();
        return new ResourceResponse(lifecycleId, available, busy,
                Math.max(0, available - busy), busy <= available);
    }

    @Override
    @Transactional(readOnly = true)
    public ResourceValidationResponse validate(Integer lifecycleId) {
        Lifecycle lifecycle = findLifecycle(lifecycleId).orElseThrow();
        List<Stage> maintenanceStages = stageRepository
                .findAllByLifecycle_IdOrderByOrderNumberAsc(lifecycleId).stream()
                .filter(stage -> stage.getType() == StageType.MAINTENANCE)
                .toList();

        int currentBusy = busyEmployees(lifecycleId);
        int maximumSingleStage = maintenanceStages.stream()
                .mapToInt(Stage::getRequiredEmployees).max().orElse(0);
        int required = Math.max(currentBusy, maximumSingleStage);
        boolean valid = currentBusy <= lifecycle.getAvailableEmployees()
                && maximumSingleStage <= lifecycle.getAvailableEmployees();
        String message = valid
                ? "Поточне використання та вимоги окремих етапів відповідають доступному ресурсу. " +
                  "Це не є доказом здійсненності всього майбутнього графіка."
                : "Недостатньо працівників для поточного навантаження або одного з етапів ТО.";

        return new ResourceValidationResponse(valid, message, required, lifecycle.getAvailableEmployees());
    }

    private int busyEmployees(Integer lifecycleId) {
        return historyRepository.findAllByMachine_Lifecycle_IdAndFinishedAtIsNull(lifecycleId).stream()
                .filter(history -> history.getStage().getType() == StageType.MAINTENANCE)
                .mapToInt(StageHistory::getRequiredEmployeesSnapshot)
                .sum();
    }

    private Optional<Lifecycle> findLifecycle(Integer id) {
        return lifecycleRepository.findById(id);
    }
}
