package org.example.vehicle_routing_optimization_system;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging.KafkaConsumerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class KafkaRetryConfigTests {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate =
            mock(KafkaTemplate.class);

    @Test
    void configuresRetryAndDeadLetterPublishingHandler() {
        KafkaConsumerConfig config = new KafkaConsumerConfig();

        DefaultErrorHandler handler = config.errorHandler(kafkaTemplate);

        assertNotNull(handler);
        assertInstanceOf(DefaultErrorHandler.class, handler);
    }
}
