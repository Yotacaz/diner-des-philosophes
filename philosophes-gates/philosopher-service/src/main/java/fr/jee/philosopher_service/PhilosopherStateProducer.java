package fr.jee.philosopher_service;

import fr.jee.philosopher_service.Philosophe.PhilosopherStateEvent;
import fr.jee.philosopher_service.config.KafkaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@Service
public class PhilosopherStateProducer {

    private static final Logger log = LoggerFactory.getLogger(PhilosopherStateProducer.class);

    private final KafkaTemplate<String, PhilosopherStateEvent> kafkaTemplate;
    private final String topic;

    public PhilosopherStateProducer(
            KafkaTemplate<String, PhilosopherStateEvent> kafkaTemplate,
            @Value("${app.kafka.topics.philosopher-status:" + KafkaConfig.PHILOSOPHER_STATUS_TOPIC + "}") String topic
    ) {
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate, "kafkaTemplate ne peut pas être null");
        this.topic = Objects.requireNonNull(topic, "topic ne peut pas être null");
    }

    public CompletableFuture<SendResult<String, PhilosopherStateEvent>> publish(PhilosopherStateEvent event) {
        Objects.requireNonNull(event, "L'événement ne peut pas être null");
        log.debug("Envoi de l'événement {} vers le topic '{}'", event, topic);
        return kafkaTemplate.send(topic, event.name(), event);
    }
}