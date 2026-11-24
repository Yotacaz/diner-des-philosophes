package com.philosophers;

import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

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

    @KafkaListener(topics = KafkaConfig.PHILOSOPHER_STATUS_TOPIC)
    public void onStatusUpdate(PhilosopheStatusUpdateDto update) {
        if (update == null) {
            return;
        }

        // equivalent du @Valid de l'ancien controleur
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
