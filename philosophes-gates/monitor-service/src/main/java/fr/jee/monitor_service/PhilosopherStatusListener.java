package fr.jee.monitor_service;

import fr.jee.monitor_service.model.PhilosopheStatusUpdateDto;

import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import fr.jee.monitor_service.services.PhilosopherStatusService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

/** Cote moniteur : remplace l'ancien MainController (plus d'endpoint HTTP). */
@Component
public class PhilosopherStatusListener {

    private static final Logger log = LoggerFactory.getLogger(PhilosopherStatusListener.class);

    private final PhilosopherStatusService service;
    private final Validator validator;

    public PhilosopherStatusListener(PhilosopherStatusService service, Validator validator) {
        this.service = service;

        this.validator = validator;
    }

    @KafkaListener(topics = "#{@kafkaProperties.philosopherStatus}")
    public void onStatusUpdate(PhilosopheStatusUpdateDto update) {
        if (update == null) {
            return;
        }

        // check if update is valid
        Set<ConstraintViolation<PhilosopheStatusUpdateDto>> violations = validator.validate(update);
        if (!violations.isEmpty()) {
            String details = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .collect(Collectors.joining(", "));
            log.warn("Message ignore (invalide) : {}", details);
            return;
        }

        service.updateStatus(update);
    }
}
