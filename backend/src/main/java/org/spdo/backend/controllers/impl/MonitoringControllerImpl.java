package org.spdo.backend.controllers.impl;

import lombok.RequiredArgsConstructor;
import org.spdo.backend.controllers.MonitoringController;
import org.spdo.backend.dtos.onResponse.*;
import org.spdo.backend.services.MonitoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MonitoringControllerImpl implements MonitoringController {
    private final MonitoringService monitoringService;

    @Override
    public ResponseEntity<DashboardResponseDto> getDashboard() {
        return null;
    }

    @Override
    public ResponseEntity<List<MachineStatusResponseDto>> getMachineStatuses() {
        return null;
    }

    @Override
    public ResponseEntity<List<TransitionResponseDto>> getUpcomingTransitions() {
        return null;
    }

    @Override
    public ResponseEntity<List<QueueResponseDto>> getQueue() {
        return null;
    }

    @Override
    public ResponseEntity<ResourceResponseDto> getResourceStatus() {
        return null;
    }
}
