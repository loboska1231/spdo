package org.spdo.backend.controllers;

import org.spdo.backend.dtos.response.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping("/api/v1/monitoring")
public interface MonitoringController {

    @GetMapping("/dashboard")
    ResponseEntity<DashboardResponse> getDashboard();

    @GetMapping("/machines")
    ResponseEntity<List<MachineStatusResponse>> getMachineStatuses();

    @GetMapping("/upcoming-transitions")
    ResponseEntity<List<TransitionResponse>> getUpcomingTransitions();

    @GetMapping("/queue")
    ResponseEntity<List<QueueResponse>> getQueue();

    @GetMapping("/resources/{id}")
    ResponseEntity<ResourceResponse> getResourceStatus(
            @PathVariable
            Integer id
    );
}
