package fr.jee.monitor_service.model;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PhilosopherStatusUpdate {
    @Id
    private String philosopherId;
    private PhilosopherPossibleStatus status;
    private Instant changeTime;
}
