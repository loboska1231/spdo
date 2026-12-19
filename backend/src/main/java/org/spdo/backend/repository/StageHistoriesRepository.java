package org.spdo.backend.repository;

import org.spdo.backend.models.StageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StageHistoriesRepository extends JpaRepository<StageHistory, Integer> {
    List<StageHistory> findAllByMachine_IdOrderByStartedAtAsc(Integer machineId);
    List<StageHistory> findAllByMachine_Lifecycle_IdAndFinishedAtIsNull(Integer lifecycleId);
    Optional<StageHistory> findFirstByMachine_IdAndFinishedAtIsNullOrderByStartedAtDesc(Integer machineId);
    boolean existsByMachine_Id(Integer machineId);
    boolean existsByMachine_IdAndFinishedAtIsNull(Integer machineId);
    boolean existsByMachine_Lifecycle_Id(Integer lifecycleId);
    boolean existsByStage_Id(Integer stageId);

}
