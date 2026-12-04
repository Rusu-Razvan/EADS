package org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String REQUEST_TOPIC = "optimization-requests";
    public static final String ACK_TOPIC = "optimization-acknowledgments";
    public static final String RESULT_TOPIC = "optimization-results";
    public static final String DLT_TOPIC = "vros.DLT";

    @Bean
    public NewTopic requestTopic() {
        return TopicBuilder.name(REQUEST_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic acknowledgmentTopic() {
        return TopicBuilder.name(ACK_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic resultTopic() {
        return TopicBuilder.name(RESULT_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic deadLetterTopic() {
        return TopicBuilder.name(DLT_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}