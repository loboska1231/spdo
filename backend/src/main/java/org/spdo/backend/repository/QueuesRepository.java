package org.spdo.backend.repository;

import org.spdo.backend.models.Queue;
import org.spdo.backend.models.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QueuesRepository extends JpaRepository<Queue, Integer> {
}
