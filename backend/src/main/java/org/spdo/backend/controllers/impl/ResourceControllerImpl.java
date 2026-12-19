package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.ResourceController;
import org.spdo.backend.dtos.request.ResourceRequest;
import org.spdo.backend.dtos.response.ResourceResponse;
import org.spdo.backend.dtos.response.ResourceValidationResponse;
import org.spdo.backend.services.ResourceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ResourceControllerImpl implements ResourceController {
    private final ResourceService resourceService;

    @Override
    public ResponseEntity<ResourceResponse> updateAvailableEmployees(Integer lifecycleId, ResourceRequest request) {
        return ResponseEntity.ok(resourceService.updateAvailableEmployees(lifecycleId, request));
    }

    @Override
    public ResponseEntity<ResourceResponse> getResources(Integer lifecycleId) {
        return ResponseEntity.ok(resourceService.getResources(lifecycleId));
    }

    @Override
    public ResponseEntity<ResourceValidationResponse> validate(Integer lifecycleId) {
        return ResponseEntity.ok(resourceService.validate(lifecycleId));
    }
}
