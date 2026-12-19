package org.spdo.backend.services;

import org.spdo.backend.dtos.onResponse.*;

import java.util.List;

public interface MonitoringService {

    DashboardResponseDto getDashboard();

    List<MachineStatusResponseDto> getMachineStatuses();

    List<TransitionResponseDto> getUpcomingTransitions();

    List<QueueResponseDto> getQueue();

    ResourceResponseDto getResourceStatus();
}
