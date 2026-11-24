package com.philosophers;

import org.springframework.stereotype.Service;

@Service
public class PhilosopherStatusService {

    private final StatusUpdateRepo statusUpdateRepo;
    private final ConsoleDashboard dashboard;

    public PhilosopherStatusService(StatusUpdateRepo statusUpdateRepo, ConsoleDashboard dashboard) {
        this.statusUpdateRepo = statusUpdateRepo;
        this.dashboard = dashboard;
    }

    public void updateStatus(PhilosopheStatusUpdateDto update) {
        statusUpdateRepo.save(PhilosopherStatusUpdateMapper.INSTANCE.toEntity(update));
        dashboard.render(statusUpdateRepo.findLatestStatusOfEachPhilosopher());
    }
}
