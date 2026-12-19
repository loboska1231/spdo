package org.spdo.backend.services;



import org.spdo.backend.dtos.request.LifecycleRequest;
import org.spdo.backend.dtos.request.StageRequest;
import org.spdo.backend.dtos.response.LifecycleResponse;
import org.spdo.backend.dtos.response.StageResponse;

import java.util.List;

public interface LifecycleService {
    LifecycleResponse create(LifecycleRequest request);
    List<LifecycleResponse> getAll();
    LifecycleResponse getById(Integer id);
    LifecycleResponse update(Integer id, LifecycleRequest request);
    void delete(Integer id);
    StageResponse addStage(Integer lifecycleId, StageRequest request);
    StageResponse updateStage(Integer lifecycleId, Integer stageId, StageRequest request);
    void deleteStage(Integer lifecycleId, Integer stageId);
}
