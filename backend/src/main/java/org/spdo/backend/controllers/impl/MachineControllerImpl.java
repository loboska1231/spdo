package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.MachineController;
import org.spdo.backend.dtos.request.MachineRequest;
import org.spdo.backend.dtos.response.MachineResponse;
import org.spdo.backend.dtos.response.StageHistoryResponse;
import org.spdo.backend.services.MachineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class MachineControllerImpl implements MachineController {
    private final MachineService machineService;
    @Override
    public ResponseEntity<MachineResponse> create(MachineRequest request) {
        return null;
    }

    @Override
    public ResponseEntity<List<MachineResponse>> getAll() {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponse>> getById(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponse>> update(Integer id, MachineRequest request) {
        return null;
    }

    @Override
    public ResponseEntity<Void> delete(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponse>> deactivate(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponse>> activate(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<List<StageHistoryResponse>>> getHistory(Integer id) {
        return null;
    }
}
