package fr.jee.monitor_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kafka.topic")
public record KafkaProperties(String philosopherStatus) {
    
}
