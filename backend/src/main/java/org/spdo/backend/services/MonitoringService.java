package org.spdo.backend.services;

import org.spdo.backend.dtos.response.*;

import java.util.List;

public interface MonitoringService {
    DashboardResponse getDashboard();
    List<MachineStatusResponse> getMachineStatuses();
    List<TransitionResponse> getUpcomingTransitions();
    List<QueueResponse> getQueue();
    ResourceResponse getResourceStatus(Integer lifecycleId);
}
