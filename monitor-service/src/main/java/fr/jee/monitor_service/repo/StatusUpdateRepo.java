package fr.jee.monitor_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import fr.jee.monitor_service.model.PhilosopherStatusUpdate;
import java.util.List;
import java.util.UUID;
import java.time.Instant;

public interface StatusUpdateRepo extends JpaRepository<PhilosopherStatusUpdate, UUID> {
    List<PhilosopherStatusUpdate> findByNameOrderByTimeDesc(String name, Instant time);

    @Query("""
                select s from PhilosopherStatusUpdate s
                where s.time = (
                    select max(s2.time) from PhilosopherStatusUpdate s2
                    where s2.name = s.name
                )
            """)
    List<PhilosopherStatusUpdate> findLatestStatusOfEachPhilosopher();

}
