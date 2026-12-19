package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.ResourceController;
import org.spdo.backend.dtos.onRequest.ResourceRequestDto;
import org.spdo.backend.dtos.onResponse.ResourceResponseDto;
import org.spdo.backend.dtos.onResponse.ResourceValidationResponseDto;
import org.spdo.backend.services.ResourceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ResourceControllerImpl implements ResourceController {
    private final ResourceService resourceService;

    @Override
    public ResponseEntity<ResourceResponseDto> updateAvailableEmployees(ResourceRequestDto request) {
        return null;
    }

    @Override
    public ResponseEntity<ResourceResponseDto> getResources() {
        return null;
    }

    @Override
    public ResponseEntity<ResourceValidationResponseDto> validate(Integer lifecycleId) {
        return null;
    }
}
