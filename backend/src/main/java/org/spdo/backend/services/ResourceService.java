package org.spdo.backend.services;

import org.spdo.backend.dtos.onRequest.ResourceRequestDto;
import org.spdo.backend.dtos.onResponse.ResourceResponseDto;
import org.spdo.backend.dtos.onResponse.ResourceValidationResponseDto;

public interface ResourceService {

    ResourceResponseDto updateAvailableEmployees(
            ResourceRequestDto request
    );

    ResourceResponseDto getResources();

    ResourceValidationResponseDto validate(Integer lifecycleId);
}
