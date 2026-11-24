package com.philosophers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Cote philosophes : publie chaque changement d'etat sur le topic Kafka. */
@Component
public class KafkaMonitorApi implements MonitorApi {

    private static final Logger log = LoggerFactory.getLogger(KafkaMonitorApi.class);

    private final KafkaTemplate<String, PhilosopheStatusUpdateDto> kafkaTemplate;

    public KafkaMonitorApi(KafkaTemplate<String, PhilosopheStatusUpdateDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void updateStatus(PhilosopheStatusUpdateDto philosopherStatus) {
        // cle = philosopherId -> ordre garanti par philosophe
        kafkaTemplate
                .send(KafkaConfig.PHILOSOPHER_STATUS_TOPIC, philosopherStatus.philosopherId(), philosopherStatus)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Echec d'envoi du statut du philosophe {}", philosopherStatus.philosopherId(), ex);
                    }
                });
    }
}
