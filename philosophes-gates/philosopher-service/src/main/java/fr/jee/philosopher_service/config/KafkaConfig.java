package fr.jee.philosopher_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration 
public class KafkaConfig {

    public static final String PHILOSOPHER_STATUS_TOPIC = "philosopher-status";

    @Bean 
    NewTopic philosopherStatusTopic(){
        return TopicBuilder.name(PHILOSOPHER_STATUS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
