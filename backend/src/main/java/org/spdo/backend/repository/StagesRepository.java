package org.spdo.backend.repository;

import org.spdo.backend.models.Stage;
import org.spdo.backend.models.StageHistory;
import org.spdo.backend.models.enums.StageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StagesRepository extends JpaRepository<Stage, Integer> {
    List<Stage> findAllByLifecycle_IdOrderByOrderNumberAsc(Integer lifecycleId);
    Optional<Stage> findByIdAndLifecycle_Id(Integer id, Integer lifecycleId);
    boolean existsByLifecycle_IdAndOrderNumber(Integer lifecycleId, Integer orderNumber);
    boolean existsByLifecycle_IdAndOrderNumberAndIdNot(Integer lifecycleId, Integer orderNumber, Integer id);
    long countByLifecycle_IdAndType(Integer lifecycleId, StageType type);
    void deleteAllByLifecycle_Id(Integer lifecycleId);
}
