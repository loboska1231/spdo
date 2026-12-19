package org.spdo.backend.controllers;

import org.spdo.backend.dtos.onResponse.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping("/api/v1/monitoring")
public interface MonitoringController {

    @GetMapping("/dashboard")
    ResponseEntity<DashboardResponseDto> getDashboard();

    @GetMapping("/machines")
    ResponseEntity<List<MachineStatusResponseDto>> getMachineStatuses();

    @GetMapping("/upcoming-transitions")
    ResponseEntity<List<TransitionResponseDto>> getUpcomingTransitions();

    @GetMapping("/queue")
    ResponseEntity<List<QueueResponseDto>> getQueue();

    @GetMapping("/resources")
    ResponseEntity<ResourceResponseDto> getResourceStatus();
}
