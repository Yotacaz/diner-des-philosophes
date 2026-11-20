package fr.jee.monitor_service.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "philosopher_status_update", indexes = {
        @Index(name = "idx_philosopher_change_time", columnList = "philosopher_id, change_time")
})
public class PhilosopherStatusUpdate {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "philosopher_id", nullable = false)
    private String philosopherId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PhilosopherPossibleStatus status;

    @Column(name = "change_time", nullable = false)
    private Instant changeTime;
}
