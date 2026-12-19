package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.onRequest.ResourceRequestDto;
import org.spdo.backend.dtos.onResponse.ResourceResponseDto;
import org.spdo.backend.dtos.onResponse.ResourceValidationResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/v1/resources")
public interface ResourceController {

    @PutMapping("/employees")
    ResponseEntity<ResourceResponseDto> updateAvailableEmployees(
            @Valid @RequestBody ResourceRequestDto request
    );

    @GetMapping
    ResponseEntity<ResourceResponseDto> getResources();

    @PostMapping("/validate/{lifecycleId}")
    ResponseEntity<ResourceValidationResponseDto> validate(
            @PathVariable Integer lifecycleId
    );
}
