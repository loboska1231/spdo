package org.spdo.backend.services;


import org.spdo.backend.dtos.request.MachineRequest;
import org.spdo.backend.dtos.response.MachineResponse;
import org.spdo.backend.dtos.response.StageHistoryResponse;

import java.util.List;

public interface MachineService {
    MachineResponse create(MachineRequest request);
    List<MachineResponse> getAll();
    MachineResponse getById(Integer id);
    MachineResponse update(Integer id, MachineRequest request);
    void delete(Integer id);
    MachineResponse deactivate(Integer id);
    MachineResponse activate(Integer id);
    List<StageHistoryResponse> getHistory(Integer id);
}
