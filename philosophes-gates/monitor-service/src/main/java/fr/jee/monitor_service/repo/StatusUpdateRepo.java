package fr.jee.monitor_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import fr.jee.monitor_service.model.PhilosopherStatusUpdate;
import java.util.List;
import java.util.UUID;
import java.time.Instant;

public interface StatusUpdateRepo extends JpaRepository<PhilosopherStatusUpdate, UUID> {
    List<PhilosopherStatusUpdate> findByPhilosopherIdOrderByChangeTimeDesc(String philosopherId, Instant changeTime);

    @Query("""
                select s from PhilosopherStatusUpdate s
                where s.changeTime = (
                    select max(s2.changeTime) from PhilosopherStatusUpdate s2
                    where s2.philosopherId = s.philosopherId
                )
            """)
    List<PhilosopherStatusUpdate> findLatestStatusOfEachPhilosopher();

}
