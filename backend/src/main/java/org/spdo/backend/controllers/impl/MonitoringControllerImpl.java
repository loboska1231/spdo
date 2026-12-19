package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.MonitoringController;
import org.spdo.backend.dtos.response.*;
import org.spdo.backend.services.MonitoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MonitoringControllerImpl implements MonitoringController {
    private final MonitoringService monitoringService;

    @Override
    public ResponseEntity<DashboardResponse> getDashboard() {
        return null;
    }

    @Override
    public ResponseEntity<List<MachineStatusResponse>> getMachineStatuses() {
        return null;
    }

    @Override
    public ResponseEntity<List<TransitionResponse>> getUpcomingTransitions() {
        return null;
    }

    @Override
    public ResponseEntity<List<QueueResponse>> getQueue() {
        return null;
    }

    @Override
    public ResponseEntity<ResourceResponse> getResourceStatus() {
        return null;
    }
}
