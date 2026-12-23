package org.spdo.backend.repository;

import jakarta.persistence.LockModeType;
import org.spdo.backend.models.Machine;
import org.spdo.backend.models.enums.MachineStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MachinesRepository extends JpaRepository<Machine, Integer> {
    List<Machine> findAllByLifecycle_IdOrderByIdAsc(Integer lifecycleId);
    List<Machine> findAllByLifecycle_IdAndStatusOrderByIdAsc(Integer lifecycleId, MachineStatus status);
    Optional<Machine> findByIdAndLifecycle_Id(Integer id, Integer lifecycleId);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByLifecycle_Id(Integer lifecycleId);
    boolean existsByCurrentStage_Id(Integer stageId);
    long countByLifecycle_IdAndStatus(Integer lifecycleId, MachineStatus status);

    @Query(value = "select * from machines order by archived, id", nativeQuery = true)
    List<Machine> listIncludingArchive();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Machine m where m.lifecycle.id = :lifecycleId order by m.id")
    List<Machine> findAllForUpdateByLifecycleId(@Param("lifecycleId") Integer lifecycleId);
}
