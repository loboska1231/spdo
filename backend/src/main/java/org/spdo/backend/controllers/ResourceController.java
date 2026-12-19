package org.spdo.backend.controllers;

import jakarta.validation.Valid;
import org.spdo.backend.dtos.request.ResourceRequest;
import org.spdo.backend.dtos.response.ResourceResponse;
import org.spdo.backend.dtos.response.ResourceValidationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/v1/resources")
public interface ResourceController {

    @PutMapping("/employees")
    ResponseEntity<ResourceResponse> updateAvailableEmployees(
            @Valid @RequestBody ResourceRequest request
    );

    @GetMapping
    ResponseEntity<ResourceResponse> getResources();

    @PostMapping("/validate/{lifecycleId}")
    ResponseEntity<ResourceValidationResponse> validate(
            @PathVariable Integer lifecycleId
    );
}
