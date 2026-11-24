package com.philosophers;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StatusUpdateRepo extends JpaRepository<PhilosopherStatusUpdate, UUID> {

    /** Historique complet d'un philosophe, du plus recent au plus ancien. */
    List<PhilosopherStatusUpdate> findByPhilosopherIdOrderByChangeTimeDesc(String philosopherId);

    /** Dernier etat connu de chaque philosophe (utilise par le tableau de bord). */
    @Query("""
            select s from PhilosopherStatusUpdate s
            where s.changeTime = (
                select max(s2.changeTime) from PhilosopherStatusUpdate s2
                where s2.philosopherId = s.philosopherId)
            """)
    List<PhilosopherStatusUpdate> findLatestStatusOfEachPhilosopher();
}
