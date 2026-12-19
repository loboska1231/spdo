package org.spdo.backend.services;

import org.spdo.backend.dtos.request.ResourceRequest;
import org.spdo.backend.dtos.response.ResourceResponse;
import org.spdo.backend.dtos.response.ResourceValidationResponse;

public interface ResourceService {
    ResourceResponse updateAvailableEmployees(Integer lifecycleId, ResourceRequest request);
    ResourceResponse getResources(Integer lifecycleId);
    ResourceValidationResponse validate(Integer lifecycleId);
}
