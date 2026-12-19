package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.onRequest.MachineRequestDto;
import org.spdo.backend.dtos.onResponse.MachineResponseDto;
import org.spdo.backend.dtos.onResponse.StageHistoryResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequestMapping("/api/v1/machines")
public interface MachineController {

    @PostMapping
    ResponseEntity<MachineResponseDto> create(
            @Valid @RequestBody MachineRequestDto request
    );

    @GetMapping
    ResponseEntity<List<MachineResponseDto>> getAll();

    @GetMapping("/{id}")
    ResponseEntity<Optional<MachineResponseDto>> getById(
            @PathVariable Integer id
    );

    @PutMapping("/{id}")
    ResponseEntity<Optional<MachineResponseDto>> update(
            @PathVariable Integer id,
            @Valid @RequestBody MachineRequestDto request
    );

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(
            @PathVariable Integer id
    );

    @PatchMapping("/{id}/deactivate")
    ResponseEntity<Optional<MachineResponseDto>> deactivate(
            @PathVariable Integer id
    );

    @PatchMapping("/{id}/activate")
    ResponseEntity<Optional<MachineResponseDto>> activate(
            @PathVariable Integer id
    );

    @GetMapping("/{id}/history")
    ResponseEntity<Optional<List<StageHistoryResponseDto>>> getHistory(
            @PathVariable Integer id
    );
}
