package org.spdo.backend.repository;

import org.spdo.backend.models.Stage;
import org.spdo.backend.models.StageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StageHistoriesRepository extends JpaRepository<StageHistory, Integer> {
}
