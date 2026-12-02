package fr.jee.monitor_service.services;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import fr.jee.monitor_service.ConsoleDashboard;
import fr.jee.monitor_service.model.PhilosopheStatusUpdateDto;
import fr.jee.monitor_service.model.PhilosopherStatusUpdate;
import fr.jee.monitor_service.model.mappers.PhilosopherStatusUpdateMapper;
import fr.jee.monitor_service.repo.StatusUpdateRepo;
import jakarta.annotation.PostConstruct;

@Service
public class PhilosopherStatusService {

    private final StatusUpdateRepo statusUpdateRepo;
    private final ConsoleDashboard dashboard;

    private final Map<String, PhilosopherStatusUpdate> latestByPhilosopher = new ConcurrentHashMap<>();

    public PhilosopherStatusService(StatusUpdateRepo statusUpdateRepo, ConsoleDashboard dashboard) {
        this.statusUpdateRepo = statusUpdateRepo;
        this.dashboard = dashboard;
    }

    @PostConstruct
    void loadInitialState() {
        statusUpdateRepo.findLatestStatusOfEachPhilosopher().forEach(this::keepIfNewer);
    }

    public void updateStatus(PhilosopheStatusUpdateDto update) {
        PhilosopherStatusUpdate entity = statusUpdateRepo.save(
                PhilosopherStatusUpdateMapper.INSTANCE.toEntity(update));

        keepIfNewer(entity);
        dashboard.render(List.copyOf(latestByPhilosopher.values()));
    }

    private void keepIfNewer(PhilosopherStatusUpdate update) {
        latestByPhilosopher.merge(update.getName(), update,
                (current, candidate) -> candidate.getTime().isBefore(current.getTime()) ? current : candidate);
    }

    public PhilosopherStatusUpdate getLatestByName(String name) {
    return latestByPhilosopher.get(name);
    }
}