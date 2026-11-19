package fr.jee.philosopher_service;

import fr.jee.philosopher_service.Philosophe.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import org.springframework.kafka.support.SendResult;

@Service
public class PhilosopherStateProducer {

    private final KafkaTemplate<String, PhilosopherStateEvent> kafkaTemplate;
    private final String topic;

    public PhilosopherStateProducer(
            KafkaTemplate<String, PhilosopherStateEvent> kafkaTemplate,
            @Value("${app.kafka.topics.philosopher-states:philosopher-states}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public CompletableFuture<SendResult<String, PhilosopherStateEvent>> publish(PhilosopherStateEvent event) {
        return kafkaTemplate.send(topic, event.name(), event);
    }
}
