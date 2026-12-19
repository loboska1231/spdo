package org.spdo.backend.repository;

import org.spdo.backend.models.QueueObj;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QueuesRepository extends JpaRepository<QueueObj, Integer> {
    List<QueueObj> findAllByLifecycle_IdOrderByPositionAsc(Integer lifecycleId);
    List<QueueObj> findAllByOrderByCreatedAtAsc();
    Optional<QueueObj> findByMachine_Id(Integer machineId);
    Optional<QueueObj> findFirstByLifecycle_IdOrderByPositionDesc(Integer lifecycleId);
    boolean existsByMachine_Id(Integer machineId);
    void deleteByMachine_Id(Integer machineId);
    void deleteAllByLifecycle_Id(Integer lifecycleId);
}
