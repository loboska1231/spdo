package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.request.MachineRequest;
import org.spdo.backend.dtos.response.MachineResponse;
import org.spdo.backend.dtos.response.StageHistoryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/api/v1/machines")
public interface MachineController {

    @PostMapping
    ResponseEntity<MachineResponse> create(
            @Valid @RequestBody MachineRequest request
    );

    @GetMapping
    ResponseEntity<List<MachineResponse>> getAll();

    @GetMapping("/{id}")
    ResponseEntity<Optional<MachineResponse>> getById(
            @PathVariable Integer id
    );

    @PutMapping("/{id}")
    ResponseEntity<Optional<MachineResponse>> update(
            @PathVariable Integer id,
            @Valid @RequestBody MachineRequest request
    );

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(
            @PathVariable Integer id
    );

    @PatchMapping("/{id}/deactivate")
    ResponseEntity<Optional<MachineResponse>> deactivate(
            @PathVariable Integer id
    );

    @PatchMapping("/{id}/activate")
    ResponseEntity<Optional<MachineResponse>> activate(
            @PathVariable Integer id
    );

    @GetMapping("/{id}/history")
    ResponseEntity<Optional<List<StageHistoryResponse>>> getHistory(
            @PathVariable Integer id
    );
}
