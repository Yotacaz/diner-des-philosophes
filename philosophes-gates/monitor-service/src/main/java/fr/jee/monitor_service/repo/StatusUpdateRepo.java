package fr.jee.monitor_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.jee.monitor_service.model.PhilosopherStatusUpdate;

public interface StatusUpdateRepo extends JpaRepository<PhilosopherStatusUpdate, String> {

}
