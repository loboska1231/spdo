package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.MachineController;
import org.spdo.backend.dtos.onRequest.MachineRequestDto;
import org.spdo.backend.dtos.onResponse.MachineResponseDto;
import org.spdo.backend.dtos.onResponse.StageHistoryResponseDto;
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
    public ResponseEntity<MachineResponseDto> create(MachineRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<List<MachineResponseDto>> getAll() {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponseDto>> getById(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponseDto>> update(Integer id, MachineRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<Void> delete(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponseDto>> deactivate(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<MachineResponseDto>> activate(Integer id) {
        return null;
    }

    @Override
    public ResponseEntity<Optional<List<StageHistoryResponseDto>>> getHistory(Integer id) {
        return null;
    }
}
