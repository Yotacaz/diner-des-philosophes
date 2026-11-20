package fr.jee.monitor_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.jee.monitor_service.model.PhilosopherStatusUpdate;
import java.util.List;
import java.util.UUID;
import java.time.Instant;

public interface StatusUpdateRepo extends JpaRepository<PhilosopherStatusUpdate, UUID> {
    List<PhilosopherStatusUpdate> findByPhilosopherIdOrderByChangeTime(String philosopherId, Instant changeTime);

    // List<PhilosopherStatusUpdate>
    // findByPhilosopherIdOrderByChangeTimeLimit;
}
