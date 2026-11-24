package com.philosophers;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    /** Topic sur lequel les philosophes publient leur etat. */
    public static final String PHILOSOPHER_STATUS_TOPIC = "philosopher-status";

    /**
     * Cree automatiquement au demarrage s'il n'existe pas (KafkaAdmin).
     * La cle des messages est le philosopherId : tous les messages d'un meme
     * philosophe vont dans la meme partition et sont donc lus dans l'ordre.
     */
    @Bean
    public NewTopic philosopherStatusTopic() {
        return TopicBuilder.name(PHILOSOPHER_STATUS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
