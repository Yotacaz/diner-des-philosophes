package fr.yotacaz.philosophe_assiste.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String DEMANDES_TOPIC = "demande";
    public static final String PRETS_TOPICS = "prets";
    public static final String RENDUS_TOPIC = "rendu";

    @Bean
    DefaultErrorHandler errorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(1000L, 3));
    }

    @Bean
    NewTopic demandesTopic() {
        return TopicBuilder.name(DEMANDES_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic pretsTopic() {
        return TopicBuilder.name(DEMANDES_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic rendusTopic() {
        return TopicBuilder.name(RENDUS_TOPIC).partitions(3).replicas(1).build();
    }

}
