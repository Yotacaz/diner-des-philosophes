package fr.jee.monitor_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@EnableConfigurationProperties(KafkaProperties.class)
public class KafkaConfig {

    @Bean
    NewTopic philosopherStatusTopic(KafkaProperties properties) {
        return TopicBuilder.name(properties.philosopherStatus())
                .partitions(3)
                .replicas(1)
                .build();
    }
}