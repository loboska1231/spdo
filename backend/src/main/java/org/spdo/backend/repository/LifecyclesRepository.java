package org.spdo.backend.repository;

import org.spdo.backend.models.Lifecycle;
import org.spdo.backend.models.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LifecyclesRepository extends JpaRepository<Lifecycle, Integer> {
    boolean existsByNameIgnoreCase(String name);
}
