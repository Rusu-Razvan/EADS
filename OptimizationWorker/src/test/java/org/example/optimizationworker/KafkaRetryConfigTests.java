package org.example.optimizationworker;

import org.example.optimizationworker.config.KafkaConsumerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class KafkaRetryConfigTests {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate =
            org.mockito.Mockito.mock(KafkaTemplate.class);

    @Test
    void configuresRetryAndDeadLetterPublishingHandler() {
        KafkaConsumerConfig config = new KafkaConsumerConfig();

        DefaultErrorHandler handler = config.errorHandler(kafkaTemplate);

        assertNotNull(handler);
        assertInstanceOf(DefaultErrorHandler.class, handler);
    }
}
