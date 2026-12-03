package org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OptimizationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OptimizationProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendOptimizationRequest(
            OptimizationRequestEvent event
    ) {
        try {
            String json = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    KafkaTopicConfig.REQUEST_TOPIC,
                    event.jobId().toString(),
                    json
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                    "Could not serialize optimization request", e
            );
        }
    }
}