package fr.jee.monitor_service.services;

import fr.jee.monitor_service.model.PhilosopheStatusUpdateDto;
import fr.jee.monitor_service.repo.StatusUpdateRepo;
import org.springframework.stereotype.Service;

@Service
public class PhilosopherStatusService {

    private final StatusUpdateRepo statusUpdateRepo;

    PhilosopherStatusService(StatusUpdateRepo statusUpdateRepo) {
        this.statusUpdateRepo = statusUpdateRepo;
    }

    public void updateStatus(PhilosopheStatusUpdateDto update) {
        
        statusUpdateRepo.
    }
}
