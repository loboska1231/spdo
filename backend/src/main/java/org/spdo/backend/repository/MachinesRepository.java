package org.spdo.backend.repository;

import org.spdo.backend.models.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MachinesRepository extends JpaRepository<Machine, Integer> {
}
